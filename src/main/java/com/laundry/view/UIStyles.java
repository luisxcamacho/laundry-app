package com.laundry.view;

import javax.swing.*;
import java.awt.*;

public class UIStyles {

    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 18);
    public static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FUENTE_MONTO = new Font("SansSerif", Font.BOLD, 24);

    public static final Color AZUL = new Color(0, 120, 215);
    public static final Color VERDE = new Color(0, 140, 60);
    public static final Color ROJO = new Color(180, 50, 50);
    public static final Color TEXTO_ALERTA = new Color(160, 0, 0);

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_NORMAL);
        return l;
    }

    public static JTextField campoTexto() {
        JTextField t = new JTextField();
        t.setFont(FUENTE_NORMAL);
        return t;
    }

    public static JButton boton(String texto, Color fondo, Color letra) {
        JButton b = new JButton(texto);
        b.setFont(FUENTE_NEGRITA);
        b.setBackground(fondo);
        b.setForeground(letra);
        b.setFocusPainted(false);
        return b;
    }

    public static void mostrarError(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}