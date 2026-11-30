package src.conexion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.*;

public class AlumnoWindow extends JFrame {

    private Usuario alumnoSesion;
    private JLabel lblSaldoValor;
    private JLabel lblEstadoSaldo;
    private JLabel lblSaldoProyectado;
    private JTextField txtArchivo;
    private JTextField txtPaginas;
    private JTable tablaHistorial;
    private DefaultTableModel modelHistorial;

    public AlumnoWindow(Usuario alumno) {
        this.alumnoSesion = alumno;
        setTitle("Portal Estudiantil - Sistema de Impresiones");
        setSize(860, 580);
        setMinimumSize(new Dimension(760, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);

        JPanel header = UITheme.createTopHeader(
                "Portal Estudiantil",
                alumno.getNombreCompleto() + "  •  No. Control: " + alumno.getId(),
                this::cerrarSesion
        );
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(UITheme.BG_APP);
        body.setBorder(new EmptyBorder(18, 24, 24, 24));

        // Banner superior de Saldo Disponible
        body.add(crearBannerSaldo(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("  Nueva Impresión  ", crearPanelImpresion());
        tabs.addTab("  Historial de Impresiones  ", crearPanelHistorial());

        body.add(tabs, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        add(root);
        actualizarVisualSaldo();
        actualizarHistorial();
    }

    private JPanel crearBannerSaldo() {
        JPanel card = UITheme.createCard(new BorderLayout(), 18);

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 4));
        left.setOpaque(false);

        JLabel lblTitulo = new JLabel("SALDO DISPONIBLE PARA IMPRESIÓN");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitulo.setForeground(UITheme.TEXT_MUTED);

        lblEstadoSaldo = new JLabel("Cuenta activa y lista para imprimir");
        lblEstadoSaldo.setFont(UITheme.FONT_SUBTITLE);

        left.add(lblTitulo);
        left.add(lblEstadoSaldo);

        lblSaldoValor = new JLabel(alumnoSesion.getHojasDisponibles() + " hojas");
        lblSaldoValor.setFont(new Font("SansSerif", Font.BOLD, 28));

        card.add(left, BorderLayout.WEST);
        card.add(lblSaldoValor, BorderLayout.EAST);
        return card;
    }

    private JPanel crearPanelImpresion() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BG_APP);

        JPanel card = UITheme.createCard(new GridBagLayout(), 26);
        card.setPreferredSize(new Dimension(540, 310));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitulo = new JLabel("Enviar Documento a Cola de Impresión");
        lblTitulo.setFont(UITheme.FONT_SECTION);
        lblTitulo.setForeground(UITheme.TEXT_MAIN);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 16, 0);
        card.add(lblTitulo, gbc);

        gbc.gridwidth = 1;

        // Fila 1: Número de control (solo lectura)
        gbc.gridx = 0; gbc.gridy = 1; gbc.insets = new Insets(6, 0, 6, 12);
        JLabel lblNc = new JLabel("Número de Control:");
        lblNc.setFont(UITheme.FONT_BOLD);
        card.add(lblNc, gbc);

        JTextField txtNC = new JTextField(alumnoSesion.getId());
        txtNC.setEditable(false);
        txtNC.setPreferredSize(new Dimension(0, 36));
        gbc.gridx = 1; gbc.insets = new Insets(6, 0, 6, 0);
        card.add(txtNC, gbc);

        // Fila 2: Archivo + Selector JFileChooser
        gbc.gridx = 0; gbc.gridy = 2; gbc.insets = new Insets(6, 0, 6, 12);
        JLabel lblArch = new JLabel("Nombre del Archivo:");
        lblArch.setFont(UITheme.FONT_BOLD);
        card.add(lblArch, gbc);

        JPanel archivoPanel = new JPanel(new BorderLayout(8, 0));
        archivoPanel.setOpaque(false);

        txtArchivo = new JTextField();
        txtArchivo.setPreferredSize(new Dimension(0, 36));
        txtArchivo.putClientProperty("JTextField.placeholderText", "Ej. Practica_Final_BD.pdf");

        JButton btnExaminar = new JButton("Explorar...");
        UITheme.styleSecondaryButton(btnExaminar);
        btnExaminar.addActionListener(e -> seleccionarArchivo());

        archivoPanel.add(txtArchivo, BorderLayout.CENTER);
        archivoPanel.add(btnExaminar, BorderLayout.EAST);

        gbc.gridx = 1; gbc.insets = new Insets(6, 0, 6, 0);
        card.add(archivoPanel, gbc);

        // Fila 3: Número de páginas + cálculo de saldo proyectado
        gbc.gridx = 0; gbc.gridy = 3; gbc.insets = new Insets(6, 0, 6, 12);
        JLabel lblPag = new JLabel("Número de Páginas:");
        lblPag.setFont(UITheme.FONT_BOLD);
        card.add(lblPag, gbc);

        txtPaginas = new JTextField();
        txtPaginas.setPreferredSize(new Dimension(0, 36));
        txtPaginas.putClientProperty("JTextField.placeholderText", "Ej. 12");

        gbc.gridx = 1; gbc.insets = new Insets(6, 0, 6, 0);
        card.add(txtPaginas, gbc);

        // Etiqueta dinámica de saldo después de imprimir
        lblSaldoProyectado = new JLabel("Ingresa las páginas para calcular tu saldo restante.");
        lblSaldoProyectado.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblSaldoProyectado.setForeground(UITheme.TEXT_MUTED);

