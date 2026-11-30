package src.conexion;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class App extends JFrame {

    private JTable tablaBitacora;
    private JTable tablaAlumnos;
    private DefaultTableModel modeloBitacora;
    private DefaultTableModel modeloAlumnos;

    // Campos Alumno
    private JTextField txtControl, txtNombre1, txtApellido1, txtHojas, txtSemestre, txtArea;
    
    // Campos Impresión
    private JTextField txtArchivo, txtPaginas, txtControlImp, txtDocenteImp;

    // Campos Movimiento Hojas
    private JComboBox<String> cbTipoMov;
    private JTextField txtCantidadMov, txtFolioMov, txtAdminMov, txtControlMov, txtDocenteMov;

    public App() {
        setTitle("Sistema de Impresiones - Gestión y Triggers");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Alumnos", crearPanelAlumnos());
        tabbedPane.addTab("Impresiones", crearPanelImpresiones());
        tabbedPane.addTab("Movimientos Hojas", crearPanelMovimientos());
        tabbedPane.addTab("Bitácora (Triggers)", crearPanelBitacora());

        add(tabbedPane);

        // Cargar datos iniciales
        cargarAlumnos();
        cargarBitacora();
    }

    // ---------------------------------------------------------
    // PANEL: ALUMNOS
    // ---------------------------------------------------------
    private JPanel crearPanelAlumnos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel pnlForm = new JPanel(new GridLayout(7, 2, 5, 5));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Nuevo Alumno"));

        pnlForm.add(new JLabel("No. Control:"));
        txtControl = new JTextField();
        pnlForm.add(txtControl);

        pnlForm.add(new JLabel("Primer Nombre:"));
        txtNombre1 = new JTextField();
        pnlForm.add(txtNombre1);

        pnlForm.add(new JLabel("Primer Apellido:"));
        txtApellido1 = new JTextField();
        pnlForm.add(txtApellido1);

        pnlForm.add(new JLabel("Hojas Disponibles:"));
        txtHojas = new JTextField("50");
        pnlForm.add(txtHojas);

        pnlForm.add(new JLabel("Semestre:"));
        txtSemestre = new JTextField("5");
        pnlForm.add(txtSemestre);

        pnlForm.add(new JLabel("ID Área/Carrera:"));
        txtArea = new JTextField("1");
        pnlForm.add(txtArea);

        JButton btnGuardar = new JButton("Registrar Alumno");
        btnGuardar.addActionListener(e -> registrarAlumno());
        pnlForm.add(btnGuardar);

        JButton btnEliminar = new JButton("Baja de Alumno Seleccionado");
        btnEliminar.addActionListener(e -> eliminarAlumno());
        pnlForm.add(btnEliminar);

        modeloAlumnos = new DefaultTableModel(new String[]{"Control", "Nombre", "Apellido", "Hojas", "Semestre", "Área"}, 0);
        tablaAlumnos = new JTable(modeloAlumnos);

        panel.add(pnlForm, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaAlumnos), BorderLayout.CENTER);

        return panel;
    }

    private void registrarAlumno() {
        String sql = "INSERT INTO alumno (numero_control, nombre_1, apellido_1, password_alumno, hojas_disponibles, semestre, id_area) VALUES (?, ?, ?, 'hash_default', ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtControl.getText().trim());
            ps.setString(2, txtNombre1.getText().trim());
            ps.setString(3, txtApellido1.getText().trim());
            ps.setInt(4, Integer.parseInt(txtHojas.getText().trim()));
            ps.setString(5, txtSemestre.getText().trim());
            ps.setInt(6, Integer.parseInt(txtArea.getText().trim()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Alumno registrado correctamente.");
            cargarAlumnos();
            cargarBitacora();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de Trigger/BD: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Revisa los campos numéricos.", "Error Datos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarAlumno() {
        int fila = tablaAlumnos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un alumno de la tabla.");
            return;
        }
        String control = modeloAlumnos.getValueAt(fila, 0).toString();
        String sql = "DELETE FROM alumno WHERE numero_control = ?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, control);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Alumno eliminado.");
            cargarAlumnos();
            cargarBitacora();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarAlumnos() {
        modeloAlumnos.setRowCount(0);
        String sql = "SELECT numero_control, nombre_1, apellido_1, hojas_disponibles, semestre, id_area FROM alumno LIMIT 50";
        try (Connection con = Conexion.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                modeloAlumnos.addRow(new Object[]{
                        rs.getString("numero_control"),
                        rs.getString("nombre_1"),
                        rs.getString("apellido_1"),
                        rs.getInt("hojas_disponibles"),
                        rs.getString("semestre"),
                        rs.getInt("id_area")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ---------------------------------------------------------
    // PANEL: IMPRESIONES (Dispara trg_impresion)
    // ---------------------------------------------------------
    private JPanel crearPanelImpresiones() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Nombre de Archivo:"));
        txtArchivo = new JTextField("practica_java.pdf");
        panel.add(txtArchivo);

        panel.add(new JLabel("Número de Páginas:"));
        txtPaginas = new JTextField("5");
        panel.add(txtPaginas);

        panel.add(new JLabel("No. Control Alumno (Opcional):"));
        txtControlImp = new JTextField();
        panel.add(txtControlImp);

        panel.add(new JLabel("ID Docente (Opcional):"));
        txtDocenteImp = new JTextField();
        panel.add(txtDocenteImp);

        JButton btnImprimir = new JButton("Mandar a Imprimir");
        btnImprimir.addActionListener(e -> registrarImpresion());
        panel.add(btnImprimir);

        return panel;
    }

    private void registrarImpresion() {
        String sql = "INSERT INTO impresion (nombre_archivo, num_paginas, numero_control, id_docente) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtArchivo.getText().trim());
            ps.setInt(2, Integer.parseInt(txtPaginas.getText().trim()));
            
            String ctrl = txtControlImp.getText().trim();
            String doc = txtDocenteImp.getText().trim();

            ps.setString(3, ctrl.isEmpty() ? null : ctrl);
            ps.setString(4, doc.isEmpty() ? null : doc);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Impresión registrada. El trigger ha descontado hojas y registrado la bitácora.");
            cargarAlumnos();
            cargarBitacora();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error del Trigger de Impresión:\n" + ex.getMessage(), "Error de Integridad SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El número de páginas debe ser un entero.", "Error Datos", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------------------------------------------------------
    // PANEL: MOVIMIENTOS DE HOJAS (Dispara trg_movimiento)
    // ---------------------------------------------------------
    private JPanel crearPanelMovimientos() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Tipo Movimiento:"));
        cbTipoMov = new JComboBox<>(new String[]{"Adquisicion", "Inicializacion", "Asignacion_Docente", "Correccion_Positiva", "Correccion_Negativa"});
        panel.add(cbTipoMov);

        panel.add(new JLabel("Cantidad Hojas:"));
        txtCantidadMov = new JTextField("20");
        panel.add(txtCantidadMov);

        panel.add(new JLabel("Folio Pago (opcional):"));
        txtFolioMov = new JTextField("FOLIO-100");
        panel.add(txtFolioMov);

        panel.add(new JLabel("ID Admin Operador:"));
        txtAdminMov = new JTextField("admin01");
        panel.add(txtAdminMov);

        panel.add(new JLabel("No. Control Alumno:"));
        txtControlMov = new JTextField();
        panel.add(txtControlMov);

        panel.add(new JLabel("ID Docente:"));
        txtDocenteMov = new JTextField();
        panel.add(txtDocenteMov);

        JButton btnMov = new JButton("Aplicar Movimiento");
        btnMov.addActionListener(e -> aplicarMovimiento());
        panel.add(btnMov);

        return panel;
    }

    private void aplicarMovimiento() {
        String sql = "INSERT INTO movimiento_hojas (tipo_movimiento, cantidad_hojas, folio_pago, id_admin, numero_control, id_docente) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cbTipoMov.getSelectedItem().toString());
            ps.setInt(2, Integer.parseInt(txtCantidadMov.getText().trim()));
            
            String folio = txtFolioMov.getText().trim();
            ps.setString(3, folio.isEmpty() ? null : folio);
            ps.setString(4, txtAdminMov.getText().trim());

            String ctrl = txtControlMov.getText().trim();
            String doc = txtDocenteMov.getText().trim();

            ps.setString(5, ctrl.isEmpty() ? null : ctrl);
            ps.setString(6, doc.isEmpty() ? null : doc);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Movimiento aplicado exitosamente.");
            cargarAlumnos();
            cargarBitacora();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error del Trigger de Movimiento:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Verifica la cantidad de hojas.", "Error Datos", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------------------------------------------------------
    // PANEL: BITÁCORA (Consulta resultados de triggers)
    // ---------------------------------------------------------
    private JPanel crearPanelBitacora() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        modeloBitacora = new DefaultTableModel(new String[]{
                "ID", "Tabla", "Operación", "Usuario BD", "Fecha", "ID Reg", "Descr."
        }, 0);
        tablaBitacora = new JTable(modeloBitacora);

        JButton btnRefrescar = new JButton("Actualizar Bitácora Manualmente");
        btnRefrescar.addActionListener(e -> cargarBitacora());

        panel.add(btnRefrescar, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaBitacora), BorderLayout.CENTER);

        return panel;
    }

    private void cargarBitacora() {
        modeloBitacora.setRowCount(0);
        String sql = "SELECT id_bitacora, tabla_afectada, operacion, usuario_bd, fecha_movimiento, id_registro, descripcion FROM bitacora_impresiones ORDER BY id_bitacora DESC";
        try (Connection con = Conexion.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                modeloBitacora.addRow(new Object[]{
                        rs.getInt("id_bitacora"),
                        rs.getString("tabla_afectada"),
                        rs.getString("operacion"),
                        rs.getString("usuario_bd"),
                        rs.getTimestamp("fecha_movimiento"),
                        rs.getString("id_registro"),
                        rs.getString("descripcion")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}