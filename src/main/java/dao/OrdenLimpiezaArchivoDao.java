package dao;

import model.*;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;


public class OrdenLimpiezaArchivoDao implements OrdenLimpiezaDAO{
    private final Path ruta = Paths.get("datos", "orden_limpieza.json");

    private static class Registro{
        String codigo, descripcion, estado, tipo;
        int cantidadVisitas;
        Contratante contratante;
        double metrosCuadrados;
        String acceso, material, tratamiento;
    }

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private List<Registro> leer(){
    if (!Files.exists(ruta)) return new ArrayList<>();
    try (Reader r = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)){
        Type tipo = new TypeToken<List<Registro>>(){
        }.getType();
        List<Registro> datos = gson.fromJson(r, tipo);
        return datos == null ? new ArrayList<>() : datos;
        }catch (IOException e){
            throw new PersistenciaException("No se puede leer JSON", e);

        }
    }

    private void escribir (List<Registro> datos){
        try {
            Files.createDirectories(ruta.getParent());
            try (Writer w = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)){
                gson.toJson(datos, w);
            }
        }catch (IOException e){
            throw new PersistenciaException("No se pudo guardar Json", e);
        }
    }

    private Registro convertir(OrdenLimpieza v){
        Registro r = new Registro();
        r.codigo = v.getCodigo();
        r.descripcion = v.getDescripcion();
        r.cantidadVisitas = v.getCantidadVisitas();
        r.estado = v.getEstado();
        r.contratante = v.getContratante();
        r.tipo = v.getTipo();
        r.metrosCuadrados = v.getMetrosCuadrados();
        r.acceso = v.getAcceso();
        r.material = v.getMaterial();
        r.tratamiento = v.getTratamiento();
        return r;
    }

    private OrdenLimpieza reconstruir(Registro r){
        if ("limpiezaVidrios".equals(r.tipo))
            return new LimpiezaVidrios(r.codigo, r.descripcion,r.cantidadVisitas,
                    r.estado,r.contratante,r.metrosCuadrados,r.acceso);
        if ("limpiezaTapices".equals(r.tipo))
            return new LimpiezaTapices(r.codigo, r.descripcion,r.cantidadVisitas,
                    r.estado,r.contratante,r.material,r.acceso);
        throw new PersistenciaException("Tipo de limpieza desconocido: " + r.tipo);
    }

    @Override
    public List<OrdenLimpieza> listar() {
        List<OrdenLimpieza> listar =new ArrayList<>();
        for (Registro r : leer()) listar.add(reconstruir(r));
        return listar();
    }

    @Override
    public void guardar(OrdenLimpieza item) {
        List<Registro> datos = leer();
        for (Registro r : datos)
            if (r.codigo.equals(item.getCodigo())) throw new PersistenciaException("Codigo duplicado");
        datos.add(convertir(item));
        escribir(datos);

    }

    @Override
    public void actualizar(OrdenLimpieza item) {
        List<Registro> datos = leer();
        boolean encontrado= false;
        for (int i =0; 1 <datos.size();i++){
            if (datos.get(i).codigo.equals(item.getCodigo())){
                datos.set(i, convertir(item));
                encontrado=true;
                break;
            }
        }
        if (!encontrado)throw new PersistenciaException("Codigo inexistente");
        escribir(datos);
    }

    @Override
    public void eliminar(String codigo) {
        List<Registro> datos = leer();
        boolean quitado = false;
        for (int i =0; 1 <datos.size();i++){
            if (datos.get(i).codigo.equals(codigo)){
                datos.remove(i);
                quitado=true;
                break;
            }
        }
        if (!quitado) throw new PersistenciaException("Codigo inexistente");
        escribir(datos);
    }
}
