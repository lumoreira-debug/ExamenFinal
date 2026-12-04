package dao;

import model.*;

import com.google.gson.*;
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
    @Override
    public List<OrdenLimpieza> listar() {
        return List.of();
    }

    @Override
    public void guardar(OrdenLimpieza item) {

    }

    @Override
    public void actualizar(OrdenLimpieza item) {

    }

    @Override
    public void eliminar(String codigo) {

    }
}
