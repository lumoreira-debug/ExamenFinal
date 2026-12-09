package model;

public final class LimpiezaVidrios extends OrdenLimpieza implements Resumible {

    private double metrosCuadrados;
    private String acceso;


    public LimpiezaVidrios(String codigo, String descripcion, int cantidadVisitas,
                           String estado, Contratante contratante,
                           double metrosCuadrados, String acceso) {
        super(codigo, descripcion, cantidadVisitas, estado, contratante);

        this.metrosCuadrados = metrosCuadrados;
        this.acceso = acceso;
    }

    public double getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(double metrosCuadrados) {
        if (metrosCuadrados < 1 || metrosCuadrados >500){
            throw new IllegalArgumentException("Los metros cuadrados deben estar entre 1 y 500");
        }
        this.metrosCuadrados = metrosCuadrados;
    }

    public String getAcceso() {
        return acceso;
    }

    public void setAcceso(String acceso) {
        if (acceso == null || (!acceso.equals("normal") &&
                               !acceso.equals("especial"))){
            throw new IllegalArgumentException("El acceso debe ser normal o especial");
        }
        this.acceso = acceso;
    }

    @Override
    public double calcularValor() {
        if (this.getAcceso().equals("normal")){
            return this.getCantidadVisitas() *
                    this.getMetrosCuadrados()* 50;
        }
        if (this.getAcceso().equals("especial")){
            return this.getCantidadVisitas() *
                    this.getMetrosCuadrados()* 150;
        }
        return 0;
    }

    @Override
    public String obtenerResumen() {
        return "Codigo: " + this.getCodigo()+
                "\nDescripcion: " + this.getDescripcion()+
                "\nContratante: " + this.getContratante().getNombre()+
                "\nCantidad de visitas: " + this.getCantidadVisitas()+
                "\nMetros cuadrados: " + this.getMetrosCuadrados()+
                "\nAcceso: " + this.getAcceso()+
                "\nEstado: " + this.getEstado()+
                "\nValor total: $" + this.calcularValor();
    }





















}
