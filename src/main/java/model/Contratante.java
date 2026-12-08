package model;

public class Contratante {

    private String codigo;
    private String nombre;
    private String correo;

    public Contratante() {
        this.codigo="No info";
        this.nombre="No info";
        this.correo="No info";
    }

    public Contratante(String codigo, String nombre, String correo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.length() !=8){
            throw new IllegalArgumentException("El codigo no puede ser vacio");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre no puede ser vacio");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty() ||
                !correo.contains("@") || !correo.contains(".")) {
            throw  new IllegalArgumentException("El correo electronico no es valido");
        }
        this.correo = correo;
    }
    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
