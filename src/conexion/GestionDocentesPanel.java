package src.conexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class GestionDocentesPanel extends JPanel {

    private JTable tablaDocentes;
    private DefaultTableModel modelDocentes;
    private JTextField txtIdDocente, txtNombre1, txtNombre2, txtApellido1, txtApellido2;
    private JPasswordField txtPass;
    private JTextField txtHojas, txtArea;

    public GestionDocentesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initComponents();
        cargarDocentes();
    }

    private void initComponents() {
        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del Docente"));

        txtIdDocente = new JTextField();
        txtNombre1 = new JTextField();
        txtNombre2 = new JTextField();
        txtApellido1 = new JTextField();
        txtApellido2 = new JTextField();
        txtPass = new JPasswordField();
        txtHojas = new JTextField("100");
        txtArea = new JTextField("3");

        form.add(new JLabel("ID Docente (ej. perez.gomez):")); form.add(txtIdDocente);
        form.add(new JLabel("Primer Nombre:")); form.add(txtNombre1);
        form.add(new JLabel("Segundo Nombre:")); form.add(txtNombre2);
        form.add(new JLabel("Primer Apellido:")); form.add(txtApellido1);
        form.add(new JLabel("Segundo Apellido:")); form.add(txtApellido2);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(new JLabel("Hojas Disponibles:")); form.add(txtHojas);
        form.add(new JLabel("ID Área:")); form.add(txtArea);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAgregar = new JButton("Añadir Docente");
        JButton btnEditar = new JButton("Guardar Cambios");
        JButton btnEliminar = new JButton("Eliminar Docente");
        JButton btnLimpiar = new JButton("Limpiar Campos");

        panelBotones.add(btnAgregar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel superior = new JPanel(new BorderLayout());
        superior.add(form, BorderLayout.CENTER);
        superior.add(panelBotones, BorderLayout.SOUTH);

        modelDocentes = new DefaultTableModel(
            new String[]{"ID Docente", "Primer Nombre", "Segundo Nombre", "Primer Apellido", "Segundo Apellido", "Hojas", "ID Área"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaDocentes = new JTable(modelDocentes);
        tablaDocentes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaDocentes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaDocentes.getSelectedRow() != -1) {
                int row = tablaDocentes.getSelectedRow();
                txtIdDocente.setText(val(modelDocentes.getValueAt(row, 0)));
                txtIdDocente.setEditable(false);
                txtNombre1.setText(val(modelDocentes.getValueAt(row, 1)));
                txtNombre2.setText(val(modelDocentes.getValueAt(row, 2)));
                txtApellido1.setText(val(modelDocentes.getValueAt(row, 3)));
                txtApellido2.setText(val(modelDocentes.getValueAt(row, 4)));
                txtHojas.setText(val(modelDocentes.getValueAt(row, 5)));
                txtArea.setText(val(modelDocentes.getValueAt(row, 6)));
            }
        });

        btnAgregar.addActionListener(e -> agregarDocente());
        btnEditar.addActionListener(e -> editarDocente());
        btnEliminar.addActionListener(e -> eliminarDocente());
        btnLimpiar.addActionListener(e -> limpiarDocente());

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tablaDocentes), BorderLayout.CENTER);
    }

    public void cargarDocentes() {
        modelDocentes.setRowCount(0);
        String sql = "SELECT id_docente, nombre_1, nombre_2, apellido_1, apellido_2, hojas_disponibles, id_area FROM docente";
        try (Connection con = Conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                modelDocentes.addRow(new Object[]{
                    rs.getString("id_docente"),
                    rs.getString("nombre_1"),
                    rs.getString("nombre_2"),
                    rs.getString("apellido_1"),
                    rs.getString("apellido_2"),
                    rs.getInt("hojas_disponibles"),
                    rs.getInt("id_area")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar docentes: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarDocente() {
        String sql = "INSERT INTO docente (id_docente, nombre_1, nombre_2, apellido_1, apellido_2, password_docente, hojas_disponibles, id_area) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtIdDocente.getText().trim());
            ps.setString(2, txtNombre1.getText().trim());
            ps.setString(3, txtNombre2.getText().trim().isEmpty() ? null : txtNombre2.getText().trim());
            ps.setString(4, txtApellido1.getText().trim());
            ps.setString(5, txtApellido2.getText().trim().isEmpty() ? null : txtApellido2.getText().trim());
            ps.setString(6, new String(txtPass.getPassword()).trim().isEmpty() ? "hash_default" : new String(txtPass.getPassword()).trim());
            ps.setInt(7, Integer.parseInt(txtHojas.getText().trim()));
            ps.setInt(8, Integer.parseInt(txtArea.getText().trim()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Docente añadido exitosamente.");
            limpiarDocente();
            cargarDocentes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error / Validación de Trigger: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarDocente() {
        if (txtIdDocente.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un docente de la tabla para editar.");
            return;
        }

        String passStr = new String(txtPass.getPassword()).trim();
        String sql = "UPDATE docente SET nombre_1 = ?, nombre_2 = ?, apellido_1 = ?, apellido_2 = ?, hojas_disponibles = ?, id_area = ?"
                   + (passStr.isEmpty() ? "" : ", password_docente = ?")
                   + " WHERE id_docente = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtNombre1.getText().trim());
            ps.setString(2, txtNombre2.getText().trim().isEmpty() ? null : txtNombre2.getText().trim());
            ps.setString(3, txtApellido1.getText().trim());
            ps.setString(4, txtApellido2.getText().trim().isEmpty() ? null : txtApellido2.getText().trim());
            ps.setInt(5, Integer.parseInt(txtHojas.getText().trim()));
            ps.setInt(6, Integer.parseInt(txtArea.getText().trim()));

            if (!passStr.isEmpty()) {
                ps.setString(7, passStr);
                ps.setString(8, txtIdDocente.getText().trim());
            } else {
                ps.setString(7, txtIdDocente.getText().trim());
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Datos del docente actualizados.");
            limpiarDocente();
            cargarDocentes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar docente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarDocente() {
        String idDoc = txtIdDocente.getText().trim();
        if (idDoc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un docente de la tabla para eliminar.");
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this, "¿Seguro que deseas eliminar al docente " + idDoc + "?", "Confirmar Baja", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM docente WHERE id_docente = ?";
            try (Connection con = Conexion.obtenerConexion();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, idDoc);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Docente eliminado.");
                limpiarDocente();
                cargarDocentes();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar docente: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarDocente() {
        txtIdDocente.setText("");
        txtIdDocente.setEditable(true);
        txtNombre1.setText("");
        txtNombre2.setText("");
        txtApellido1.setText("");
        txtApellido2.setText("");
        txtPass.setText("");
        txtHojas.setText("100");
        txtArea.setText("3");
        tablaDocentes.clearSelection();
    }

    private String val(Object obj) {
        return obj == null ? "" : obj.toString();
    }
}
