package com.laundry.view;

import com.laundry.dao.NotaDAO;
import com.laundry.model.Nota;
import com.laundry.service.NotaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PanelBuscarNotas extends JPanel {

    private final NotaDAO notaDAO = new NotaDAO();

    private JTextField txtBuscar;
    private JCheckBox chkSoloPendientes;
    private DefaultTableModel modeloNotas;
    private JTable tablaNotas;

    public PanelBuscarNotas() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        txtBuscar = UIStyles.campoTexto();
        txtBuscar.setColumns(18);
        txtBuscar.addActionListener(e -> cargarNotas());

        chkSoloPendientes = new JCheckBox("Solo pendientes", true);
        chkSoloPendientes.setFont(UIStyles.FUENTE_NORMAL);
        chkSoloPendientes.addActionListener(e -> cargarNotas());

        JButton btnBuscar = UIStyles.boton("Buscar", UIStyles.AZUL, Color.WHITE);
        btnBuscar.addActionListener(e -> cargarNotas());

        JButton btnEntregar = UIStyles.boton("Marcar ENTREGADA y pagada", UIStyles.VERDE, Color.WHITE);
        btnEntregar.addActionListener(e -> marcarNotaEntregada());

        barra.add(UIStyles.etiqueta("Folio o Cliente:"));
        barra.add(txtBuscar);
        barra.add(chkSoloPendientes);
        barra.add(btnBuscar);
        barra.add(btnEntregar);

        modeloNotas = new DefaultTableModel(
                new String[]{"ID", "Folio", "Cliente", "Recepción", "Entrega Prom.", "Total", "A Cuenta", "Resta", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaNotas = new JTable(modeloNotas);
        tablaNotas.setFont(UIStyles.FUENTE_NORMAL);
        tablaNotas.setRowHeight(32);
        tablaNotas.getTableHeader().setFont(UIStyles.FUENTE_NEGRITA);
        tablaNotas.getColumnModel().getColumn(0).setMaxWidth(55);

        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(tablaNotas), BorderLayout.CENTER);
    }

    public void cargarNotas() {
        try {
            List<Nota> notas = notaDAO.buscarNotas(txtBuscar.getText(), chkSoloPendientes.isSelected());
            modeloNotas.setRowCount(0);
            for (Nota n : notas) {
                modeloNotas.addRow(new Object[]{
                        n.getId(),
                        n.getFolio(),
                        n.getNombreCliente(),
                        n.getFechaRecepcion(),
                        n.getFechaEntregaPrometida(),
                        String.format("$%.0f", n.getTotal()),
                        String.format("$%.0f", n.getACuenta()),
                        String.format("$%.0f", n.getResta()),
                        n.getEstado()
                });
            }
        } catch (SQLException e) {
            UIStyles.mostrarError(this, "Error al buscar notas: " + e.getMessage());
        }
    }

    private void marcarNotaEntregada() {
        int fila = tablaNotas.getSelectedRow();
        if (fila < 0) {
            UIStyles.mostrarError(this, "Selecciona una nota de la tabla.");
            return;
        }
        String estado = String.valueOf(modeloNotas.getValueAt(fila, 8));
        if ("ENTREGADA".equals(estado)) {
            UIStyles.mostrarError(this, "Esa nota ya está marcada como ENTREGADA.");
            return;
        }
        int id = (int) modeloNotas.getValueAt(fila, 0);
        String folio = String.valueOf(modeloNotas.getValueAt(fila, 1));
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Marcar la nota " + folio + " como ENTREGADA y liquidada?",
                "Confirmar entrega", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                notaDAO.marcarEntregada(id, NotaService.fechaHoraActualTexto());
                cargarNotas();
            } catch (SQLException e) {
                UIStyles.mostrarError(this, "Error al actualizar la nota: " + e.getMessage());
            }
        }
    }
}