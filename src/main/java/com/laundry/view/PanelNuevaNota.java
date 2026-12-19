package com.laundry.view;

import com.laundry.dao.NotaDAO;
import com.laundry.dao.ServicioDAO;
import com.laundry.model.Cliente;
import com.laundry.model.DetalleNota;
import com.laundry.model.Nota;
import com.laundry.model.Servicio;
import com.laundry.service.NotaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PanelNuevaNota extends JPanel {

    private final ServicioDAO servicioDAO = new ServicioDAO();
    private final NotaDAO notaDAO = new NotaDAO();

    private JTextField txtFolio;
    private JTextField txtNombre;
    private JTextField txtTelefono;
    private JTextField txtEntregaPrometida;
    private JTextField txtAtendio;
    private JTextField txtObservaciones;

    private JComboBox<Servicio> cmbServicio;
    private JTextField txtConcepto;
    private JTextField txtCantidad;
    private JTextField txtPrecio;
    private DefaultTableModel modeloDetalle;
    private JTable tablaDetalle;
    private final List<DetalleNota> detallesActuales = new ArrayList<>();

    private JLabel lblTotal;
    private JTextField txtACuenta;
    private JLabel lblResta;

    public PanelNuevaNota() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(crearSeccionDatos(), BorderLayout.NORTH);
        add(crearSeccionServicios(), BorderLayout.CENTER);
        add(crearSeccionTotales(), BorderLayout.SOUTH);

        cargarServicios();
        reiniciarFormulario();
    }

    private JPanel crearSeccionDatos() {
        JPanel datos = new JPanel(new GridLayout(3, 4, 10, 10));
        datos.setBorder(BorderFactory.createTitledBorder(null, "Datos de la Nota", 0, 0, UIStyles.FUENTE_NEGRITA));

        txtFolio = UIStyles.campoTexto();
        txtNombre = UIStyles.campoTexto();
        txtTelefono = UIStyles.campoTexto();
        txtEntregaPrometida = UIStyles.campoTexto();
        txtAtendio = UIStyles.campoTexto();
        txtObservaciones = UIStyles.campoTexto();

        datos.add(UIStyles.etiqueta("Folio (ej. R-100): *"));
        datos.add(txtFolio);
        datos.add(UIStyles.etiqueta("Entrega prometida:"));
        datos.add(txtEntregaPrometida);

        datos.add(UIStyles.etiqueta("Cliente (Nombre): *"));
        datos.add(txtNombre);
        datos.add(UIStyles.etiqueta("Teléfono (opcional):"));
        datos.add(txtTelefono);

        datos.add(UIStyles.etiqueta("Atendió (opcional):"));
        datos.add(txtAtendio);
        datos.add(UIStyles.etiqueta("Notas / Suavizante:"));
        datos.add(txtObservaciones);

        return datos;
    }

    private JPanel crearSeccionServicios() {
        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBorder(BorderFactory.createTitledBorder(null, "Servicios / Prendas", 0, 0, UIStyles.FUENTE_NEGRITA));

        JPanel captura = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        cmbServicio = new JComboBox<>();
        cmbServicio.setFont(UIStyles.FUENTE_NORMAL);
        cmbServicio.setPreferredSize(new Dimension(260, 38));
        cmbServicio.addActionListener(e -> autocompletarServicio());

        txtConcepto = UIStyles.campoTexto();
        txtConcepto.setColumns(12);
        txtCantidad = UIStyles.campoTexto();
        txtCantidad.setColumns(5);
        txtCantidad.setText("1");
        txtPrecio = UIStyles.campoTexto();
        txtPrecio.setColumns(6);

        JButton btnAgregar = UIStyles.boton("Agregar", UIStyles.AZUL, Color.WHITE);
        btnAgregar.addActionListener(e -> agregarRenglon());

        JButton btnQuitar = UIStyles.boton("Quitar fila", UIStyles.ROJO, Color.WHITE);
        btnQuitar.addActionListener(e -> quitarRenglon());

        captura.add(UIStyles.etiqueta("Catálogo:"));
        captura.add(cmbServicio);
        captura.add(UIStyles.etiqueta("Concepto:"));
        captura.add(txtConcepto);
        captura.add(UIStyles.etiqueta("Cant:"));
        captura.add(txtCantidad);
        captura.add(UIStyles.etiqueta("P.Unit:"));
        captura.add(txtPrecio);
        captura.add(btnAgregar);
        captura.add(btnQuitar);

        modeloDetalle = new DefaultTableModel(new String[]{"Concepto", "Cantidad", "P. Unitario", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaDetalle = new JTable(modeloDetalle);
        tablaDetalle.setFont(UIStyles.FUENTE_NORMAL);
        tablaDetalle.setRowHeight(32);
        tablaDetalle.getTableHeader().setFont(UIStyles.FUENTE_NEGRITA);

        centro.add(captura, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearSeccionTotales() {
        JPanel sur = new JPanel(new BorderLayout(10, 10));
        JPanel totales = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));

        lblTotal = new JLabel("TOTAL: $0");
        lblTotal.setFont(UIStyles.FUENTE_MONTO);

        txtACuenta = UIStyles.campoTexto();
        txtACuenta.setColumns(7);
        txtACuenta.setText("0");
        txtACuenta.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                recalcularTotales();
            }
        });

        lblResta = new JLabel("RESTA: $0");
        lblResta.setFont(UIStyles.FUENTE_MONTO);
        lblResta.setForeground(UIStyles.TEXTO_ALERTA);

        totales.add(lblTotal);
        totales.add(UIStyles.etiqueta("A cuenta: $"));
        totales.add(txtACuenta);
        totales.add(lblResta);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnLimpiar = UIStyles.boton("Limpiar", Color.LIGHT_GRAY, Color.BLACK);
        btnLimpiar.addActionListener(e -> reiniciarFormulario());

        JButton btnGuardar = UIStyles.boton("  GUARDAR NOTA  ", UIStyles.VERDE, Color.WHITE);
        btnGuardar.setPreferredSize(new Dimension(230, 48));
        btnGuardar.addActionListener(e -> guardarNota());

        acciones.add(btnLimpiar);
        acciones.add(btnGuardar);

        sur.add(totales, BorderLayout.WEST);
        sur.add(acciones, BorderLayout.EAST);
        return sur;
    }

    private void cargarServicios() {
        try {
            cmbServicio.removeAllItems();
            for (Servicio s : servicioDAO.listarTodos()) {
                cmbServicio.addItem(s);
            }
            autocompletarServicio();
        } catch (SQLException e) {
            UIStyles.mostrarError(this, "No se pudieron cargar los servicios: " + e.getMessage());
        }
    }

    private void autocompletarServicio() {
        Servicio s = (Servicio) cmbServicio.getSelectedItem();
        if (s != null) {
            txtConcepto.setText(s.getNombre());
            txtPrecio.setText(String.format("%.2f", s.getPrecioDefault()));
        }
    }

    private void agregarRenglon() {
        String concepto = txtConcepto.getText().trim();
        if (concepto.isEmpty()) {
            UIStyles.mostrarError(this, "Escribe un concepto.");
            return;
        }
        double cantidad;
        double precio;
        try {
            cantidad = Double.parseDouble(txtCantidad.getText().trim().replace(",", "."));
            precio = Double.parseDouble(txtPrecio.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            UIStyles.mostrarError(this, "Cantidad y precio deben ser números válidos.");
            return;
        }
        if (cantidad <= 0 || precio < 0) {
            UIStyles.mostrarError(this, "Cantidad debe ser mayor a 0 y precio no puede ser negativo.");
            return;
        }

        DetalleNota d = new DetalleNota(concepto, cantidad, precio);
        d.setSubtotal(NotaService.redondearDosDecimales(cantidad * precio));
        detallesActuales.add(d);

        modeloDetalle.addRow(new Object[]{
                d.getConcepto(),
                String.valueOf(d.getCantidad()),
                String.format("$%.2f", d.getPrecioUnitario()),
                String.format("$%.2f", d.getSubtotal())
        });

        txtCantidad.setText("1");
        recalcularTotales();
    }

    private void quitarRenglon() {
        int fila = tablaDetalle.getSelectedRow();
        if (fila >= 0) {
            detallesActuales.remove(fila);
            modeloDetalle.removeRow(fila);
            recalcularTotales();
        }
    }

    private void recalcularTotales() {
        double total = NotaService.calcularTotal(detallesActuales);
        double aCuenta = 0.0;
        try {
            String txt = txtACuenta.getText().trim().replace(",", ".");
            if (!txt.isEmpty()) {
                aCuenta = Double.parseDouble(txt);
            }
        } catch (NumberFormatException ignored) {
        }
        double resta = NotaService.calcularResta(total, aCuenta);
        lblTotal.setText(String.format("TOTAL: $%.0f", total));
        lblResta.setText(String.format("RESTA: $%.0f", resta));
    }

    private void guardarNota() {
        String folio = txtFolio.getText().trim();
        String nombre = txtNombre.getText().trim();

        if (folio.isEmpty() || nombre.isEmpty()) {
            UIStyles.mostrarError(this, "Folio y Nombre del cliente son obligatorios.");
            return;
        }
        if (detallesActuales.isEmpty()) {
            UIStyles.mostrarError(this, "Agrega al menos un servicio/prenda antes de guardar.");
            return;
        }

        double aCuenta;
        try {
            String txt = txtACuenta.getText().trim().replace(",", ".");
            aCuenta = txt.isEmpty() ? 0.0 : NotaService.redondearAPeso(Double.parseDouble(txt));
        } catch (NumberFormatException ex) {
            UIStyles.mostrarError(this, "El campo 'A cuenta' debe ser un número válido.");
            return;
        }

        double total = NotaService.calcularTotal(detallesActuales);
        double resta = NotaService.calcularResta(total, aCuenta);

        Cliente cliente = new Cliente(nombre, txtTelefono.getText(), null, null);
        Nota nota = new Nota();
        nota.setFolio(folio);
        nota.setFechaRecepcion(NotaService.fechaHoraActualTexto());
        nota.setFechaEntregaPrometida(txtEntregaPrometida.getText().trim());
        nota.setEstado("PENDIENTE");
        nota.setTotal(total);
        nota.setACuenta(aCuenta);
        nota.setResta(resta);
        nota.setAtendio(txtAtendio.getText());
        nota.setObservaciones(txtObservaciones.getText());
        nota.setDetalles(new ArrayList<>(detallesActuales));

        try {
            notaDAO.guardarNotaCompleta(cliente, nota);
            JOptionPane.showMessageDialog(this,
                    "Nota " + folio.toUpperCase() + " guardada correctamente.\nTotal: $" + String.format("%.0f", total),
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            reiniciarFormulario();
        } catch (SQLException e) {
            UIStyles.mostrarError(this, "Error al guardar en SQLite: " + e.getMessage());
        }
    }

    private void reiniciarFormulario() {
        txtFolio.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtAtendio.setText("");
        txtObservaciones.setText("");
        txtACuenta.setText("0");
        txtEntregaPrometida.setText(
                NotaService.calcularFechaEntregaPrometida(LocalDate.now())
                        .format(NotaService.FORMATO_FECHA_HORA)
        );
        detallesActuales.clear();
        modeloDetalle.setRowCount(0);
        recalcularTotales();
        txtFolio.requestFocus();
    }
}