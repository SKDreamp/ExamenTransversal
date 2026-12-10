package com.fogoncito.examentransversal.dao;

import com.fogoncito.examentransversal.model.Insumo;

import java.util.List;

public class InsumoImpl implements InsumoDao{

    /** ESTRUCTURA DE INSERT PARA INSUMO
     * INSERT INTO insumo (codigo_sku, id_tipo, id_distribuidor,nombre,costo,
     * precio_venta, stock, estado, zona_almacenamiento, peso_kg,marca,
     *fecha_elaboracion,fecha_caducidad,es_primera_marca,unidad_medida,
     *peso_neto_g,gasificado,formato_envase)
     *VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?);
     *
     */

    //Atributos estaticos para que cada clase tenga un propio insert y  no tener que setear null los demas campos
    public static String INSERT_PERECIBLE = "INSERT INTO insumo (codigo_sku, id_tipo, id_distribuidor,nombre,costo,precio_venta,stock, estado, zona_almacenamiento,peso_kg,marca,fecha_elaboracion,fecha_caducidad) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
    public static String INSERT_NO_PERECIBLE = "INSERT INTO insumo (codigo_sku, id_tipo, id_distribuidor,nombre,costo,precio_venta,stock, estado, zona_almacenamiento,peso_kg,es_primera_marca,unidad_medida,peso_neto_g) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
    public static String INSERT_BEBESTIBLE = "INSERT INTO insumo (codigo_sku, id_tipo, id_distribuidor,nombre,costo,precio_venta,stock, estado, zona_almacenamiento,peso_kg,es_primera_marca,gasificado,formato_envase) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";

    @Override
    public List<Insumo> obtenerTodos() throws PersistenciaException {
        return List.of();
    }

    @Override
    public void insertar(Insumo insumo) throws PersistenciaException {

    }

    @Override
    public void actualizar(Insumo insumo) throws PersistenciaException {

    }

    @Override
    public void eliminar(String codigoSKU) throws PersistenciaException {

    }
}
