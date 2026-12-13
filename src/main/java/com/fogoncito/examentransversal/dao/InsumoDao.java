package com.fogoncito.examentransversal.dao;

import com.fogoncito.examentransversal.model.Insumo;

import java.util.List;

public interface InsumoDao {

    //metodo para obtener todos los insumpos de la base de datos, que sera implementado por InsumoImpl
    List<Insumo> obtenerTodos() throws PersistenciaException;

    //metodo para insertar un insumo en la base de datos
    void insertar(Insumo insumo) throws PersistenciaException;

    //metodo para actualizar.
    void actualizar(Insumo insumo) throws PersistenciaException;

    //metodo para eliminar
    void eliminar(String codigoSKU) throws PersistenciaException;

    void actualizarStock(Insumo insumo,int nuevo_stock) throws PersistenciaException;

    void cambiarEstado(String sku, String estado) throws PersistenciaException;

    List<Insumo> obtenerVigentes()   throws PersistenciaException;

    List<Insumo> obtenerNoVigentes() throws PersistenciaException;




    //metodo para buscar por codigo ?? o por nombre?
}
