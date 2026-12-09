package com.fogoncito.examentransversal.model;

/**
 * Clase hija NoPerecible que extiende de Insumo
 * e Implementa EsMarca
 * PrecioVenta Aumenta un 10% Si es PrimeraMarca
 */

public class NoPerecible extends Insumo implements EsMarca {
    public static String TIPO = "NoPerecible";
    private static final double PRECIOBASE = 5000.0;
    private static final double PORCENTAJE = 1.10;

    private boolean primeraMarca;
    private static String unidadMedida;
    private int pesoNetoGramos;

    public NoPerecible(String codigoSKU,String nombre, double costo, int stock,String zonaAlmacenamiento,double pesoKg,boolean primeraMarca, String unidadMedida, int pesoNetoGramos) {
        super(codigoSKU,nombre,costo,stock,zonaAlmacenamiento,pesoKg);
        this.primeraMarca = primeraMarca;
        setUnidadMedida(unidadMedida);
        this.pesoNetoGramos = pesoNetoGramos;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        if (unidadMedida == null || unidadMedida.isBlank()){
            throw new IllegalArgumentException("ERROR: la unidad de medida no debe estar vacia");
        }else {
            NoPerecible.unidadMedida = unidadMedida.trim();
        }
    }

    public int getPesoNetoGramos() {
        return pesoNetoGramos;
    }

    public void setPesoNetoGramos(int pesoNetoGramos) {
        if (pesoNetoGramos > 0 && pesoNetoGramos <= 75000){
            this.pesoNetoGramos = pesoNetoGramos;
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    public boolean esPrimeraMarca() {
        return primeraMarca;
    }
    @Override
    public void setPrimeraMarca(boolean primeraMarca) {
        this.primeraMarca = primeraMarca;
    }
    @Override
    public double calcularPrecioVenta(){
        double precioVenta = PRECIOBASE;
        if (esPrimeraMarca()){
            return precioVenta * PORCENTAJE;
        }
        return precioVenta;
    }



}
