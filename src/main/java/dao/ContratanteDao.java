package dao;


import java.util.List;
import model.Contratante;
public interface ContratanteDao {

    List<Contratante> listar();
    void guardar (Contratante item);
    void actualizar (Contratante item);
    void eliminar (String codigo);
}
