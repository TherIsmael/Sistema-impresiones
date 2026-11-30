package src.conexion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UITheme {

    // Paleta Corporativa Limpia (Estilo macOS / SaaS Moderno)
    public static final Color BG_APP = new Color(245, 247, 250);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color PRIMARY = new Color(37, 99, 235);       // Azul institucional
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);
    public static final Color SUCCESS = new Color(22, 163, 74);       // Verde saldo saludable
    public static final Color WARNING = new Color(217, 119, 6);       // Ámbar saldo bajo
    public static final Color DANGER = new Color(220, 38, 38);        // Rojo crítico / cerrar sesión
    public static final Color TEXT_MAIN = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color ROW_ALT = new Color(248, 250, 252);

    // Tipografía consistente
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 26);

    /**
     * Crea una tarjeta blanca con borde sutil y padding interno.
     */
    public static JPanel createCard(LayoutManager layout, int padding) {
        JPanel card = new JPanel(layout);
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(padding, padding, padding, padding)
        ));
        return card;
    }

    /**
     * Crea una tarjeta KPI para métricas superiores.
     */
    public static JPanel createKpiCard(String titulo, JLabel lblValor, Color acento) {
        JPanel card = createCard(new BorderLayout(0, 6), 16);

        JPanel barraSuperior = new JPanel();
        barraSuperior.setBackground(acento);
        barraSuperior.setPreferredSize(new Dimension(0, 4));

        JLabel lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitulo.setForeground(TEXT_MUTED);

        lblValor.setFont(FONT_KPI);
        lblValor.setForeground(TEXT_MAIN);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(barraSuperior, BorderLayout.NORTH);
        top.add(lblTitulo, BorderLayout.CENTER);

        card.add(top, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    /**
     * Estiliza una JTable con filas espaciadas, cabecera limpia y alineación.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_MAIN);
        table.setBackground(BG_CARD);
        table.setGridColor(BORDER_LIGHT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_MAIN);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFocus, row, col);
                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : ROW_ALT);
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    /**
     * Estiliza un botón principal (acción primaria).
     */
    public static void stylePrimaryButton(JButton btn) {
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 38));
        btn.putClientProperty("JButton.buttonType", "roundRect");
    }

    /**
     * Estiliza un botón secundario (neutro).
     */
    public static void styleSecondaryButton(JButton btn) {
        btn.setBackground(new Color(241, 245, 249));
        btn.setForeground(TEXT_MAIN);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 36));
        btn.putClientProperty("JButton.buttonType", "roundRect");
    }

    /**
     * Estiliza un botón de Cerrar Sesión.
     */
    public static void styleLogoutButton(JButton btn) {
        btn.setBackground(new Color(254, 226, 226));
        btn.setForeground(DANGER);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
    }

    /**
     * Barra superior reutilizable con título, subtítulo de sesión y botón Cerrar Sesión.
     */
    public static JPanel createTopHeader(String titulo, String subtitulo, Runnable onLogout) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        infoPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(titulo);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(TEXT_MAIN);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(FONT_SUBTITLE);
        lblSub.setForeground(TEXT_MUTED);

        infoPanel.add(lblTitle);
        infoPanel.add(lblSub);

        JButton btnSalir = new JButton("Cerrar Sesión");
        styleLogoutButton(btnSalir);
        btnSalir.addActionListener(e -> onLogout.run());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        rightPanel.setOpaque(false);
        rightPanel.add(btnSalir);

        header.add(infoPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }
}