package com.laundry.model;

public class Servicio {
    private int id;
    private String nombre;
    private String unidad;
    private double precioDefault;

    public Servicio() {}

    public Servicio(int id, String nombre, String unidad, double precioDefault) {
        this.id = id;
        this.nombre = nombre;
        this.unidad = unidad;
        this.precioDefault = precioDefault;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public double getPrecioDefault() { return precioDefault; }
    public void setPrecioDefault(double precioDefault) { this.precioDefault = precioDefault; }

    // Para que se vea bien en un JComboBox de Swing
    @Override
    public String toString() {
        return nombre + " ($" + String.format("%.2f", precioDefault) + " / " + unidad + ")";
    }
}