        gbc.gridx = 1; gbc.gridy = 4; gbc.insets = new Insets(2, 0, 14, 0);
        card.add(lblSaldoProyectado, gbc);

        txtPaginas.getDocument().addDocumentListener(new DocumentListener() {
            private void calcular() {
                try {
                    int p = Integer.parseInt(txtPaginas.getText().trim());
                    int restante = alumnoSesion.getHojasDisponibles() - p;
                    if (p <= 0) {
                        lblSaldoProyectado.setText("Ingresa un número mayor a 0.");
                        lblSaldoProyectado.setForeground(UITheme.WARNING);
                    } else if (restante < 0) {
                        lblSaldoProyectado.setText("Saldo insuficiente (te faltan " + Math.abs(restante) + " hojas).");
                        lblSaldoProyectado.setForeground(UITheme.DANGER);
                    } else {
                        lblSaldoProyectado.setText("Saldo después de imprimir: " + restante + " hojas.");
                        lblSaldoProyectado.setForeground(UITheme.SUCCESS);
                    }
                } catch (NumberFormatException ex) {
                    lblSaldoProyectado.setText("Ingresa las páginas para calcular tu saldo restante.");
                    lblSaldoProyectado.setForeground(UITheme.TEXT_MUTED);
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { calcular(); }
            @Override public void removeUpdate(DocumentEvent e) { calcular(); }
            @Override public void changedUpdate(DocumentEvent e) { calcular(); }
        });

        // Botón Imprimir
        JButton btnImprimir = new JButton("Confirmar e Imprimir");
        UITheme.stylePrimaryButton(btnImprimir);
        btnImprimir.setPreferredSize(new Dimension(0, 40));
        btnImprimir.addActionListener(e -> mandarImpresion());

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(6, 0, 0, 0);
        card.add(btnImprimir, gbc);

        wrapper.add(card);
        return wrapper;
    }

    private JPanel crearPanelHistorial() {
        JPanel card = UITheme.createCard(new BorderLayout(0, 12), 16);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel lblTitulo = new JLabel("Registro Histórico de Trabajos Enviados");
        lblTitulo.setFont(UITheme.FONT_SECTION);
        lblTitulo.setForeground(UITheme.TEXT_MAIN);

        JButton btnRefrescar = new JButton("Actualizar");
        UITheme.styleSecondaryButton(btnRefrescar);
        btnRefrescar.addActionListener(e -> actualizarHistorial());

        topBar.add(lblTitulo, BorderLayout.WEST);
        topBar.add(btnRefrescar, BorderLayout.EAST);

        modelHistorial = new DefaultTableModel(new String[]{"ID Impresión", "Archivo", "Páginas", "Fecha y Hora"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaHistorial = new JTable(modelHistorial);
        UITheme.styleTable(tablaHistorial);

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        return card;
    }

    private void seleccionarArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar documento a imprimir");
        chooser.setFileFilter(new FileNameExtensionFilter("Documentos (PDF, Word, Texto)", "pdf", "doc", "docx", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            txtArchivo.setText(archivo.getName());
            txtPaginas.requestFocus();
        }
    }

    private void mandarImpresion() {
        String archivo = txtArchivo.getText().trim();
        String paginasStr = txtPaginas.getText().trim();

        if (archivo.isEmpty() || paginasStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Indica el nombre del archivo y el número de páginas.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int paginas;
        try {
            paginas = Integer.parseInt(paginasStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El número de páginas debe ser un valor numérico entero.", "Dato Inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO impresion (nombre_archivo, num_paginas, numero_control) VALUES (?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, archivo);
            ps.setInt(2, paginas);
            ps.setString(3, alumnoSesion.getId());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Impresión enviada con éxito (" + paginas + " páginas).", "Impresión Completada", JOptionPane.INFORMATION_MESSAGE);

            alumnoSesion.setHojasDisponibles(alumnoSesion.getHojasDisponibles() - paginas);
            actualizarVisualSaldo();
            txtArchivo.setText("");
            txtPaginas.setText("");
            actualizarHistorial();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Validación de Trigger rechazada:\n" + ex.getMessage(), "Saldo / Datos Inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarVisualSaldo() {
        int saldo = alumnoSesion.getHojasDisponibles();
        lblSaldoValor.setText(saldo + " hojas");
        if (saldo > 20) {
            lblSaldoValor.setForeground(UITheme.SUCCESS);
            lblEstadoSaldo.setText("Saldo óptimo disponible");
            lblEstadoSaldo.setForeground(UITheme.TEXT_MUTED);
        } else if (saldo > 0) {
            lblSaldoValor.setForeground(UITheme.WARNING);
            lblEstadoSaldo.setText("Saldo bajo — considera solicitar una recarga en ventanilla");
            lblEstadoSaldo.setForeground(UITheme.WARNING);
        } else {
            lblSaldoValor.setForeground(UITheme.DANGER);
            lblEstadoSaldo.setText("Sin hojas disponibles — acude con el administrador");
            lblEstadoSaldo.setForeground(UITheme.DANGER);
        }
    }

    private void actualizarHistorial() {
        modelHistorial.setRowCount(0);
        String sql = "SELECT id_impresion, nombre_archivo, num_paginas, fecha_hora FROM impresion WHERE numero_control = ? ORDER BY id_impresion DESC";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, alumnoSesion.getId());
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

    private void cerrarSesion() {
        new LoginWindow().setVisible(true);
        dispose();
    }
}