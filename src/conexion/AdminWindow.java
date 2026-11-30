package src.conexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminWindow extends JFrame {

    private Usuario adminSesion;
    private JTable tablaAlumnos;
    private JTable tablaBitacora;
    private DefaultTableModel modelAlumnos;
    private DefaultTableModel modelBitacora;

    private JTextField txtRecargaUsuario;
    private JTextField txtRecargaHojas;
    private JTextField txtRecargaFolio;
    private JComboBox<String> cbTipoDestino;

    public AdminWindow(Usuario admin) {
        this.adminSesion = admin;
        setTitle("Panel Administrativo - " + admin.getNombreCompleto() + " (" + admin.getId() + ")");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Gestión de Alumnos", crearPanelAlumnos());
        tabs.addTab("Recarga de Hojas", crearPanelRecargas());
        tabs.addTab("Bitácora de Triggers", crearPanelBitacora());

        add(tabs);
        cargarAlumnos();
        cargarBitacora();
    }

    private JPanel crearPanelAlumnos() {
        JPanel panel = new JPanel(new BorderLayout());
        modelAlumnos = new DefaultTableModel(new String[]{"No. Control", "Nombre", "Apellido", "Hojas", "Semestre", "Área"}, 0);
        tablaAlumnos = new JTable(modelAlumnos);
        panel.add(new JScrollPane(tablaAlumnos), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelRecargas() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Acreditación de Hojas (Procedimiento Almacenado)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbTipoDestino = new JComboBox<>(new String[]{"Alumno", "Docente"});
        txtRecargaUsuario = new JTextField(15);
        txtRecargaHojas = new JTextField(15);
        txtRecargaFolio = new JTextField(15);
        JButton btnRecargar = new JButton("Procesar Recarga");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Tipo de Destinatario:"), gbc);
        gbc.gridx = 1; panel.add(cbTipoDestino, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("No. Control / ID Docente:"), gbc);
        gbc.gridx = 1; panel.add(txtRecargaUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Cantidad de Hojas:"), gbc);
        gbc.gridx = 1; panel.add(txtRecargaHojas, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Folio de Pago:"), gbc);
        gbc.gridx = 1; panel.add(txtRecargaFolio, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnRecargar, gbc);

        btnRecargar.addActionListener(e -> procesarRecarga());
        return panel;
    }

    private JPanel crearPanelBitacora() {
        JPanel panel = new JPanel(new BorderLayout());
        modelBitacora = new DefaultTableModel(new String[]{"ID", "Tabla", "Operación", "Usuario BD", "Fecha", "ID Registro", "Descripción"}, 0);
        tablaBitacora = new JTable(modelBitacora);

        JButton btnRefrescar = new JButton("Actualizar Bitácora");
        btnRefrescar.addActionListener(e -> cargarBitacora());

        panel.add(btnRefrescar, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaBitacora), BorderLayout.CENTER);
        return panel;
    }

    private void procesarRecarga() {
        String call = "{CALL sp_recargar_hojas_adicionales(?, ?, ?, ?, ?)}";
        try (Connection con = Conexion.obtenerConexion();
             CallableStatement cs = con.prepareCall(call)) {

            cs.setString(1, adminSesion.getId());
            cs.setInt(2, Integer.parseInt(txtRecargaHojas.getText().trim()));
            cs.setString(3, txtRecargaFolio.getText().trim());

            if ("Alumno".equals(cbTipoDestino.getSelectedItem())) {
                cs.setString(4, txtRecargaUsuario.getText().trim());
                cs.setNull(5, Types.VARCHAR);
            } else {
                cs.setNull(4, Types.VARCHAR);
                cs.setString(5, txtRecargaUsuario.getText().trim());
            }

            cs.execute();
            JOptionPane.showMessageDialog(this, "Recarga procesada exitosamente.");
            cargarAlumnos();
            cargarBitacora();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en recarga: " + ex.getMessage(), "Error SQL / Disparador", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarAlumnos() {
        modelAlumnos.setRowCount(0);
        String sql = "SELECT numero_control, nombre_1, apellido_1, hojas_disponibles, semestre, id_area FROM alumno";
        try (Connection con = Conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                modelAlumnos.addRow(new Object[]{
                    rs.getString("numero_control"),
                    rs.getString("nombre_1"),
                    rs.getString("apellido_1"),
                    rs.getInt("hojas_disponibles"),
                    rs.getString("semestre"),
                    rs.getInt("id_area")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar alumnos: " + e.getMessage());
        }
    }

    private void cargarBitacora() {
        modelBitacora.setRowCount(0);
        String sql = "SELECT id_bitacora, tabla_afectada, operacion, usuario_bd, fecha_movimiento, id_registro, descripcion FROM bitacora_impresiones ORDER BY id_bitacora DESC";
        try (Connection con = Conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                modelBitacora.addRow(new Object[]{
                    rs.getInt("id_bitacora"),
                    rs.getString("tabla_afectada"),
                    rs.getString("operacion"),
                    rs.getString("usuario_bd"),
                    rs.getTimestamp("fecha_movimiento"),
                    rs.getString("id_registro"),
                    rs.getString("descripcion")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar bitácora: " + e.getMessage());
        }
    }
}