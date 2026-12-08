package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Contratante;

public class SolicitudController {
    // Datos generales de la solicitud
    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtCantidadVisitas;

    @FXML
    private ComboBox<String> cmbTipo;

    // Datos del contratante nuevo
    @FXML
    private VBox boxNuevoContratante;

    @FXML
    private TextField txtCodigoContratante;

    @FXML
    private TextField txtNombreContratante;

    @FXML
    private TextField txtCorreoContratante;

    @FXML
    private ComboBox<Contratante> cmbContratante;

    // Limpieza de vidrios
    @FXML
    private VBox boxVidrios;

    @FXML
    private TextField txtMetrosCuadrados;

    @FXML
    private ComboBox<String> cmbAcceso;

    // Limpieza de tapices
    @FXML
    private VBox boxTapices;

    @FXML
    private ComboBox<String> cmbMaterial;

    @FXML
    private ComboBox<String> cmbTratamiento;

    // Botones
    @FXML
    private Button btnNuevoContratante;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Vidrios", "Tapices");
        cmbAcceso.getItems().addAll("normal", "especial");
        cmbMaterial.getItems().addAll("tela", "cuero");
        cmbTratamiento.getItems().addAll("normal", "profundo");
    }

    @FXML
    private void seleccionarTipo() {
        String tipo = cmbTipo.getValue();
        boxVidrios.setDisable(!"Vidrios".equals(tipo));
        boxTapices.setDisable(!"Tapices".equals(tipo));
    }

    @FXML
    private void nuevoContratante(){
        if (boxNuevoContratante.isVisible()){
            boxNuevoContratante.setVisible(false);
            boxNuevoContratante.setManaged(false);

            btnNuevoContratante.setText("+ Contratante");
        }else {
            boxNuevoContratante.setVisible(true);
            boxNuevoContratante.setManaged(true);
            btnNuevoContratante.setText("Cancelar registro");
        }
    }

    @FXML
    private void cancelar(){
        Stage stage =(Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void guardar(){
        // validar datos ingresados
        if (!validarCamposGenerales()){
            return;
        }

        if (!validarCamposEspecificos()){
            return;
        }

        if (!validarContratante()){
            return;
        }

        //obtener o crear el contratante

        // crear la orden según el tipo de limpieza

        // guardar mediante el repository

        // cerrar el formulario si se guardó correctamente

    }

    private void mostrarError(String mensaje){
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error de validación");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private boolean validarCamposGenerales(){
        if (txtCodigo.getText().trim().isEmpty()){
            mostrarError("Debe ingresar el código de la solicitud.");
            return false;
        }

        if (txtDescripcion.getText().trim().isEmpty()){
            mostrarError("Debe ingresar una descripción.");
            return false;
        }

        if (txtCantidadVisitas.getText().trim().isEmpty()){
            mostrarError("Debe ingresar la cantidad de visitas.");
            return false;
        }
        if (cmbTipo.getValue()== null){
            mostrarError("Debe seleccionar un tipo de limpieza.");
            return false;
        }
        return true;

    }

    private boolean validarCamposEspecificos(){
        String tipo = cmbTipo.getValue();

        if ("Vidrios".equals(tipo)){
            if (txtMetrosCuadrados.getText().trim().isEmpty()){
                mostrarError("Debe ingresar los metros cuadrados.");
                return false;
            }

            if (cmbAcceso.getValue() ==null){
                mostrarError("Debe seleccionar el tipo de acceso.");
                return false;
            }

        }else if ("Tapices".equals(tipo)){
            if (cmbMaterial.getValue()== null){
                mostrarError("Debe seleccionar el material.");
                return false;
            }

            if (cmbTratamiento.getValue()==null){
                mostrarError("Debe seleccionare el tratamiento");
                return false;
            }
        }
        return true;
    }

    private boolean validarContratante(){
        if (boxNuevoContratante.isVisible()){
            if (txtCodigoContratante.getText().trim().isEmpty()){
                mostrarError("Debe ingresar el código del contratante.");
                return false;
            }

            if (txtNombreContratante.getText().trim().isEmpty()){
                mostrarError("Debe ingresar el nombre del contratante.");
                return false;
            }

            if (txtCodigoContratante.getText().trim().isEmpty()){
                mostrarError("Debe ingresar el correo del contratante.");
                return false;
            }
        }else {
            if (cmbContratante.getValue()==null){
                mostrarError("Debe seleccionar un contratante.");
                return false;
            }
        }
        return true;
    }


}
