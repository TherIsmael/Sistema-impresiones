package src.conexion;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;

public class App {
    public static void main(String[] args) {
        try {
            // Tema moderno FlatLaf Light
            FlatLightLaf.setup();

            // Ajustes globales de bordes redondeados y controles limpios
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("TabbedPane.tabHeight", 38);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("defaultFont", new Font("SansSerif", Font.PLAIN, 13));
        } catch (Exception ex) {
            System.err.println("No se pudo cargar FlatLaf, usando estilo por defecto: " + ex.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }
}