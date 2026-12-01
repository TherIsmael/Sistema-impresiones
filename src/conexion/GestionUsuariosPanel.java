package src.conexion;

import javax.swing.*;
import java.awt.*;

public class GestionUsuariosPanel extends JPanel {

    private GestionAlumnosPanel panelAlumnos;
    private GestionDocentesPanel panelDocentes;

    public GestionUsuariosPanel() {
        setLayout(new BorderLayout());

        panelAlumnos = new GestionAlumnosPanel();
        panelDocentes = new GestionDocentesPanel();

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.addTab("Alumnos", panelAlumnos);
        subTabs.addTab("Docentes", panelDocentes);

        add(subTabs, BorderLayout.CENTER);
    }

    public GestionAlumnosPanel getPanelAlumnos() { return panelAlumnos; }
    public GestionDocentesPanel getPanelDocentes() { return panelDocentes; }
}