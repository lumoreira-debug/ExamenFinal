package dao;

import model.OrdenLimpieza;
import conexion.ConexionBD;
import model.Contratante;
import model.LimpiezaVidrios;
import model.LimpiezaTapices;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class OrdenLimpiezaMySQLDAO implements OrdenLimpiezaDAO {
    @Override
    public List<OrdenLimpieza> listar() {
        List<OrdenLimpieza> lista = new ArrayList<>();

        String query = "SELECT " +
                "o.codigo, " +
                "o.descripcion, " +
                "o.cantidad_visitas, " +
                "o.estado, " +
                "o.tipo, " +
                "c.codigo AS codigo_contratante, " +
                "c.nombre, " +
                "c.correo, " +
                "v.metros_cuadrados, " +
                "v.acceso, " +
                "t.material, " +
                "t.tratamiento " +
                "FROM orden_limpieza o " +
                "JOIN contratante c " +
                "ON o.contratante_codigo = c.codigo " +
                "LEFT JOIN limpieza_vidrios v " +
                "ON o.codigo = v.codigo " +
                "LEFT JOIN limpieza_tapices t " +
                "ON o.codigo = t.codigo " +
                "ORDER BY o.codigo";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement bus = conexion.prepareStatement(query);
             ResultSet rs = bus.executeQuery()){

            while (rs.next()){
                String tipo = rs.getString("tipo");
                Contratante contratante = new Contratante(
                        rs.getString("codigo_contratante"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );

                // DECLARAR OBJETOS DE LA CLASE PADRE
                OrdenLimpieza o;

                if ("Vidrios".equals(tipo)){
                    o = new LimpiezaVidrios(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_visitas"),
                            rs.getString("estado"),
                            contratante,
                            rs.getDouble("metros_cuadrados"),
                            rs.getString("acceso")
                    );
                } else if ("Tapices".equals(tipo)) {
                    o = new LimpiezaTapices(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_visitas"),
                            rs.getString("estado"),
                            contratante,
                            rs.getString("material"),
                            rs.getString("tratamiento")
                    );

                }else {
                    throw new PersistenciaException(
                            "Tipo de limpieza desconocido en la base de datos.");
                }
                lista.add(o);
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al listar las órdenes de limpieza.", e);
        }
        return lista;
    }
    private String obtenerTipo(OrdenLimpieza item) {
        if (item instanceof LimpiezaVidrios) {
            return "Vidrios";
        }

        if (item instanceof LimpiezaTapices) {
            return "Tapices";
        }
        throw new PersistenciaException("Tipo de limpieza desconocido.");
    }

    private void guardarDetalle(Connection conexion,
                                OrdenLimpieza item) throws SQLException {
        if (item instanceof LimpiezaVidrios) {
            LimpiezaVidrios v = (LimpiezaVidrios) item;
            String query = "INSERT INTO limpieza_vidrios " +
                    "(codigo,metros_cuadrados,acceso) VALUES(?,?,?)";

            try (PreparedStatement ins = conexion.prepareStatement(query)) {
                ins.setString(1, v.getCodigo());
                ins.setDouble(2, v.getMetrosCuadrados());
                ins.setString(3, v.getAcceso());

                if (ins.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo guardar el detalle de vidrios.");
                }
            }
        } else if (item instanceof LimpiezaTapices) {
            LimpiezaTapices t = (LimpiezaTapices) item;
            String query = "INSERT INTO limpieza_tapices " +
                    "(codigo,material,tratamiento) VALUES(?,?,?)";

            try (PreparedStatement ins = conexion.prepareStatement(query)) {
                ins.setString(1, t.getCodigo());
                ins.setString(2, t.getMaterial());
                ins.setString(3, t.getTratamiento());

                if (ins.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo guardar el detalle de tapices.");
                }
            }
        } else {
            throw new PersistenciaException("Tipo de limpieza desconocido.");
        }
    }

    @Override
    public void guardar(OrdenLimpieza item) {
        String query = "INSERT INTO orden_limpieza " +
                "(codigo,descripcion,cantidad_visitas,estado," +
                "tipo,contratante_codigo) VALUES(?,?,?,?,?,?)";

        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ins = conexion.prepareStatement(query)) {
                ins.setString(1, item.getCodigo());
                ins.setString(2, item.getDescripcion());
                ins.setInt(3, item.getCantidadVisitas());
                ins.setString(4, item.getEstado());
                ins.setString(5, obtenerTipo(item));
                ins.setString(6, item.getContratante().getCodigo());
                int filas = ins.executeUpdate();

                if (filas != 1) {
                    throw new PersistenciaException(
                            "No se pudo guardar la orden.");
                }

                // Guardar los atributos específicos
                guardarDetalle(conexion, item);

                // Confirmar la transacción
                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al guardar la orden de limpieza.", e);
        }

    }

    private void eliminarDetalle(Connection conexion, String codigo) throws SQLException {

        String queryVidrios = "DELETE FROM limpieza_vidrios WHERE codigo=?";
        String queryTapices = "DELETE FROM limpieza_tapices WHERE codigo=?";
        int filasVidrios;
        int filasTapices;

        try (PreparedStatement del = conexion.prepareStatement(queryVidrios)) {

            del.setString(1, codigo);
            filasVidrios = del.executeUpdate();
        }
        try (PreparedStatement del = conexion.prepareStatement(queryTapices)) {

            del.setString(1, codigo);
            filasTapices = del.executeUpdate();
        }
        if (filasVidrios + filasTapices != 1) {
            throw new PersistenciaException(
                    "La orden no tiene un detalle válido.");
        }
    }

    @Override
    public void actualizar(OrdenLimpieza item) {
        String query = "UPDATE orden_limpieza SET " +
                "descripcion=?,cantidad_visitas=?,estado=?," +
                "tipo=?,contratante_codigo=? WHERE codigo=?";

        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);

            try (PreparedStatement mod = conexion.prepareStatement(query)) {

                mod.setString(1, item.getDescripcion());
                mod.setInt(2, item.getCantidadVisitas());
                mod.setString(3, item.getEstado());
                mod.setString(4, obtenerTipo(item));
                mod.setString(5, item.getContratante().getCodigo());
                mod.setString(6, item.getCodigo());
                int filas = mod.executeUpdate();

                if (filas != 1) {
                    throw new PersistenciaException(
                            "No se pudo actualizar la orden.");
                }

                // Eliminar los atributos específicos anteriores
                eliminarDetalle(conexion, item.getCodigo());

                // Guardar los nuevos atributos específicos
                guardarDetalle(conexion, item);
                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al modificar la orden de limpieza.", e);
        }

    }

    @Override
    public void eliminar(String codigo) {
        String query = "DELETE FROM orden_limpieza WHERE codigo=?";

        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);

            try (PreparedStatement del = conexion.prepareStatement(query)) {

                // Primero eliminar los atributos específicos
                eliminarDetalle(conexion, codigo);

                // Después eliminar la orden principal
                del.setString(1, codigo);
                int filas = del.executeUpdate();

                if (filas != 1) {
                    throw new PersistenciaException(
                            "No se pudo eliminar la orden.");
                }
                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al eliminar la orden de limpieza.", e);
        }

    }
}
