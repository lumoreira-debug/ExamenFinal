package dao;

import model.OrdenLimpieza;

import java.util.List;

public interface OrdenLimpiezaDAO{

    List<OrdenLimpieza> listar();
    void guardar (OrdenLimpieza item);
    void actualizar (OrdenLimpieza item);
    void eliminar (String codigo);
}
