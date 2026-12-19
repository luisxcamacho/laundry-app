package com.laundry;

import com.laundry.dao.ConexionSQLite;
import com.laundry.view.VentanaPrincipal;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        ConexionSQLite.inicializarBD();

        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}