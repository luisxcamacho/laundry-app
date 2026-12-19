package com.laundry.model;

public class Cliente {
    private int id;
    private String nombre;
    private String telefono;
    private String direccion;
    private String colonia;

    public Cliente() {}

    public Cliente(String nombre, String telefono, String direccion, String colonia) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.direccion = direccion;
        this.colonia = colonia;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getColonia() { return colonia; }
    public void setColonia(String colonia) { this.colonia = colonia; }
}