package com.laundry.model;

import java.util.ArrayList;
import java.util.List;

public class Nota {
    private int id;
    private String folio;
    private int clienteId;
    private String nombreCliente; // auxiliar para mostrar en tablas sin hacer consultas extra
    private String fechaRecepcion;
    private String fechaEntregaPrometida;
    private String fechaEntregaReal;
    private String estado; // "PENDIENTE" o "ENTREGADA"
    private double total;
    private double aCuenta;
    private double resta;
    private String atendio;
    private String observaciones;
    private List<DetalleNota> detalles = new ArrayList<>();

    public Nota() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }

    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public String getFechaRecepcion() { return fechaRecepcion; }
    public void setFechaRecepcion(String fechaRecepcion) { this.fechaRecepcion = fechaRecepcion; }

    public String getFechaEntregaPrometida() { return fechaEntregaPrometida; }
    public void setFechaEntregaPrometida(String fechaEntregaPrometida) { this.fechaEntregaPrometida = fechaEntregaPrometida; }

    public String getFechaEntregaReal() { return fechaEntregaReal; }
    public void setFechaEntregaReal(String fechaEntregaReal) { this.fechaEntregaReal = fechaEntregaReal; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getACuenta() { return aCuenta; }
    public void setACuenta(double aCuenta) { this.aCuenta = aCuenta; }

    public double getResta() { return resta; }
    public void setResta(double resta) { this.resta = resta; }

    public String getAtendio() { return atendio; }
    public void setAtendio(String atendio) { this.atendio = atendio; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public List<DetalleNota> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleNota> detalles) { this.detalles = detalles; }
}