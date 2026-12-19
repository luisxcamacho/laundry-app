package com.laundry.model;

public class DetalleNota {
    private int id;
    private int notaId;
    private String concepto;
    private double cantidad;
    private double precioUnitario;
    private double subtotal;

    public DetalleNota() {}

    public DetalleNota(String concepto, double cantidad, double precioUnitario) {
        this.concepto = concepto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = cantidad * precioUnitario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNotaId() { return notaId; }
    public void setNotaId(int notaId) { this.notaId = notaId; }

    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }

    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}