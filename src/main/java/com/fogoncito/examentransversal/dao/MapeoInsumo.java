package com.fogoncito.examentransversal.dao;

import com.fogoncito.examentransversal.model.Bebestible;
import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.model.NoPerecible;
import com.fogoncito.examentransversal.model.Perecible;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MapeoInsumo {
    private MapeoInsumo(){
    }

    static Insumo mapearInsumo(ResultSet rs)throws SQLException {
        String codigoSKU = rs.getString("codigo_sku");
        int id_tipo = rs.getInt("id_tipo");
        int id_distribuidor = rs.getInt("id_distribuidor"); //considerar si mantenerlo
        String nombre = rs.getString("nombre");
        double costo = rs.getDouble("costo");
        double precio_venta = rs.getDouble("precio_venta"); //considerar si mantenerlo
        int stock = rs.getInt("stock");
        String estado = rs.getString("estado");
        String zona_almacenamiento = rs.getString("zona_almacenamiento");
        double peso_kg = rs.getDouble("peso_kg");
        String marca = rs.getString("marca");
        String fecha_elaboracion = rs.getString("fecha_elaboracion");
        String fecha_caducidad = rs.getString("fecha_caducidad");
        boolean es_primera_marca = rs.getBoolean("es_primera_marca");
        String unidad_medida = rs.getString("unidad_medida");
        int peso_neto_g = rs.getInt("peso_neto_g");
        boolean gasificado = rs.getBoolean("gasificado");
        String formato_envase = rs.getString("formato_envase");
        Insumo insumo;
        if(id_tipo == 1){ //tipo Perecible
            insumo = new Perecible(codigoSKU,nombre,costo,stock,zona_almacenamiento,peso_kg,marca,fecha_elaboracion,fecha_caducidad);
            insumo.setEstado(estado);
        }else if (id_tipo == 2){ // tipo NoPerecible
            insumo = new NoPerecible(codigoSKU,nombre,costo,stock,zona_almacenamiento,peso_kg,es_primera_marca,unidad_medida,peso_neto_g);
            insumo.setEstado(estado);
        }else if (id_tipo == 3){// tipo Bebestible
            insumo = new Bebestible(codigoSKU,nombre,costo,stock,zona_almacenamiento,peso_kg,es_primera_marca,gasificado,formato_envase);
            insumo.setEstado(estado);
        }else {
            throw new SQLException();
        }
        return insumo;
    }
}
