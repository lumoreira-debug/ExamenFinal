package model;

public final class LimpiezaTapices extends OrdenLimpieza implements Resumen {

    private String material;
    private String tratamiento;

    public LimpiezaTapices(String codigo,
                           String descripcion,
                           int cantidadVisitas,
                           String estado,
                           Contratante contratante,
                           String material,
                           String tratamiento) {
        super(codigo, descripcion, cantidadVisitas, estado, contratante);
        this.material = material;
        this.tratamiento = tratamiento;
    }

    public LimpiezaTapices(String codigo, String descripcion, int cantidadVisitas, Contratante contratante) {
        super(codigo, descripcion, cantidadVisitas, contratante);
        this.material = "No info";
        this.tratamiento = "No info";
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material==null ||
                (!material.equals("tela") &&
                        !material.equals("cuero"))){
            throw new IllegalArgumentException("Material invalido");
        }
        this.material = material;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        if (tratamiento == null ||
                (!tratamiento.equals("normal") &&
                        !tratamiento.equals("profundo"))){
            throw new IllegalArgumentException("Tratamiento invalido");
        }
        this.tratamiento = tratamiento;
    }


    @Override
    public double calcularValor() {
        double tarifaMaterial;
        double recargoTratamiento;
        if (this.getMaterial().equals("tela")){
            tarifaMaterial = 2000;
        }else {
            tarifaMaterial=3500;
        }
        if (this.getTratamiento().equals("profundo")){
            recargoTratamiento=500;
        }else{
            recargoTratamiento=0;
        }
        return this.getCantidadVisitas() *
                (tarifaMaterial+recargoTratamiento);
        }

    @Override
    public String obtenerResumen() {
        return "Codigo: " + this.getCodigo()+
                "Descripcion: " + this.getDescripcion()+
                "Oontratante: " + this.getContratante().getNombre()+
                "Cantidad de visitas: " + this.getCantidadVisitas()+
                "Material: " + this.getMaterial()+
                "Tratamiento: " + this.getTratamiento()+
                "Estado: " + this.getEstado()+
                "Valor total: $" + this.calcularValor();
    }
}
