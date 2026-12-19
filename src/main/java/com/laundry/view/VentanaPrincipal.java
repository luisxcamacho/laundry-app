package com.laundry.view;

import javax.swing.*;

public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        super("Lavandería Lagunilla - Piloto");

        // Icono
        java.net.URL iconUrl = getClass().getResource("/icono.png");
        if (iconUrl != null) {
            setIconImage(new ImageIcon(iconUrl).getImage());
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        // Abrir siempre maximizada al iniciar
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        PanelNuevaNota panelNueva = new PanelNuevaNota();
        PanelBuscarNotas panelBuscar = new PanelBuscarNotas();

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(UIStyles.FUENTE_TITULO);
        pestanas.addTab("  Nueva Nota  ", panelNueva);
        pestanas.addTab("  Buscar / Entregar  ", panelBuscar);

        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedIndex() == 1) {
                panelBuscar.cargarNotas();
            }
        });

        add(pestanas);
        panelBuscar.cargarNotas();
    }
}