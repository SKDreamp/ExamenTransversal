package com.fogoncito.examentransversal.repository;

import com.fogoncito.examentransversal.dao.InsumoDao;
import com.fogoncito.examentransversal.dao.InsumoImpl;
import com.fogoncito.examentransversal.dao.PersistenciaException;
import com.fogoncito.examentransversal.model.Distribuidor;
import com.fogoncito.examentransversal.model.Insumo;

import java.util.ArrayList;
import java.util.List;

public class InsumoRepository {
    private final InsumoDao insumoDao;
    private final List<Insumo> listado;

    public InsumoRepository() throws PersistenciaException {
        this.insumoDao = new InsumoImpl();
        this.listado = insumoDao.obtenerTodos();
    }

    public List<Insumo>obtenerTodos(){
        if (!listado.isEmpty()){
            return listado;
        }
        return new ArrayList<>();
    }
    public void guardar(Insumo insumo) throws PersistenciaException {
        listado.add(insumo);
        insumoDao.insertar(insumo);
    }



}