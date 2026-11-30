package src.conexion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class LoginWindow extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JComboBox<String> cbTipoUsuario;
    private JLabel lblIdentificador;

    public LoginWindow() {
        setTitle("Sistema de Control de Impresiones - Acceso");
        setSize(450, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UITheme.BG_APP);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel card = UITheme.createCard(new GridBagLayout(), 28);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Encabezado del Login
        JLabel lblBadge = new JLabel("CENTRO DE CÓMPUTO E IMPRESIÓN", SwingConstants.CENTER);
        lblBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblBadge.setForeground(UITheme.PRIMARY);

        JLabel lblTitulo = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitulo.setForeground(UITheme.TEXT_MAIN);

        JLabel lblSub = new JLabel("Ingresa tus credenciales institucionales", SwingConstants.CENTER);
        lblSub.setFont(UITheme.FONT_SUBTITLE);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 4, 0);
        card.add(lblBadge, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 4, 0);
        card.add(lblTitulo, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 20, 0);
        card.add(lblSub, gbc);

        // Selector de Rol
        JLabel lblRol = new JLabel("Perfil de Acceso");
        lblRol.setFont(UITheme.FONT_BOLD);
        lblRol.setForeground(UITheme.TEXT_MAIN);

        cbTipoUsuario = new JComboBox<>(new String[]{"Alumno", "Docente", "Administrador"});
        cbTipoUsuario.setPreferredSize(new Dimension(0, 38));

        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 5, 0);
        card.add(lblRol, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 14, 0);
        card.add(cbTipoUsuario, gbc);

        // Campo Usuario / No. Control
        lblIdentificador = new JLabel("Número de Control");
        lblIdentificador.setFont(UITheme.FONT_BOLD);
        lblIdentificador.setForeground(UITheme.TEXT_MAIN);

        txtUsuario = new JTextField();
        txtUsuario.setPreferredSize(new Dimension(0, 38));
        txtUsuario.putClientProperty("JTextField.placeholderText", "Ej. 24550264");

        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 5, 0);
        card.add(lblIdentificador, gbc);

        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 14, 0);
        card.add(txtUsuario, gbc);

        // Campo Contraseña con botón para mostrar/ocultar (FlatLaf)
        JLabel lblPass = new JLabel("Contraseña");
        lblPass.setFont(UITheme.FONT_BOLD);
        lblPass.setForeground(UITheme.TEXT_MAIN);

        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(0, 38));
        txtPassword.putClientProperty("JTextField.placeholderText", "••••••••");
        txtPassword.putClientProperty("JTextField.showRevealButton", true);

        gbc.gridy = 7; gbc.insets = new Insets(0, 0, 5, 0);
        card.add(lblPass, gbc);

        gbc.gridy = 8; gbc.insets = new Insets(0, 0, 22, 0);
        card.add(txtPassword, gbc);

        // Botón Ingresar
        JButton btnIngresar = new JButton("Ingresar al Sistema");
        UITheme.stylePrimaryButton(btnIngresar);
        btnIngresar.setPreferredSize(new Dimension(0, 42));

        gbc.gridy = 9; gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnIngresar, gbc);

        // Cambiar etiqueta dinámicamente según el perfil seleccionado
        cbTipoUsuario.addActionListener(e -> actualizarEtiquetaPerfil());

        // Permitir iniciar sesión con la tecla Enter
        getRootPane().setDefaultButton(btnIngresar);
        btnIngresar.addActionListener(e -> autenticarUsuario());

        GridBagConstraints rootGbc = new GridBagConstraints();
        rootGbc.fill = GridBagConstraints.BOTH;
        rootGbc.weightx = 1.0;
        rootGbc.weighty = 1.0;
        root.add(card, rootGbc);

        add(root);
    }

    private void actualizarEtiquetaPerfil() {
        String seleccionado = (String) cbTipoUsuario.getSelectedItem();
        if ("Alumno".equals(seleccionado)) {
            lblIdentificador.setText("Número de Control");
            txtUsuario.putClientProperty("JTextField.placeholderText", "Ej. 24550264");
        } else if ("Docente".equals(seleccionado)) {
            lblIdentificador.setText("ID de Docente");
            txtUsuario.putClientProperty("JTextField.placeholderText", "Ej. DOC-001");
        } else {
            lblIdentificador.setText("ID de Administrador");
            txtUsuario.putClientProperty("JTextField.placeholderText", "Ej. ADM-001");
        }
        txtUsuario.requestFocus();
    }

    private void autenticarUsuario() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        String tipo = (String) cbTipoUsuario.getSelectedItem();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor completa tu usuario y contraseña.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos para el perfil seleccionado.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo conectar con la base de datos:\n" + ex.getMessage(), "Error de Conexión SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
}