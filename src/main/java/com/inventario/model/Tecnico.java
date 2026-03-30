package com.inventario.model;

/**
 * Modelo de Técnico
 */
public class Tecnico {
    private String idTecnico;
    private String nombre;
    private String apellido;
    private String cedula;
    private String telefono;
    private String zona;
    private String especialidad;
    private boolean activo;

    public Tecnico() {}

    public Tecnico(String idTecnico, String nombre, String apellido,
                   String cedula, String telefono, String zona,
                   String especialidad, boolean activo) {
        this.idTecnico = idTecnico;
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedula = cedula;
        this.telefono = telefono;
        this.zona = zona;
        this.especialidad = especialidad;
        this.activo = activo;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    // Getters y Setters
    public String getIdTecnico() { return idTecnico; }
    public void setIdTecnico(String idTecnico) { this.idTecnico = idTecnico; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return idTecnico + " - " + getNombreCompleto() + " (" + zona + ")";
    }
}
