package com.inventario.model;

import java.util.Date;

/**
 * Modelo de Cierre de Mes
 */
public class CierreMes {
    private String idCierre;
    private String periodo;       // YYYY-MM
    private Date fechaCierre;
    private String idMaterial;
    private String nombreMaterial;
    private String tipo;
    private int stockInicio;
    private int entradas;
    private int salidas;
    private int stockFinal;
    private double valorUnitario;
    private double valorTotal;
    private String estado;        // ABIERTO, CERRADO
    private String usuarioCierre;

    public CierreMes() {}

    public double calcularValorTotal() {
        return stockFinal * valorUnitario;
    }

    // Getters y Setters
    public String getIdCierre() { return idCierre; }
    public void setIdCierre(String idCierre) { this.idCierre = idCierre; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public Date getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(Date fechaCierre) { this.fechaCierre = fechaCierre; }

    public String getIdMaterial() { return idMaterial; }
    public void setIdMaterial(String idMaterial) { this.idMaterial = idMaterial; }

    public String getNombreMaterial() { return nombreMaterial; }
    public void setNombreMaterial(String nombreMaterial) { this.nombreMaterial = nombreMaterial; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getStockInicio() { return stockInicio; }
    public void setStockInicio(int stockInicio) { this.stockInicio = stockInicio; }

    public int getEntradas() { return entradas; }
    public void setEntradas(int entradas) { this.entradas = entradas; }

    public int getSalidas() { return salidas; }
    public void setSalidas(int salidas) { this.salidas = salidas; }

    public int getStockFinal() { return stockFinal; }
    public void setStockFinal(int stockFinal) { this.stockFinal = stockFinal; }

    public double getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(double valorUnitario) { this.valorUnitario = valorUnitario; }

    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getUsuarioCierre() { return usuarioCierre; }
    public void setUsuarioCierre(String usuarioCierre) { this.usuarioCierre = usuarioCierre; }
}
