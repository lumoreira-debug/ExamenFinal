package controller;

import model.LimpiezaTapices;
import model.LimpiezaVidrios;
import model.OrdenLimpieza;
import repository.RutaLimpiaRepository;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;

public class MainController {

    @FXML
    private TableView<OrdenLimpieza> tablaOrdenes;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableColumn<OrdenLimpieza, String> colCodigo, colTipo, colContratante, colEstado;

    @FXML
    private TableColumn<OrdenLimpieza, Number> colValor;

    private RutaLimpiaRepository repository;

    public void setRepository(RutaLimpiaRepository repository) {
        this.repository = repository;
        cargar();
    }

    @FXML
    public void initialize() {

        colCodigo.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getCodigo()));

        colTipo.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        obtenerTipo(d.getValue())));

        colContratante.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getContratante().getNombre()));

        colEstado.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getEstado()));

        colValor.setCellValueFactory(d ->
                new javafx.beans.property.SimpleDoubleProperty(
                        d.getValue().calcularValor()));

        txtBuscar.textProperty().addListener((obs, ant, act) -> {
            if (repository != null) {
                buscar();
            }
        });
    }

    private String obtenerTipo(OrdenLimpieza v) {

        if (v instanceof LimpiezaVidrios) {
            return "LimpiezaVidrios";
        } else {
            return "LimpiezaTapices";
        }
    }

    @FXML
    private void guardar() {
        try {

            abrirFormulario(null);
            cargar();

        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void actualizar() {
        try {

            OrdenLimpieza v = tablaOrdenes.getSelectionModel().getSelectedItem();

            if (v == null)
                throw new IllegalArgumentException("Seleccione un registro");

            abrirFormulario(v);
            cargar();

        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void eliminar() {
        try {

            OrdenLimpieza v = tablaOrdenes.getSelectionModel().getSelectedItem();

            if (v == null)
                throw new IllegalArgumentException("Seleccione un registro");

            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
            alerta.setTitle("Eliminar solicitud");
            alerta.setHeaderText(null);
            alerta.setContentText("¿Desea eliminar la solicitud " + v.getCodigo() + "?");

            if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

                repository.eliminar(v);
                cargar();
            }

        } catch (Exception e) {
            error(e);
        }
    }

    private void abrirFormulario(OrdenLimpieza orden) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/solicitud.fxml"));

        Scene scene = new Scene(loader.load());

        SolicitudController controller = loader.getController();

        controller.setRepository(repository);

        Stage stage = new Stage();

        if (orden == null) {

            stage.setTitle("Nueva solicitud");

        } else {

            controller.cargarOrden(orden);
            stage.setTitle("Editar solicitud");
        }

        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
    }

    private void buscar() {
        String texto = txtBuscar.getText().trim().toLowerCase();

        ObservableList<OrdenLimpieza> lista =
                FXCollections.observableArrayList();

        for (OrdenLimpieza v : repository.obtenerTodos()) {

            if (v.getCodigo().toLowerCase().contains(texto)
                    || v.getContratante().getNombre().toLowerCase().contains(texto)) {
                lista.add(v);
            }
        }
        tablaOrdenes.setItems(lista);
    }
    private void cargar() {
        try {
            repository.cargar();
            buscar();

        } catch (Exception e) {
            error(e);
        }
    }
    private void error(Exception e) {

        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}
