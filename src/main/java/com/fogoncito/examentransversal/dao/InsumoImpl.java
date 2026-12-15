package com.fogoncito.examentransversal.dao;

import com.fogoncito.examentransversal.conexion.ConexionBD;
import com.fogoncito.examentransversal.model.Bebestible;
import com.fogoncito.examentransversal.model.Insumo;
import com.fogoncito.examentransversal.model.NoPerecible;
import com.fogoncito.examentransversal.model.Perecible;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InsumoImpl implements InsumoDao {
    private final static int TIPO_PERECIBLE = 1;
    private final static int TIPO_NO_PERECIBLE = 2;
    private final static int TIPO_BEBESTIBLE = 3;

    /** ESTRUCTURA DE INSERT PARA INSUMO
     * INSERT INTO insumo (codigo_sku, id_tipo, id_distribuidor,nombre,costo,
     * precio_venta, stock, estado, zona_almacenamiento, peso_kg,marca,
     *fecha_elaboracion,fecha_caducidad,es_primera_marca,unidad_medida,
     *peso_neto_g,gasificado,formato_envase)
     *VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?);
     *
     */
    //Sentencias parametrizadas para la Regla de negocio adicional de NoVigencia
    private static final String SELECT_VIGENTES    = "SELECT * FROM insumo WHERE estado <> ?";
    private static final String SELECT_NO_VIGENTES = "SELECT * FROM insumo WHERE estado = ?";
    private static final String UPDATE_ESTADO      = "UPDATE insumo SET estado = ? WHERE codigo_sku = ?";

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
                listado.add(MapeoInsumo.mapearInsumo(rs));
            }
            return listado;

        }catch (SQLException e){
            throw new PersistenciaException("error al leer de la base de datos");
        }

    }

    @Override
    public void insertar(Insumo insumo) throws PersistenciaException {
        int filasAfectadas;
        try (Connection con = ConexionBD.getConnection()){ // try with resources para la conexion

            if (insumo instanceof Perecible perecible){
                try(PreparedStatement ps = con.prepareStatement(INSERT_PERECIBLE)) { // uso de los insert estaticos creados
                    ps.setString(1,perecible.getCodigoSKU());
                    ps.setInt(2,TIPO_PERECIBLE); // tipo Perecible = 1
                    ps.setInt(3,TIPO_PERECIBLE);
                    ps.setString(4,perecible.getNombre());
                    ps.setDouble(5,perecible.getCosto());
                    ps.setDouble(6,perecible.calcularPrecioVenta());
                    ps.setInt(7,perecible.getStock());
                    ps.setString(8,perecible.getEstado());
                    ps.setString(9,perecible.getZonaAlmacenamiento());
                    ps.setDouble(10,perecible.getPesoKg());
                    ps.setString(11,perecible.getMarca());
                    ps.setDate(12,Date.valueOf(perecible.getFechaElaboracion()));
                    ps.setDate(13,Date.valueOf(perecible.getFechaCaducidad()));
                    filasAfectadas = ps.executeUpdate();
                }
            }else if (insumo instanceof NoPerecible noPerecible){
                try (PreparedStatement ps = con.prepareStatement(INSERT_NO_PERECIBLE)){
                    ps.setString(1,noPerecible.getCodigoSKU());
                    ps.setInt(2, TIPO_NO_PERECIBLE); // tipo NO Perecible = 2
                    ps.setInt(3, TIPO_NO_PERECIBLE); // //considerar si mantenerlo
                    ps.setString(4,noPerecible.getNombre());
                    ps.setDouble(5,noPerecible.getCosto());
                    ps.setDouble(6,noPerecible.calcularPrecioVenta());
                    ps.setInt(7,noPerecible.getStock());
                    ps.setString(8,noPerecible.getEstado());
                    ps.setString(9,noPerecible.getZonaAlmacenamiento());
                    ps.setDouble(10,noPerecible.getPesoKg());
                    ps.setBoolean(11,noPerecible.esPrimeraMarca());
                    ps.setString(12,noPerecible.getUnidadMedida());
                    ps.setInt(13,noPerecible.getPesoNetoGramos());
                    filasAfectadas =  ps.executeUpdate();
                }

            }else if (insumo instanceof Bebestible bebestible){
                try(PreparedStatement ps = con.prepareStatement(INSERT_BEBESTIBLE)){
                    ps.setString(1,bebestible.getCodigoSKU());
                    ps.setInt(2, TIPO_BEBESTIBLE); // tipo Bebestible = 3
                    ps.setInt(3, TIPO_BEBESTIBLE); // //considerar si mantenerlo
                    ps.setString(4,bebestible.getNombre());
                    ps.setDouble(5,bebestible.getCosto());
                    ps.setDouble(6,bebestible.calcularPrecioVenta());
                    ps.setInt(7,bebestible.getStock());
                    ps.setString(8,bebestible.getEstado());
                    ps.setString(9,bebestible.getZonaAlmacenamiento());
                    ps.setDouble(10,bebestible.getPesoKg());
                    ps.setBoolean(11,bebestible.esPrimeraMarca());
                    ps.setBoolean(12,bebestible.isGasificado());
                    ps.setString(13,bebestible.getFormatoEnvase());
                    filasAfectadas = ps.executeUpdate();
                }
            }else{
                throw new PersistenciaException("ERROR: No se pudo identificar el tipo de insumo");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("ERROR: error al conectar a la base de datos");
        }
    }

    @Override
    public void actualizar(Insumo insumo) throws PersistenciaException {
        String consulta = "UPDATE insumo " +
                "SET id_tipo = ?, id_distribuidor = ?, nombre = ?, costo = ?, precio_venta= ?, stock = ?, estado = ?," +
                "zona_almacenamiento = ?, peso_kg = ?, marca = ?, fecha_elaboracion = ?, fecha_caducidad = ?, es_primera_marca = ?," +
                "unidad_medida = ?, peso_neto_g = ?, gasificado = ?, formato_envase = ? " +
                "WHERE codigo_sku = ?";
        try(Connection con = ConexionBD.getConnection();
            PreparedStatement ps = con.prepareStatement(consulta)){
            //damos los atributos comunes primero
            ps.setString(3,insumo.getNombre());
            ps.setDouble(4,insumo.getCosto());
            ps.setDouble(5,insumo.calcularPrecioVenta());
            ps.setInt(6,insumo.getStock());
            ps.setString(7,insumo.calcularEstado());
            ps.setString(8,insumo.getZonaAlmacenamiento());
            ps.setDouble(9,insumo.getPesoKg());
            if (insumo instanceof Perecible perecible){
                //seteamos los primeros parametros ya que son distintos por cada tipo
                ps.setInt(1,TIPO_PERECIBLE);
                ps.setInt(2,TIPO_PERECIBLE);// usamos el mismo atributo ya que cada distribuidor viene conectado por el tipo de insumo
                ps.setString(10,perecible.getMarca());
                ps.setDate(11,Date.valueOf(perecible.getFechaElaboracion()));
                ps.setDate(12,Date.valueOf(perecible.getFechaCaducidad()));
                ps.setNull(13,Types.BOOLEAN);
                ps.setNull(14,Types.VARCHAR);
                ps.setNull(15,Types.INTEGER);
                ps.setNull(16,Types.BOOLEAN);
                ps.setNull(17,Types.VARCHAR);
            } else if (insumo instanceof NoPerecible noPerecible) {
                ps.setInt(1,TIPO_NO_PERECIBLE);
                ps.setInt(2,TIPO_NO_PERECIBLE);// usamos el mismo atributo ya que cada distribuidor viene conectado por el tipo de insumo
                ps.setBoolean(13, noPerecible.esPrimeraMarca());
                ps.setString(14,noPerecible.getUnidadMedida());
                ps.setInt(15,noPerecible.getPesoNetoGramos());

                ps.setNull(10,Types.VARCHAR);
                ps.setNull(11,Types.DATE);
                ps.setNull(12,Types.DATE);
                ps.setNull(16,Types.BOOLEAN);
                ps.setNull(17,Types.VARCHAR);
            } else if (insumo instanceof Bebestible bebestible) {
                ps.setInt(1,TIPO_BEBESTIBLE);
                ps.setInt(2,TIPO_BEBESTIBLE);// usamos el mismo atributo ya que cada distribuidor viene conectado por el tipo de insumo
                ps.setBoolean(13, bebestible.esPrimeraMarca());
                ps.setBoolean(16, bebestible.isGasificado());
                ps.setString(17, bebestible.getFormatoEnvase());
                ps.setNull(10,Types.VARCHAR);
                ps.setNull(11,Types.DATE);
                ps.setNull(12,Types.DATE);
                ps.setNull(14,Types.VARCHAR);
                ps.setNull(15,Types.INTEGER);
            }else {
                throw new PersistenciaException("ERROR hubo un error al actualizar la base de datos");
            }
            ps.setString(18, insumo.getCodigoSKU());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("ERROR hubo un error al conectar a la base de datos");
        }
    }

    @Override
    public void eliminar(String codigoSKU) throws PersistenciaException {
        // La eliminación se realiza utilizando la clave primaria del Insumo.
        String consulta = "DELETE FROM insumo WHERE codigo_sku = ?";
        try (Connection connection = ConexionBD.getConnection();
             PreparedStatement sentencia = connection.prepareStatement(consulta)) {
            sentencia.setString(1,codigoSKU);
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas == 0){ // Si no se modifica ninguna fila, el Codigo solicitado no existe.
                throw new PersistenciaException("Ocurrio un error el CodigoSKU de este material no existe!");
            }

        }catch (SQLException e){
            throw new PersistenciaException("Ocurrio un error al conectar a la base de datos");
        }
    }

    @Override
    public void actualizarStock(Insumo insumo,int nuevo_stock) throws PersistenciaException {
        String consulta = "UPDATE insumo SET stock = ?, estado = ? WHERE codigo_sku = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(consulta)){
                ps.setInt(1,nuevo_stock);
                ps.setString(2,insumo.calcularEstado());
                ps.setString(3,insumo.getCodigoSKU());
                int filas = ps.executeUpdate(); //variable para conocer el numero de filas afectadas en caso de ser necesario

        }catch (SQLException e) {
            throw new PersistenciaException("Ocurrio un error al actualizar el stock");
        }
    }

    // nuevo metodo listar por estado para la nueva tabla de NoVigentes privado para usarse solo con los obtenervigente y Obtener noVigente
    private List<Insumo> listarPorEstado(String sql) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Insumo.NO_VIGENTE);// mismo parámetro, distinto operador
            try (ResultSet rs = ps.executeQuery()){
                List<Insumo> lista = new ArrayList<>();
                while (rs.next()){
                    lista.add(MapeoInsumo.mapearInsumo(rs));
                }
                return lista;
            }
        } catch (SQLException e) { throw new PersistenciaException("error al leer de la base de datos"); }
    }

    // Metodos Separados para Utilizar el metodo listaPorEstado en caso de que este vigente o no vigente.
    @Override
    public List<Insumo> obtenerVigentes()   throws PersistenciaException { return listarPorEstado(SELECT_VIGENTES);}
    @Override
    public List<Insumo> obtenerNoVigentes() throws PersistenciaException { return listarPorEstado(SELECT_NO_VIGENTES);}

    // Metodo Para Actualizar el estado de vigencia de los insumos dentro de la base de datos.
    @Override
    public void cambiarEstado(String sku, String estado) throws PersistenciaException {
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_ESTADO)) {
            ps.setString(1, estado);
            ps.setString(2, sku); // parametro para buscar entre codigosSKU
            if (ps.executeUpdate() == 0) throw new PersistenciaException("El SKU no existe");
        } catch (SQLException e) { throw new PersistenciaException("error al cambiar el estado"); }
    }
}