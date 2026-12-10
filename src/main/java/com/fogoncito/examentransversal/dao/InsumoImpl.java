package com.fogoncito.examentransversal.dao;

import com.fogoncito.examentransversal.conexion.ConexionBD;
import com.fogoncito.examentransversal.model.Bebestible;
import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.model.NoPerecible;
import com.fogoncito.examentransversal.model.Perecible;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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
        String consulta = "SELECT * FROM insumo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(consulta);
             ResultSet rs = ps.executeQuery()){

            List<Insumo> listado = new ArrayList<>();
            while (rs.next()){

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
                String fecha_elaboracion = rs.getString("estado");
                String fecha_caducidad = rs.getString("estado");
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
                }else{// tipo Bebestible
                    insumo = new Bebestible(codigoSKU,nombre,costo,stock,zona_almacenamiento,peso_kg,es_primera_marca,gasificado,formato_envase);
                    insumo.setEstado(estado);
                }
                listado.add(insumo);



            }return listado;

        }catch (SQLException e){
            throw new PersistenciaException("error al leer de la base de datos");
        }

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
