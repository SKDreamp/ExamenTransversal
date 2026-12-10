package com.fogoncito.examentransversal.model;

/*
 * Clase relacionada con Insumo
 * Distribuidor lleva una lista de insumos a reponer su stock
 * y calcula el pesototal en kg
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Distribuidor {
    public static final String TIPO = "Distribuidor";

    private int idDistribuidor;
    private String rut;
    private String nombre;
    private int stockPedido;
    private List<Insumo> insumos;

    public Distribuidor(String rut, String nombre) {
        this.insumos = new ArrayList<>();
        this.rut = rut;
        this.nombre = nombre;
    }
    // Getter y Setters
    public int getIdDistribuidor() {
        return idDistribuidor;
    }

    public void setIdDistribuidor(int idDistribuidor) {
        this.idDistribuidor = idDistribuidor;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getStockPedido() {
        return stockPedido;
    }

    public void setStockPedido(int stockPedido) {
        this.stockPedido = stockPedido;
    }

    public List<Insumo> getInsumos() {
        return Collections.unmodifiableList(insumos);
    }

    //Metodos propios del distribuidor
    public void agregarInsumo(Insumo insumo) {
        if (insumo != null && !insumos.contains(insumo)) {
            insumos.add(insumo);
        }
    }
    // Busca por el codigo Sku de cada insumo
    public Insumo buscarPorSku(String codigoSku) {
        if (codigoSku == null) {
            return null;
        }
        for (Insumo item : insumos) {
            if (codigoSku.equalsIgnoreCase(item.getCodigoSKU())) {
                return item;
            }
        }
        return null;
    }
    //Calcula el peso total de la lista de insumos ya que tiene como limite 75kg de peso para distribuir
    public double calcularPesoTotalKg() {
        double total = 0.0;
        for (Insumo item : insumos) {
            total += item.getPesoKg();
            if (total > 75){
                throw new IllegalArgumentException("ERROR el limite del Peso total de Los insumos es de 75Kg ");
            }
        }
        return total;
    }
    //Metodo usado para reponer el stock de cada insumo dado.
    public boolean reponerStock(String codigoSku, int cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        Insumo objetivo = buscarPorSku(codigoSku);
        if (objetivo == null) {
            return false;
        }
        this.stockPedido = cantidad;
        objetivo.setStock(objetivo.getStock() + cantidad);
        return true;
    }
}