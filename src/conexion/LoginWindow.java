package src.conexion;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginWindow extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JComboBox<String> cbTipoUsuario;

    public LoginWindow() {
        setTitle("Sistema de Impresiones - Inicio de Sesión");
        setSize(400, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsuario = new JTextField(15);
        txtPassword = new JPasswordField(15);
        cbTipoUsuario = new JComboBox<>(new String[]{"Administrador", "Docente", "Alumno"});

        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.addActionListener(e -> autenticarUsuario());

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Tipo de Usuario:"), gbc);
        gbc.gridx = 1; panel.add(cbTipoUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Usuario / No. Control:"), gbc);
        gbc.gridx = 1; panel.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1; panel.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(btnIngresar, gbc);

        add(panel);
    }

    private void autenticarUsuario() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        String tipo = (String) cbTipoUsuario.getSelectedItem();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = Conexion.obtenerConexion()) {
            if ("Administrador".equals(tipo)) {
                String sql = "SELECT id_admin, nombre_1, apellido_1 FROM administrador WHERE id_admin = ? AND password_admin = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, user);
                    ps.setString(2, pass);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        Usuario admin = new Usuario(rs.getString("id_admin"), rs.getString("nombre_1") + " " + rs.getString("apellido_1"), "ADMINISTRADOR", 0);
                        new AdminWindow(admin).setVisible(true);
                        dispose();
                        return;
                    }
                }
            } else if ("Docente".equals(tipo)) {
                String sql = "SELECT id_docente, nombre_1, apellido_1, hojas_disponibles FROM docente WHERE id_docente = ? AND password_docente = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, user);
                    ps.setString(2, pass);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        Usuario docente = new Usuario(rs.getString("id_docente"), rs.getString("nombre_1") + " " + rs.getString("apellido_1"), "DOCENTE", rs.getInt("hojas_disponibles"));
                        new DocenteWindow(docente).setVisible(true);
                        dispose();
                        return;
                    }
                }
            } else if ("Alumno".equals(tipo)) {
                String sql = "SELECT numero_control, nombre_1, apellido_1, hojas_disponibles FROM alumno WHERE numero_control = ? AND password_alumno = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, user);
                    ps.setString(2, pass);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        Usuario alumno = new Usuario(rs.getString("numero_control"), rs.getString("nombre_1") + " " + rs.getString("apellido_1"), "ALUMNO", rs.getInt("hojas_disponibles"));
                        new AlumnoWindow(alumno).setVisible(true);
                        dispose();
                        return;
                    }
                }
            }
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
}