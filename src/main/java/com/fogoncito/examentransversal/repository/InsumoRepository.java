package com.fogoncito.examentransversal.repository;

import com.fogoncito.examentransversal.dao.InsumoDao;
import com.fogoncito.examentransversal.dao.InsumoImpl;
import com.fogoncito.examentransversal.dao.PersistenciaException;
import com.fogoncito.examentransversal.model.Insumo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InsumoRepository {
    private final InsumoDao insumoDao;
    private final List<Insumo> listado;

    public InsumoRepository() throws PersistenciaException {
        this.insumoDao = new InsumoImpl();
        this.listado = insumoDao.obtenerTodos();
    }

    public List<Insumo>obtenerTodos(){
        //Consultamos si la lista no esta vacia
        if (!listado.isEmpty()){
            return listado;
        }
        return new ArrayList<>();
    }
    public void guardar(Insumo insumo) throws PersistenciaException {
        listado.add(insumo);
        insumoDao.insertar(insumo);
    }

    public void eliminar(String codigoSku)throws PersistenciaException{
        listado.removeIf(insumo -> Objects.equals(codigoSku, insumo.getCodigoSKU()));
        insumoDao.eliminar(codigoSku);
    }

    public void actualizar(Insumo insumo)throws PersistenciaException{
        insumoDao.actualizar(insumo);
    }

    public void actualizar_stock(Insumo insumo, List<Insumo> lista_stock ) throws PersistenciaException {
        for (int i = 0; i < lista_stock.size(); i++){ // recorre cada elemento en la lista
            if (lista_stock.get(i).getCodigoSKU().equals(insumo.getCodigoSKU())){ //compara el codigo del objeto de la lista con el objeto que es entregado como parametro
                int nuevo_stock = lista_stock.get(i).getStock();
                insumoDao.actualizarStock(insumo, nuevo_stock);
            }
        }
    }

    public Insumo buscarPorSKU(String codigoSKU)throws PersistenciaException{
        for (Insumo insumo : listado) {
            if (codigoSKU.equalsIgnoreCase(insumo.getCodigoSKU())) {
                return insumo;
            } else {
                throw new PersistenciaException("ERROR Ocurrio un error al buscar el insumo");
            }
        }
        return null;
    }

    public List<Insumo> obtenerVigentes(){
        return listado
                //Toma la colección original llamada listado y la convierte en un flujo de datos (Stream) para poder procesarla de forma secuencial y funcional.
                .stream()
                //Filtra los elementos del flujo Por cada elemento evalúa su metodo isVigente()
                .filter(Insumo::isVigente)
                //Recopila todos los elementos que pasaron el filtro y los agrupa en una nueva lista inmutable para retornarla.
                .toList();
    }
    public List<Insumo> obtenerNoVigentes(){
        return listado
                //Toma la colección original llamada listado y la convierte en un flujo de datos (Stream) para poder procesarla de forma secuencial y funcional.
                .stream()
                //Filtra los elementos del flujo Por cada elemento evalúa su metodo, IsVigente() pero con un signo NOT entonces evalua si es no vigente
                .filter(i -> !i.isVigente())
                //Recopila todos los elementos que pasaron el filtro y los agrupa en una nueva lista inmutable para retornarla.
                .toList();
    }

    public void darDeBaja(String sku) throws PersistenciaException {
        Insumo insumo = buscarPorSKU(sku);
        insumo.darDeBaja();
        insumoDao.cambiarEstado(sku, insumo.getEstado());
    }
    public void reactivar(String sku) throws PersistenciaException {
        Insumo insumo = buscarPorSKU(sku);
        insumo.reactivar();
        insumoDao.cambiarEstado(sku, insumo.getEstado());
    }






}