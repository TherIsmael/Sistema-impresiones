package src.conexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class GestionAlumnosPanel extends JPanel {

    private JTable tablaAlumnos;
    private DefaultTableModel modelAlumnos;
    private JTextField txtControl, txtNombre1, txtNombre2, txtApellido1, txtApellido2;
    private JPasswordField txtPass;
    private JTextField txtSemestre, txtHojas, txtArea;

    public GestionAlumnosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initComponents();
        cargarAlumnos();
    }

    private void initComponents() {
        JPanel form = new JPanel(new GridLayout(5, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del Alumno"));

        txtControl = new JTextField();
        txtNombre1 = new JTextField();
        txtNombre2 = new JTextField();
        txtApellido1 = new JTextField();
        txtApellido2 = new JTextField();
        txtPass = new JPasswordField();
        txtSemestre = new JTextField("1");
        txtHojas = new JTextField("50");
        txtArea = new JTextField("1");

        form.add(new JLabel("No. Control:")); form.add(txtControl);
        form.add(new JLabel("Primer Nombre:")); form.add(txtNombre1);
        form.add(new JLabel("Segundo Nombre:")); form.add(txtNombre2);
        form.add(new JLabel("Primer Apellido:")); form.add(txtApellido1);
        form.add(new JLabel("Segundo Apellido:")); form.add(txtApellido2);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(new JLabel("Semestre:")); form.add(txtSemestre);
        form.add(new JLabel("Hojas Disponibles:")); form.add(txtHojas);
        form.add(new JLabel("ID Área/Carrera:")); form.add(txtArea);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAgregar = new JButton("Añadir Alumno");
        JButton btnEditar = new JButton("Guardar Cambios");
        JButton btnEliminar = new JButton("Eliminar Alumno");
        JButton btnLimpiar = new JButton("Limpiar Campos");

        panelBotones.add(btnAgregar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel superior = new JPanel(new BorderLayout());
        superior.add(form, BorderLayout.CENTER);
        superior.add(panelBotones, BorderLayout.SOUTH);

        modelAlumnos = new DefaultTableModel(
            new String[]{"No. Control", "Primer Nombre", "Segundo Nombre", "Primer Apellido", "Segundo Apellido", "Hojas", "Semestre", "ID Área"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaAlumnos = new JTable(modelAlumnos);
        tablaAlumnos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaAlumnos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaAlumnos.getSelectedRow() != -1) {
                int row = tablaAlumnos.getSelectedRow();
                txtControl.setText(val(modelAlumnos.getValueAt(row, 0)));
                txtControl.setEditable(false);
                txtNombre1.setText(val(modelAlumnos.getValueAt(row, 1)));
                txtNombre2.setText(val(modelAlumnos.getValueAt(row, 2)));
                txtApellido1.setText(val(modelAlumnos.getValueAt(row, 3)));
                txtApellido2.setText(val(modelAlumnos.getValueAt(row, 4)));
                txtHojas.setText(val(modelAlumnos.getValueAt(row, 5)));
                txtSemestre.setText(val(modelAlumnos.getValueAt(row, 6)));
                txtArea.setText(val(modelAlumnos.getValueAt(row, 7)));
            }
        });

        btnAgregar.addActionListener(e -> agregarAlumno());
        btnEditar.addActionListener(e -> editarAlumno());
        btnEliminar.addActionListener(e -> eliminarAlumno());
        btnLimpiar.addActionListener(e -> limpiarAlumno());

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tablaAlumnos), BorderLayout.CENTER);
    }

    public void cargarAlumnos() {
        modelAlumnos.setRowCount(0);
        String sql = "SELECT numero_control, nombre_1, nombre_2, apellido_1, apellido_2, hojas_disponibles, semestre, id_area FROM alumno";
        try (Connection con = Conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                modelAlumnos.addRow(new Object[]{
                    rs.getString("numero_control"),
                    rs.getString("nombre_1"),
                    rs.getString("nombre_2"),
                    rs.getString("apellido_1"),
                    rs.getString("apellido_2"),
                    rs.getInt("hojas_disponibles"),
                    rs.getString("semestre"),
                    rs.getInt("id_area")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar alumnos: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarAlumno() {
        String sql = "INSERT INTO alumno (numero_control, nombre_1, nombre_2, apellido_1, apellido_2, password_alumno, hojas_disponibles, semestre, id_area) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtControl.getText().trim());
            ps.setString(2, txtNombre1.getText().trim());
            ps.setString(3, txtNombre2.getText().trim().isEmpty() ? null : txtNombre2.getText().trim());
            ps.setString(4, txtApellido1.getText().trim());
            ps.setString(5, txtApellido2.getText().trim().isEmpty() ? null : txtApellido2.getText().trim());
            ps.setString(6, new String(txtPass.getPassword()).trim().isEmpty() ? "hash_default" : new String(txtPass.getPassword()).trim());
            ps.setInt(7, Integer.parseInt(txtHojas.getText().trim()));
            ps.setString(8, txtSemestre.getText().trim());
            ps.setInt(9, Integer.parseInt(txtArea.getText().trim()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Alumno añadido exitosamente.");
            limpiarAlumno();
            cargarAlumnos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error / Validación de Trigger: " + ex.getMessage(), " Error ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarAlumno() {
        if (txtControl.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un alumno de la tabla para editar.");
            return;
        }

        String passStr = new String(txtPass.getPassword()).trim();
        String sql = "UPDATE alumno SET nombre_1 = ?, nombre_2 = ?, apellido_1 = ?, apellido_2 = ?, hojas_disponibles = ?, semestre = ?, id_area = ?"
                   + (passStr.isEmpty() ? "" : ", password_alumno = ?")
                   + " WHERE numero_control = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtNombre1.getText().trim());
            ps.setString(2, txtNombre2.getText().trim().isEmpty() ? null : txtNombre2.getText().trim());
            ps.setString(3, txtApellido1.getText().trim());
            ps.setString(4, txtApellido2.getText().trim().isEmpty() ? null : txtApellido2.getText().trim());
            ps.setInt(5, Integer.parseInt(txtHojas.getText().trim()));
            ps.setString(6, txtSemestre.getText().trim());
            ps.setInt(7, Integer.parseInt(txtArea.getText().trim()));

            if (!passStr.isEmpty()) {
                ps.setString(8, passStr);
                ps.setString(9, txtControl.getText().trim());
            } else {
                ps.setString(8, txtControl.getText().trim());
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Datos del alumno actualizados.");
            limpiarAlumno();
            cargarAlumnos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar alumno: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarAlumno() {
        String nc = txtControl.getText().trim();
        if (nc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un alumno de la tabla para eliminar.");
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this, "¿Seguro que deseas eliminar al alumno " + nc + "?", "Confirmar Baja", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM alumno WHERE numero_control = ?";
            try (Connection con = Conexion.obtenerConexion();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nc);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Alumno eliminado.");
                limpiarAlumno();
                cargarAlumnos();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarAlumno() {
        txtControl.setText("");
        txtControl.setEditable(true);
        txtNombre1.setText("");
        txtNombre2.setText("");
        txtApellido1.setText("");
        txtApellido2.setText("");
        txtPass.setText("");
        txtSemestre.setText("1");
        txtHojas.setText("50");
        txtArea.setText("1");
        tablaAlumnos.clearSelection();
    }

    private String val(Object obj) {
        return obj == null ? "" : obj.toString();
    }
}
