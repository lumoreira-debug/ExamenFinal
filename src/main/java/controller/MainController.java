package controller;

import model.Contratante;
import model.LimpiezaTapices;
import model.LimpiezaVidrios;
import model.OrdenLimpieza;
import repository.RutaLimpiaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;

public class MainController {
    @FXML
    private TextField txtCodigo, txtDescripcion, txtCantidadVisitas, txtMetrosCuadrados;

    @FXML
    private ComboBox<String> cmbTipo, cmbEstado, cmbAcceso,
            cmbMaterial, cmbTratamiento;

    @FXML
    private ComboBox<Contratante> cmbContratante;

    @FXML
    private TableView<OrdenLimpieza> tabla;

    @FXML
    private TableColumn<OrdenLimpieza, String> colCodigo, colTipo, colContratante, colEstado;

    @FXML
    private TableColumn<OrdenLimpieza, Number> colValor;

    @FXML
    private Label lblEstado;

    private RutaLimpiaRepository repository;

    public void setRepository(RutaLimpiaRepository repository){
        this.repository = repository;
        cargar();
    }

    @FXML
    public void initialize(){

        cmbTipo.getItems().addAll("LimpiezaVidrios", "LimpiezaTapices");
        cmbTipo.getSelectionModel().selectFirst();

        cmbEstado.getItems().addAll("Pendiente", "En proceso", "Finalizada");
        cmbEstado.getSelectionModel().selectFirst();

        cmbAcceso.getItems().addAll("normal", "especial");
        cmbAcceso.getSelectionModel().selectFirst();

        cmbMaterial.getItems().addAll("tela", "cuero");
        cmbMaterial.getSelectionModel().selectFirst();

        cmbTratamiento.getItems().addAll("normal", "profundo");
        cmbTratamiento.getSelectionModel().selectFirst();

        cmbTipo.setOnAction(e -> actualizarCampos());
        actualizarCampos();

        colCodigo.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty
                (d.getValue().getCodigo()));

        colTipo.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(obtenerTipo(d.getValue())));

        colContratante.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getContratante().getNombre()));

        colEstado.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getEstado()));

        colValor.setCellValueFactory(d ->
                new javafx.beans.property.SimpleDoubleProperty(
                        d.getValue().calcularValor()));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, ant, act)-> {
            if (act != null) mostrar(act);
        });
    }
    private String obtenerTipo(OrdenLimpieza v) {
        if (v instanceof LimpiezaVidrios){
            return "LimpiezaVidrios";
        }else {
            return "LimpiezaTapices";
        }
    }
    private void actualizarCampos(){
        if ("LimpiezaVidrios". equals(cmbTipo.getValue())){
            txtMetrosCuadrados.setDisable(false);
            cmbAcceso.setDisable(false);

            cmbMaterial.setDisable(true);
            cmbTratamiento.setDisable(true);
        }else{
            txtMetrosCuadrados.setDisable(true);
            cmbAcceso.setDisable(true);

            cmbMaterial.setDisable(false);
            cmbTratamiento.setDisable(false);

        }
    }

    private OrdenLimpieza leerFormulario() {
        String codigo = txtCodigo.getText().trim();
        String descripcion = txtDescripcion.getText().trim();

        if (codigo.isEmpty() || descripcion.isEmpty())
            throw new IllegalArgumentException("Complete los cammpos");

        int cantidadVisitas = Integer.parseInt(txtCantidadVisitas.getText().trim());

        String estado = cmbEstado.getValue();

        Contratante contratante = cmbContratante.getValue();

        if (contratante == null) throw new IllegalArgumentException("Seleccione un contratante");

        if ("LimpiezaVidrios".equals(cmbTipo.getValue())){

            double metrosCuadrados = Double.parseDouble(txtMetrosCuadrados.getText().trim());

            String acceso = cmbAcceso.getValue();

            return new LimpiezaVidrios(codigo, descripcion, cantidadVisitas, estado, contratante, metrosCuadrados, acceso);
        }else{
            String material = cmbMaterial.getValue();
            String tratamiento = cmbTratamiento.getValue();

            return new LimpiezaTapices(codigo, descripcion, cantidadVisitas, estado, contratante, material, tratamiento);
        }
    }
    private void mostrar (OrdenLimpieza v){
        txtCodigo.setText(v.getCodigo());
        txtDescripcion.setText(v.getDescripcion());
        txtCantidadVisitas.setText(String.valueOf(v.getCantidadVisitas()));

        cmbEstado.setValue(v.getEstado());
        cmbContratante.setValue(v.getContratante());

        if (v instanceof LimpiezaVidrios) {
            cmbTipo.setValue("LimpiezaVidrios");

            txtMetrosCuadrados.setText(String.valueOf(((LimpiezaVidrios)v).getMetrosCuadrados()));

            cmbAcceso.setValue(((LimpiezaVidrios) v).getAcceso());
        }else  if (v instanceof LimpiezaTapices){
            cmbTipo.setValue("LimpiezaTapices");

            cmbMaterial.setValue(((LimpiezaTapices)v).getMaterial());

            cmbTratamiento.setValue(((LimpiezaTapices) v).getTratamiento());
        }

        txtCodigo.setDisable(true);
        cmbTipo.setDisable(true);

        actualizarCampos();
    }

    @FXML
    private void guardar(){
        try {
            cmbEstado.setValue("Pendiente");

            repository.agregar(leerFormulario());

            limpiar();
            cargar();
            lblEstado.setText("Registro agregado");
        }catch (Exception e){
            error(e);
        }
    }
    @FXML
    private void actualizar(){
        try {
            OrdenLimpieza v = tabla.getSelectionModel().getSelectedItem();

            if (v == null) throw new IllegalArgumentException("Seleccione un registro");

            repository.modificar(v.getCodigo(),leerFormulario());

            limpiar();
            cargar();
            lblEstado.setText("Registro actualizado");
        }catch (Exception e){
            error(e);
        }
    }

    @FXML
    private void eliminar(){
        try {
            OrdenLimpieza v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione un registro");

            repository.eliminar(v);

            limpiar();
            cargar();
            lblEstado.setText("Registro eliminado");
        }catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void limpiar(){

        txtCodigo.clear();
        txtDescripcion.clear();
        txtCantidadVisitas.clear();
        txtMetrosCuadrados.clear();

        cmbTipo.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().selectFirst();
        cmbAcceso.getSelectionModel().selectFirst();
        cmbMaterial.getSelectionModel().selectFirst();
        cmbTratamiento.getSelectionModel().selectFirst();
        cmbContratante.getSelectionModel().selectFirst();

        tabla.getSelectionModel().getSelectedItem();

        txtCodigo.setDisable(false);
        cmbTipo.setDisable(false);

        actualizarCampos();
    }


    @FXML
    private void cargar(){
        try {
            repository.cargar();
            tabla.setItems(FXCollections.observableArrayList(repository.obtenerTodos()));

            cmbContratante.setItems(FXCollections.observableArrayList(repository.obtenerContratantes()));

            lblEstado.setText("Registro cargados");
        }catch (Exception e){
            error(e);
        }
    }
    private void error(Exception e){
        lblEstado.setText("Error: " +e.getMessage());

        new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();
    }
}
