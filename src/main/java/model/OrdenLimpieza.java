package model;

public abstract class OrdenLimpieza {

    private final String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Contratante contratante;


    public OrdenLimpieza(String codigo,
                         String descripcion,
                         int cantidadVisitas,
                         String estado,
                         Contratante contratante) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadVisitas = cantidadVisitas;
        this.estado = "Pendiente";
        this.contratante = contratante;
    }

    public OrdenLimpieza(String codigo, String descripcion, int cantidadVisitas, Contratante contratante) {
        this("No info", "No info", 0, "No info", new Contratante());
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion== null || descripcion.trim().isEmpty()){
            throw new IllegalArgumentException("La descripcion no puede estar vacia");
        }
        this.descripcion = descripcion;
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public void cantidadVisitas(int cantidadVisitas) {
        if (cantidadVisitas < 1 || cantidadVisitas > 100){
            throw new IllegalArgumentException( "La cantidad de visitas debe estar entre 1 y 100");
        }
        this.cantidadVisitas = cantidadVisitas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null){
            throw new IllegalArgumentException("El estado no puede ser vacio.");
        }
        if (!estado.equals("Pendiente")&&
                !estado.equals("En proceso")&&
                !estado.equals("Finalizado")){
            throw new IllegalArgumentException("El estado ingresado no es valido.");
        }
        this.estado = estado;
    }

    public Contratante getContratante() {
        return contratante;
    }

    public void setContratante(Contratante contratante) {
        if (contratante == null ){
            throw  new IllegalArgumentException("Debe seleccionar un contratante");
        }
        this.contratante = contratante;
    }

    public abstract double calcularValor();
    public abstract String getTipo();
    public abstract double getMetrosCuadrados();
    public abstract String getAcceso();
    public abstract String getMaterial();
    public abstract String getTratamiento();
}
