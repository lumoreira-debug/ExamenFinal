package repository;

import dao.ContratanteDao;
import dao.OrdenLimpiezaDAO;
import model.Contratante;
import model.OrdenLimpieza;
import model.LimiteSolicitudesException;

import java.util.ArrayList;

public class RutaLimpiaRepository {
    private ArrayList<Contratante> contratantes = new ArrayList<Contratante>();
    private ArrayList<OrdenLimpieza> ordenes = new ArrayList<OrdenLimpieza>();

    private final ContratanteDao contratanteDao;
    private final OrdenLimpiezaDAO ordenLimpiezaDao;

    public RutaLimpiaRepository(ContratanteDao contratanteDao, OrdenLimpiezaDAO ordenLimpieza) {
        this.contratanteDao = contratanteDao;
        this.ordenLimpiezaDao = ordenLimpieza;
    }

    public void cargar(){
        ArrayList<Contratante> nuevosContratantes =
                new ArrayList<Contratante>(contratanteDao.listar());

        ArrayList<OrdenLimpieza> nuevasOrdenes =
                new ArrayList<OrdenLimpieza>(ordenLimpiezaDao.listar());

        contratantes = nuevosContratantes;
        ordenes = nuevasOrdenes;
    }
    public ArrayList<Contratante> obtenerContratantes(){
        ArrayList<Contratante> resultado = new ArrayList<Contratante>();
        for (Contratante v : contratantes) resultado.add(v);
        return resultado;
    }
    public ArrayList<OrdenLimpieza> obtenerTodos(){
        ArrayList<OrdenLimpieza> resultado = new ArrayList<OrdenLimpieza>();
        for (OrdenLimpieza v : ordenes) resultado.add(v);
        return resultado;
    }
    public boolean existeCodigo (String codigo) {
        for (OrdenLimpieza v : obtenerTodos()){
            if (v.getCodigo().equalsIgnoreCase(codigo)) return true;
        }
        return false;
    }

    public boolean existeContratante (String codigo) {
        for (Contratante v : obtenerContratantes()) {
            if (v.getCodigo().equalsIgnoreCase(codigo))
                return true;
        }
        return false;
    }

    public void agregar (Contratante v) {
        cargar();
        if (existeContratante(v.getCodigo()))
            throw new IllegalArgumentException("El codigo ya existe.");

        ArrayList<Contratante> copia = new ArrayList<Contratante>(contratantes);

        copia.add(v);
        contratanteDao.guardar(v);
        contratantes = copia;
    }
    public int contarSolicitudes (String codigo) {
        int cantidad = 0;

        for (OrdenLimpieza v : obtenerTodos()) {
            if (v.getContratante().getCodigo().equalsIgnoreCase(codigo)){
                cantidad = cantidad+1;
            }
        }
        return cantidad;
    }
    public void agregar(OrdenLimpieza v) {
        cargar();
        if (existeCodigo(v.getCodigo()))
            throw new IllegalArgumentException("El codigo ya existe");
        if (!existeContratante(v.getContratante().getCodigo()))
            throw new IllegalArgumentException("El contratante no existe");
        if (contarSolicitudes(v.getContratante().getCodigo())>=5)
            throw new LimiteSolicitudesException("El contratante tiene un máximo de 5 solicitudes");
        if (!v.getEstado().equals("Pendiente"))
            throw new IllegalArgumentException("La orden debe comenzar en estado Pendiente");

        ArrayList<OrdenLimpieza> copia =
                new ArrayList<OrdenLimpieza>(ordenes);
        copia.add(v);
        ordenLimpiezaDao.guardar(v);
        ordenes = copia;
    }
    public void  modificar (String codigoOriginal, OrdenLimpieza nuevo) {
        cargar();

        if (!codigoOriginal.equals(nuevo.getCodigo()))
            throw new IllegalArgumentException("No se puede cambiar el codigo");
        OrdenLimpieza anterior = null;

        for (OrdenLimpieza v : obtenerTodos()) {
            if (v.getCodigo().equalsIgnoreCase(codigoOriginal)) {
                anterior = v;
                break;
            }
        }
        if (anterior == null)
            throw new IllegalArgumentException("Registro no encontrado");

        if (!anterior.getClass().equals(nuevo.getClass()))
            throw new IllegalArgumentException("No se puede cambiar el tipo de limpieza");

        if (!existeContratante(nuevo.getContratante().getCodigo()))
            throw new IllegalArgumentException("El contratante no existe");

        if (!anterior.getContratante().getCodigo().equalsIgnoreCase(
                nuevo.getContratante().getCodigo())) {

            if (contarSolicitudes(nuevo.getContratante().getCodigo())>=5)
                throw new LimiteSolicitudesException("El contratante tiene un máximo de 5 solicitudes");
        }
        ArrayList<OrdenLimpieza> copia= new ArrayList<OrdenLimpieza>(ordenes);

        for (int i = 0; i < copia.size(); i++){
            if (copia.get(i).getCodigo().equalsIgnoreCase(codigoOriginal)){
                copia.set(i, nuevo);
                break;
            }
        }
        ordenLimpiezaDao.actualizar(nuevo);
        ordenes = copia;
    }

    public void eliminar(OrdenLimpieza v) {
        cargar();

        if (!existeCodigo(v.getCodigo())) throw new IllegalArgumentException("Orden no encontrado");

        ArrayList<OrdenLimpieza> copia = new ArrayList<OrdenLimpieza>(ordenes);

        for (int i = 0; i < copia.size(); i++) {
            if (copia.get(i).getCodigo().equalsIgnoreCase(v.getCodigo())) {
                copia.remove(i);
                break;
            }
        }
        ordenLimpiezaDao.eliminar(v.getCodigo());
        ordenes = copia;
    }
    public ArrayList<OrdenLimpieza> buscar (String codigo) {
        ArrayList<OrdenLimpieza> resultado = new ArrayList<OrdenLimpieza>();

        for (OrdenLimpieza v : obtenerTodos()){
            if (v.getCodigo().equalsIgnoreCase(codigo)){
                resultado.add(v);
            }
        }
        return resultado;
    }
    public ArrayList<OrdenLimpieza> buscar (Contratante contratante) {
        ArrayList<OrdenLimpieza> resultado = new ArrayList<OrdenLimpieza>();

        for (OrdenLimpieza v : obtenerTodos()) {
            if (v.getContratante().getCodigo().equalsIgnoreCase(contratante.getCodigo())) {
                resultado.add(v);
            }
        }
        return resultado;
    }
}
