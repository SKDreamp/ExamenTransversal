package com.fogoncito.examentransversal.model;

public abstract class Insumo {

    private String codigoSKU;
    private String nombre;
    private double costo;
    private int stock;
    private String estado;
    private String zonaAlmacenamiento;
    private double pesoKg;

    public static final String NO_VIGENTE = "No Vigente";


    protected Insumo (String codigoSKU,String nombre, double costo, int stock,String zonaAlmacenamiento,double pesoKg){
        setCodigoSKU(codigoSKU); setNombre(nombre); setCosto(costo);
        setStock(stock); setZonaAlmacenamiento(zonaAlmacenamiento); setPesoKg(pesoKg);
        inicializarEstado();
    }


    //getters y setters
    public boolean isVigente() { return !NO_VIGENTE.equals(estado); }

    public void darDeBaja()    { this.estado = NO_VIGENTE; }

    public void reactivar()    { this.estado = "Disponible"; calcularEstado(); } // vuelve según su stock
    public String getCodigoSKU() {return codigoSKU;}

    public void setCodigoSKU(String codigoSKU) {

        if (codigoSKU == null || codigoSKU.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigoSKU = codigoSKU;
    }
    public String getNombre() {return nombre;}

    public void setNombre(String nombre) {

        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre;
    }
    public double getCosto() {return costo;}

    public void setCosto(double costo) {

        if (costo <= 0){
            throw new IllegalArgumentException("El costo no puede ser menor o igual a cero.");
        }
        this.costo = costo;
    }

    public int getStock() {return stock;}

    public void setStock(int stock) {
        if(stock < 0){
            throw new IllegalArgumentException("El stock no puede ser menor que cero.");
        }
        this.stock = stock;
    }

    public String getEstado() {return estado;}

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getZonaAlmacenamiento() {return zonaAlmacenamiento;}

    public void setZonaAlmacenamiento(String zonaAlmacenamiento) {
        this.zonaAlmacenamiento = zonaAlmacenamiento;
    }

    public double getPesoKg() {return pesoKg;}

    public void setPesoKg(double pesoKg) {
        if (pesoKg <= 0){
            throw new IllegalArgumentException("El peso debe ser mayor que cero.");
        }
        this.pesoKg = pesoKg;
    }


    //metodo para que el estado sea siempre disponible al crear un insumo
    public void inicializarEstado(){
        this.estado = "Disponible";
    }

    public String calcularEstado() {
        if (NO_VIGENTE.equals(estado)){
            return estado;
        }
        if (stock == 0){
            return estado = "Agotado";
        }
        if (stock <= 10){
            return estado = "Stock Bajo";
        }

        return estado = "Disponible";
    }
    public abstract double calcularPrecioVenta();
    public abstract String getTipo();
}
