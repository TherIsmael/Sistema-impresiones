package src.conexion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class AdminWindow extends JFrame {

    private Usuario adminSesion;
    private JTabbedPane tabs;

    // KPIs
    private JLabel lblKpiAlumnos;
    private JLabel lblKpiDocentes;
    private JLabel lblKpiHojasTotales;
    private JLabel lblKpiMovimientos;

    // Tablas y modelos
    private JTable tablaAlumnos;
    private JTable tablaDocentes;
    private JTable tablaBitacora;
    private DefaultTableModel modelAlumnos;
    private DefaultTableModel modelDocentes;
    private DefaultTableModel modelBitacora;

    // Filtros
    private TableRowSorter<DefaultTableModel> sorterAlumnos;
    private TableRowSorter<DefaultTableModel> sorterDocentes;
    private TableRowSorter<DefaultTableModel> sorterBitacora;

    // Formulario de Recarga
    private JTextField txtRecargaUsuario;
    private JTextField txtRecargaHojas;
    private JTextField txtRecargaFolio;
    private JComboBox<String> cbTipoDestino;

    public AdminWindow(Usuario admin) {
        this.adminSesion = admin;
        setTitle("Panel Administrativo - Sistema de Impresiones");
        setSize(1080, 720);
        setMinimumSize(new Dimension(920, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);

        // Encabezado Superior
        JPanel header = UITheme.createTopHeader(
                "Panel Administrativo",
                "Sesión activa: " + admin.getNombreCompleto() + "  •  ID: " + admin.getId(),
                this::cerrarSesion
        );
        root.add(header, BorderLayout.NORTH);

        // Contenedor Central (KPIs + Pestañas)
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(UITheme.BG_APP);
        body.setBorder(new EmptyBorder(18, 24, 24, 24));

        body.add(crearPanelKpis(), BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("Gestión de Usuarios", new GestionUsuariosPanel());
        tabs.addTab("Gestión de Alumnos", crearPanelAlumnos());
        tabs.addTab("Gestión de Docentes", crearPanelDocentes());
        tabs.addTab("Recarga de Hojas", crearPanelRecargas());
        tabs.addTab("Bitácora de Triggers", crearPanelBitacora());
        

        body.add(tabs, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        add(root);
        refrescarTodo();
    }

    private JPanel crearPanelKpis() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 0));
        grid.setOpaque(false);

        lblKpiAlumnos = new JLabel("0");
        lblKpiDocentes = new JLabel("0");
        lblKpiHojasTotales = new JLabel("0");
        lblKpiMovimientos = new JLabel("0");

        grid.add(UITheme.createKpiCard("Alumnos Registrados", lblKpiAlumnos, UITheme.PRIMARY));
        grid.add(UITheme.createKpiCard("Docentes Activos", lblKpiDocentes, new Color(124, 58, 237)));
        grid.add(UITheme.createKpiCard("Hojas en Circulación", lblKpiHojasTotales, UITheme.SUCCESS));
        grid.add(UITheme.createKpiCard("Registros en Bitácora", lblKpiMovimientos, UITheme.WARNING));

        return grid;
    }

    private JPanel crearPanelAlumnos() {
        JPanel card = UITheme.createCard(new BorderLayout(0, 12), 16);

        // Barra superior con buscador y acciones
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JTextField txtBuscar = new JTextField();
        txtBuscar.setPreferredSize(new Dimension(280, 36));
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar por No. Control, nombre o semestre...");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);

        JButton btnRecargarSel = new JButton("Recargar Seleccionado");
        UITheme.stylePrimaryButton(btnRecargarSel);
        btnRecargarSel.addActionListener(e -> enviarAlumnoARecarga());

        JButton btnRefrescar = new JButton("Actualizar");
        UITheme.styleSecondaryButton(btnRefrescar);
        btnRefrescar.addActionListener(e -> refrescarTodo());

        botones.add(btnRefrescar);
        botones.add(btnRecargarSel);

        JLabel lblHint = new JLabel("Doble clic en un alumno para ir directo a recargarle hojas");
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblHint.setForeground(UITheme.TEXT_MUTED);

        JPanel leftBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBar.setOpaque(false);
        leftBar.add(txtBuscar);
        leftBar.add(lblHint);

        topBar.add(leftBar, BorderLayout.WEST);
        topBar.add(botones, BorderLayout.EAST);

        // Tabla de Alumnos
        modelAlumnos = new DefaultTableModel(new String[]{"No. Control", "Nombre", "Apellido", "Hojas Disponibles", "Semestre", "ID Área"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaAlumnos = new JTable(modelAlumnos);
        UITheme.styleTable(tablaAlumnos);

        sorterAlumnos = new TableRowSorter<>(modelAlumnos);
        tablaAlumnos.setRowSorter(sorterAlumnos);
        agregarFiltroTiempoReal(txtBuscar, sorterAlumnos);

        // Doble clic para enviar a recarga
        tablaAlumnos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    enviarAlumnoARecarga();
                }
            }
        });

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(tablaAlumnos), BorderLayout.CENTER);
        return card;
    }

    private JPanel crearPanelDocentes() {
        JPanel card = UITheme.createCard(new BorderLayout(0, 12), 16);

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JTextField txtBuscar = new JTextField();
        txtBuscar.setPreferredSize(new Dimension(280, 36));
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar por ID Docente o nombre...");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);

        JButton btnRecargarSel = new JButton("Recargar Seleccionado");
        UITheme.stylePrimaryButton(btnRecargarSel);
        btnRecargarSel.addActionListener(e -> enviarDocenteARecarga());

        JButton btnRefrescar = new JButton("Actualizar");
        UITheme.styleSecondaryButton(btnRefrescar);
        btnRefrescar.addActionListener(e -> refrescarTodo());

        botones.add(btnRefrescar);
        botones.add(btnRecargarSel);

        JLabel lblHint = new JLabel("Doble clic en un docente para ir directo a recargarle hojas");
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblHint.setForeground(UITheme.TEXT_MUTED);

        JPanel leftBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBar.setOpaque(false);
        leftBar.add(txtBuscar);
        leftBar.add(lblHint);

        topBar.add(leftBar, BorderLayout.WEST);
        topBar.add(botones, BorderLayout.EAST);

        modelDocentes = new DefaultTableModel(new String[]{"ID Docente", "Nombre", "Apellido", "Hojas Disponibles"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaDocentes = new JTable(modelDocentes);
        UITheme.styleTable(tablaDocentes);

        sorterDocentes = new TableRowSorter<>(modelDocentes);
        tablaDocentes.setRowSorter(sorterDocentes);
        agregarFiltroTiempoReal(txtBuscar, sorterDocentes);

        tablaDocentes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    enviarDocenteARecarga();
                }
            }
        });

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(tablaDocentes), BorderLayout.CENTER);
        return card;
    }

    private JPanel crearPanelRecargas() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BG_APP);

        JPanel formCard = UITheme.createCard(new GridBagLayout(), 28);
        formCard.setPreferredSize(new Dimension(520, 410));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitulo = new JLabel("Acreditación de Hojas Adicionales");
        lblTitulo.setFont(UITheme.FONT_SECTION);
        lblTitulo.setForeground(UITheme.TEXT_MAIN);

        JLabel lblDesc = new JLabel("Ejecuta el procedimiento almacenado y registra el folio en auditoría.");
        lblDesc.setFont(UITheme.FONT_SUBTITLE);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 2, 0);
        formCard.add(lblTitulo, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 18, 0);
        formCard.add(lblDesc, gbc);

        gbc.gridwidth = 1;
        cbTipoDestino = new JComboBox<>(new String[]{"Alumno", "Docente"});
        cbTipoDestino.setPreferredSize(new Dimension(0, 36));

        txtRecargaUsuario = new JTextField();
        txtRecargaUsuario.setPreferredSize(new Dimension(0, 36));
        txtRecargaUsuario.putClientProperty("JTextField.placeholderText", "Ej. 24550264 o DOC-01");

        txtRecargaHojas = new JTextField();
        txtRecargaHojas.setPreferredSize(new Dimension(0, 36));
        txtRecargaHojas.putClientProperty("JTextField.placeholderText", "Ej. 100");

        txtRecargaFolio = new JTextField();
        txtRecargaFolio.setPreferredSize(new Dimension(0, 36));
        txtRecargaFolio.putClientProperty("JTextField.placeholderText", "Ej. FOL-2026-001");

        // Fila 1: Destinatario
        gbc.gridx = 0; gbc.gridy = 2; gbc.insets = new Insets(6, 0, 6, 12);
        formCard.add(crearEtiquetaCampo("Tipo de Destinatario:"), gbc);
        gbc.gridx = 1; gbc.insets = new Insets(6, 0, 6, 0);
        formCard.add(cbTipoDestino, gbc);

        // Fila 2: ID / Control
        gbc.gridx = 0; gbc.gridy = 3; gbc.insets = new Insets(6, 0, 6, 12);
        formCard.add(crearEtiquetaCampo("No. Control / ID Docente:"), gbc);
        gbc.gridx = 1; gbc.insets = new Insets(6, 0, 6, 0);
        formCard.add(txtRecargaUsuario, gbc);

        // Fila 3: Hojas + botones rápidos
        gbc.gridx = 0; gbc.gridy = 4; gbc.insets = new Insets(6, 0, 6, 12);
        formCard.add(crearEtiquetaCampo("Cantidad de Hojas:"), gbc);

        JPanel panelHojas = new JPanel(new BorderLayout(8, 0));
        panelHojas.setOpaque(false);
        panelHojas.add(txtRecargaHojas, BorderLayout.CENTER);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        quickBtns.setOpaque(false);
        for (int cant : new int[]{50, 100, 200}) {
            JButton b = new JButton("+" + cant);
            b.setFont(new Font("SansSerif", Font.BOLD, 11));
            b.addActionListener(e -> txtRecargaHojas.setText(String.valueOf(cant)));
            quickBtns.add(b);
        }
        panelHojas.add(quickBtns, BorderLayout.EAST);

        gbc.gridx = 1; gbc.insets = new Insets(6, 0, 6, 0);
        formCard.add(panelHojas, gbc);

        // Fila 4: Folio
        gbc.gridx = 0; gbc.gridy = 5; gbc.insets = new Insets(6, 0, 6, 12);
        formCard.add(crearEtiquetaCampo("Folio de Pago:"), gbc);
        gbc.gridx = 1; gbc.insets = new Insets(6, 0, 6, 0);
        formCard.add(txtRecargaFolio, gbc);

        // Botones de acción
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelAcciones.setOpaque(false);

        JButton btnLimpiar = new JButton("Limpiar");
        UITheme.styleSecondaryButton(btnLimpiar);
        btnLimpiar.addActionListener(e -> {
            txtRecargaUsuario.setText("");
            txtRecargaHojas.setText("");
            txtRecargaFolio.setText("");
        });

        JButton btnRecargar = new JButton("Procesar Recarga");
        UITheme.stylePrimaryButton(btnRecargar);
        btnRecargar.addActionListener(e -> procesarRecarga());

        panelAcciones.add(btnLimpiar);
        panelAcciones.add(btnRecargar);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(20, 0, 0, 0);
        formCard.add(panelAcciones, gbc);

        wrapper.add(formCard);
        return wrapper;
    }

    private JPanel crearPanelBitacora() {
        JPanel card = UITheme.createCard(new BorderLayout(0, 12), 16);

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JTextField txtBuscar = new JTextField();
        txtBuscar.setPreferredSize(new Dimension(320, 36));
        txtBuscar.putClientProperty("JTextField.placeholderText", "Filtrar por tabla, operación, usuario o descripción...");

        JButton btnRefrescar = new JButton("Actualizar Bitácora");
        UITheme.stylePrimaryButton(btnRefrescar);
        btnRefrescar.addActionListener(e -> cargarBitacora());

        topBar.add(txtBuscar, BorderLayout.WEST);
        topBar.add(btnRefrescar, BorderLayout.EAST);

        modelBitacora = new DefaultTableModel(new String[]{"ID", "Tabla", "Operación", "Usuario BD", "Fecha", "ID Registro", "Descripción"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaBitacora = new JTable(modelBitacora);
        UITheme.styleTable(tablaBitacora);

        // Ajustar anchos sugeridos de columnas
        tablaBitacora.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaBitacora.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaBitacora.getColumnModel().getColumn(2).setPreferredWidth(90);
        tablaBitacora.getColumnModel().getColumn(6).setPreferredWidth(280);

        sorterBitacora = new TableRowSorter<>(modelBitacora);
        tablaBitacora.setRowSorter(sorterBitacora);
        agregarFiltroTiempoReal(txtBuscar, sorterBitacora);

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(tablaBitacora), BorderLayout.CENTER);
        return card;
    }

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_MAIN);
        return lbl;
    }

    private void agregarFiltroTiempoReal(JTextField campo, TableRowSorter<DefaultTableModel> sorter) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            private void filtrar() {
                String texto = campo.getText().trim();
                if (texto.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(texto)));
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
    }

    private void enviarAlumnoARecarga() {
        int row = tablaAlumnos.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero un alumno de la tabla.", "Sin Selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tablaAlumnos.convertRowIndexToModel(row);
        String noControl = modelAlumnos.getValueAt(modelRow, 0).toString();
        cbTipoDestino.setSelectedItem("Alumno");
        txtRecargaUsuario.setText(noControl);
        tabs.setSelectedIndex(3);
        txtRecargaHojas.requestFocus();
    }

    private void enviarDocenteARecarga() {
        int row = tablaDocentes.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero un docente de la tabla.", "Sin Selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tablaDocentes.convertRowIndexToModel(row);
        String idDocente = modelDocentes.getValueAt(modelRow, 0).toString();
        cbTipoDestino.setSelectedItem("Docente");
        txtRecargaUsuario.setText(idDocente);
        tabs.setSelectedIndex(3);
        txtRecargaHojas.requestFocus();
    }

    private void procesarRecarga() {
        String usuarioDestino = txtRecargaUsuario.getText().trim();
        String hojasTexto = txtRecargaHojas.getText().trim();
        String folio = txtRecargaFolio.getText().trim();

        if (usuarioDestino.isEmpty() || hojasTexto.isEmpty() || folio.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos de la recarga son obligatorios.", "Datos Incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidadHojas;
        try {
            cantidadHojas = Integer.parseInt(hojasTexto);
            if (cantidadHojas <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad de hojas debe ser mayor a 0.", "Cantidad Inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingresa un número entero válido en cantidad de hojas.", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String call = "{CALL sp_recargar_hojas_adicionales(?, ?, ?, ?, ?)}";
        try (Connection con = Conexion.obtenerConexion();
             CallableStatement cs = con.prepareCall(call)) {

            cs.setString(1, adminSesion.getId());
            cs.setInt(2, cantidadHojas);
            cs.setString(3, folio);

            if ("Alumno".equals(cbTipoDestino.getSelectedItem())) {
                cs.setString(4, usuarioDestino);
                cs.setNull(5, Types.VARCHAR);
            } else {
                cs.setNull(4, Types.VARCHAR);
                cs.setString(5, usuarioDestino);
            }

            cs.execute();
            JOptionPane.showMessageDialog(this, "Recarga de " + cantidadHojas + " hojas procesada exitosamente.", "Recarga Exitosa", JOptionPane.INFORMATION_MESSAGE);
            txtRecargaHojas.setText("");
            txtRecargaFolio.setText("");
            refrescarTodo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en recarga:\n" + ex.getMessage(), "Error SQL / Disparador", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescarTodo() {
        int hojasAcumuladas = 0;
        hojasAcumuladas += cargarAlumnos();
        hojasAcumuladas += cargarDocentes();
        lblKpiHojasTotales.setText(String.valueOf(hojasAcumuladas));
        cargarBitacora();
    }

    private int cargarAlumnos() {
        modelAlumnos.setRowCount(0);
        int sumaHojas = 0;
        String sql = "SELECT numero_control, nombre_1, apellido_1, hojas_disponibles, semestre, id_area FROM alumno";
        try (Connection con = Conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int hojas = rs.getInt("hojas_disponibles");
                sumaHojas += hojas;
                modelAlumnos.addRow(new Object[]{
                        rs.getString("numero_control"),
                        rs.getString("nombre_1"),
                        rs.getString("apellido_1"),
                        hojas,
                        rs.getString("semestre"),
                        rs.getInt("id_area")
                });
            }
            lblKpiAlumnos.setText(String.valueOf(modelAlumnos.getRowCount()));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar alumnos: " + e.getMessage());
        }
        return sumaHojas;
    }

    private int cargarDocentes() {
        modelDocentes.setRowCount(0);
        int sumaHojas = 0;
        String sql = "SELECT id_docente, nombre_1, apellido_1, hojas_disponibles FROM docente";
        try (Connection con = Conexion.obtenerConexion();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int hojas = rs.getInt("hojas_disponibles");
                sumaHojas += hojas;
                modelDocentes.addRow(new Object[]{
                        rs.getString("id_docente"),
                        rs.getString("nombre_1"),
                        rs.getString("apellido_1"),
                        hojas
                });
            }
            lblKpiDocentes.setText(String.valueOf(modelDocentes.getRowCount()));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar docentes: " + e.getMessage());
        }
        return sumaHojas;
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
            lblKpiMovimientos.setText(String.valueOf(modelBitacora.getRowCount()));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar bitácora: " + e.getMessage());
        }
    }

    private void cerrarSesion() {
        new LoginWindow().setVisible(true);
        dispose();
    }
}