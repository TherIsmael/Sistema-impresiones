package src.conexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DocenteWindow extends JFrame {

    private Usuario docenteSesion;
    private JLabel lblSaldo;
    private JTextField txtArchivo;
    private JTextField txtPaginas;
    private JTable tablaHistorial;
    private DefaultTableModel modelHistorial;

    public DocenteWindow(Usuario docente) {
        this.docenteSesion = docente;
        setTitle("Portal Docente - " + docente.getNombreCompleto());
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Enviar Impresión", crearPanelImpresion());
        tabs.addTab("Mi Historial", crearPanelHistorial());

        add(tabs);
        actualizarHistorial();
    }

    private JPanel crearPanelImpresion() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Solicitud de Impresión"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblSaldo = new JLabel("Hojas Disponibles: " + docenteSesion.getHojasDisponibles());
        lblSaldo.setFont(new Font("SansSerif", Font.BOLD, 14));

        txtArchivo = new JTextField(15);
        txtPaginas = new JTextField(15);
        JButton btnImprimir = new JButton("Imprimir Documento");

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; panel.add(lblSaldo, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("ID Docente:"), gbc);
        JTextField txtID = new JTextField(docenteSesion.getId());
        txtID.setEditable(false);
        gbc.gridx = 1; panel.add(txtID, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Nombre del Archivo:"), gbc);
        gbc.gridx = 1; panel.add(txtArchivo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Número de Páginas:"), gbc);
        gbc.gridx = 1; panel.add(txtPaginas, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnImprimir, gbc);

        btnImprimir.addActionListener(e -> mandarImpresion());
        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        modelHistorial = new DefaultTableModel(new String[]{"ID Impresión", "Archivo", "Páginas", "Fecha y Hora"}, 0);
        tablaHistorial = new JTable(modelHistorial);
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        return panel;
    }

    private void mandarImpresion() {
        String sql = "INSERT INTO impresion (nombre_archivo, num_paginas, id_docente) VALUES (?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int paginas = Integer.parseInt(txtPaginas.getText().trim());
            ps.setString(1, txtArchivo.getText().trim());
            ps.setInt(2, paginas);
            ps.setString(3, docenteSesion.getId());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Impresión enviada. Descuento aplicado por Trigger.");
            
            docenteSesion.setHojasDisponibles(docenteSesion.getHojasDisponibles() - paginas);
            lblSaldo.setText("Hojas Disponibles: " + docenteSesion.getHojasDisponibles());
            actualizarHistorial();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Disparador de BD rechazó la orden: " + ex.getMessage(), "Error en Impresión", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarHistorial() {
        modelHistorial.setRowCount(0);
        String sql = "SELECT id_impresion, nombre_archivo, num_paginas, fecha_hora FROM impresion WHERE id_docente = ? ORDER BY id_impresion DESC";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, docenteSesion.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelHistorial.addRow(new Object[]{
                    rs.getInt("id_impresion"),
                    rs.getString("nombre_archivo"),
                    rs.getInt("num_paginas"),
                    rs.getTimestamp("fecha_hora")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar historial: " + e.getMessage());
        }
    }
}