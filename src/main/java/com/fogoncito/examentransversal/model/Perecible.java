package com.fogoncito.examentransversal.model;
/**
 * Clase hija NoPerecible que extiende de Insumo
 * esta no Implementa EsMarca
 * PrecioVenta Aumenta 2000 si esta en congelador,
 * 1500 si esta en refrigerador
 * y no hay recargo si esta en bodega
 */
public class Perecible extends Insumo {
    //ATRIBUTOS ESTATICOS QUE NO CAMBIAN
    public static String TIPO = "Perecible";
    public static double PRECIO_BASE = 6000.0;

    private String marca;
    private String fechaElaboracion;
    private String fechaCaducidad;

    public Perecible(String codigoSKU,String nombre, double costo, int stock,String zonaAlmacenamiento,double pesoKg,String marca,String fechaElaboracion,String fechaCaducidad){
        super(codigoSKU,nombre,costo,stock,zonaAlmacenamiento,pesoKg);
        this.marca = marca;
        this.fechaElaboracion = fechaElaboracion;
        this.fechaCaducidad = fechaCaducidad;
    }
    //GETTERS y SETTERS
    public String getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(String fechaCaducidad) {
        if (fechaElaboracion == null || fechaElaboracion.isBlank()){
            throw new IllegalArgumentException("ERROR La Fecha no puede estar en Blanco");
        }
        this.fechaCaducidad = fechaCaducidad;
    }

    public String getFechaElaboracion() {
        return fechaElaboracion;
    }

    public void setFechaElaboracion(String fechaElaboracion) {
        if (fechaElaboracion == null || fechaElaboracion.isBlank()){
         throw new IllegalArgumentException("ERROR La Fecha no puede estar en Blanco");
        }
        this.fechaElaboracion = fechaElaboracion;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isEmpty()){
            throw new IllegalArgumentException("ERROR La marca no puede estar en blanco");
        }
        this.marca = marca;
    }

    public static double getPrecioBase() {
        return PRECIO_BASE;
    }

    //METODOS SOBREESCRITOS DE LA CLASE PADRE
    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularPrecioVenta(){
        double precioVenta = PRECIO_BASE;
        // aca usamos los valores que estan dentro del caso que son 2000 y 1500
        if (getZonaAlmacenamiento().equalsIgnoreCase("Congelador")){
            return precioVenta  + 2000;
        } else if (getZonaAlmacenamiento().equalsIgnoreCase("Refrigerador")) {
            return precioVenta + 1500;
        }
        else{
            return precioVenta;
        }
    }
}