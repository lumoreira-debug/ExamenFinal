package dao;

import model.*;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class ContratanteArchivoDAO implements ContratanteDao{

    private final Path ruta = Paths.get("datos", "contratante.json");

    private static class Registro{
        String codigo, nombre, correo;
    }

    private final Gson gson=new GsonBuilder().setPrettyPrinting().create();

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

    private Registro convertir (Contratante v){
        Registro r = new Registro();
        r.codigo = v.getCodigo();
        r.nombre = v.getNombre();
        r.correo = v.getCorreo();
        return r;
    }
    private Contratante reconstruir (Registro r){
        return new Contratante(r.codigo,r.nombre,r.correo);
    }

    @Override
    public List<Contratante> listar() {
        List<Contratante> lista = new ArrayList<>();
        for(Registro r : leer()) lista.add(reconstruir(r));
        return listar();
    }

    @Override
    public void guardar(Contratante item) {
        List<Registro> datos = leer();
        for (Registro r : datos)
            if (r.codigo.equals(item.getCodigo())) throw new PersistenciaException("Codigo duplicado");
        datos.add(convertir(item));
        escribir(datos);
    }

    @Override
    public void actualizar(Contratante item) {
        List<Registro> datos = leer();
        boolean encontrado= false;
        for (int i = 0; 1 <datos.size(); i++){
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
