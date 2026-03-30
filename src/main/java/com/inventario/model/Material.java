package com.inventario.model;

/**
 * Modelo de Material del inventario
 */
public class Material {
    private String idMaterial;
    private String nombre;
    private String descripcion;
    private String tipo;          // INTERNET o TV
    private String unidad;
    private int stockActual;
    private int stockMinimo;
    private int stockMaximo;
    private boolean activo;

    public Material() {}

    public Material(String idMaterial, String nombre, String descripcion,
                    String tipo, String unidad, int stockActual,
                    int stockMinimo, int stockMaximo, boolean activo) {
        this.idMaterial = idMaterial;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.unidad = unidad;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.stockMaximo = stockMaximo;
        this.activo = activo;
    }

    public boolean isStockBajo() {
        return stockActual <= stockMinimo;
    }

    // Getters y Setters
    public String getIdMaterial() { return idMaterial; }
    public void setIdMaterial(String idMaterial) { this.idMaterial = idMaterial; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public int getStockMaximo() { return stockMaximo; }
    public void setStockMaximo(int stockMaximo) { this.stockMaximo = stockMaximo; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return idMaterial + " - " + nombre + " [" + tipo + "]";
    }
}
