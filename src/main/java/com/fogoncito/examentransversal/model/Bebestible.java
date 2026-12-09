package com.fogoncito.examentransversal.model;

public class Bebestible extends Insumo implements EsMarca {

    public static final String TIPO = "Bebestible";
    public static final double PRECIO_BASE = 1800;
    public static final double PORCENTAJE = 1.12;

    private boolean primeraMarca;
    private boolean gasificado;
    private static String formatoEnvase;


    public Bebestible(String codigoSKU, String nombre, double costo, int stock, String zonaAlmacenamiento, double pesoKg,boolean primeraMarca,boolean gasificado, String formatoEnvase) {
        super(codigoSKU, nombre, costo, stock, zonaAlmacenamiento, pesoKg);
        this.primeraMarca = primeraMarca;
        this.gasificado = gasificado;
        setFormatoEnvase(formatoEnvase);

    }



    public boolean isGasificado() {
        return gasificado;
    }

    public void setGasificado(boolean gasificado) {
        this.gasificado = gasificado;
    }

    public String getFormatoEnvase() {
        return formatoEnvase;
    }

    public void setFormatoEnvase(String formatoEnvase) {

        if (formatoEnvase == null || formatoEnvase.isBlank()){
            throw new IllegalArgumentException("El formato del envase no puede estar vacio");
        }
        Bebestible.formatoEnvase = formatoEnvase;
    }

    @Override
    public double calcularPrecioVenta() {
        double precioVenta = PRECIO_BASE;
        if (esPrimeraMarca()){
            return precioVenta * PORCENTAJE;
        }
        return precioVenta;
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



}
