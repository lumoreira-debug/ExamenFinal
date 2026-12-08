package dao;

import conexion.ConexionBD;
import model.Contratante;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContratanteMySQLDAO implements ContratanteDao{
    @Override
    public List<Contratante> listar() {
        List<Contratante> lista = new ArrayList<>();

        String query = "SELECT codigo, nombre, correo " +
                " FROM contratante "+
                "ORDER BY codigo";

        try (Connection conexion = ConexionBD.getConnection();
        PreparedStatement bus = conexion.prepareStatement(query);
        ResultSet rs = bus.executeQuery()){
            while (rs.next()){
                Contratante c = new Contratante(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );
                lista.add(c);
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al listar contratantes.", e);
        }
        return lista;

    }

    @Override
    public void guardar(Contratante item) {
        // CREAR QUERY
        String query = "INSERT INTO contratante(codigo,nombre,correo)"+
                "VALUES(?,?,?)";

        try (Connection conexion = ConexionBD.getConnection();
        PreparedStatement ins = conexion.prepareStatement(query)){
            //remplazar marcadores ?

            ins.setString(1, item.getCodigo());
            ins.setString(2, item.getNombre());
            ins.setString(3, item.getCorreo());
            int filas = ins.executeUpdate();

            if (filas != 1){
                throw new PersistenciaException("Error al agregar contratante.");
            }
        }catch (SQLException e){
            throw new PersistenciaException("Error al agregar contratante.", e);
        }

    }

    @Override
    public void actualizar(Contratante item) {
        String query = "UPDATE contratante SET nombre=?,correo=? "+
                "WHERE codigo=?";

        try (Connection conexion = ConexionBD.getConnection();
        PreparedStatement mod = conexion.prepareStatement(query)){
            mod.setString(1, item.getNombre());
            mod.setString(2, item.getCorreo());
            mod.setString(3, item.getCodigo());
            int filas = mod.executeUpdate();

            if (filas!=1){
                throw new PersistenciaException("Error al modificar contratante");
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al modificar contratabte.", e);
        }

    }

    @Override
    public void eliminar(String codigo) {
        String query = "DELETE FROM contratante WHERE codigo=?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement del = conexion.prepareStatement(query)) {
            del.setString(1, codigo);
            int filas = del.executeUpdate();

            if (filas != 1) {
                throw new PersistenciaException("No se encontró el contratante.");
            }
        }catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar contratante.", e);
        }
    }
}
