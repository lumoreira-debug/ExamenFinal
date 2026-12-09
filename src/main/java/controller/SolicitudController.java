package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import model.LimiteSolicitudesException;
import model.Contratante;
import model.OrdenLimpieza;
import model.LimpiezaVidrios;
import model.LimpiezaTapices;
import repository.RutaLimpiaRepository;

import dao.PersistenciaException;

public class SolicitudController {
    private RutaLimpiaRepository repository;
    private OrdenLimpieza ordenOriginal;

    // Datos generales de la solicitud
    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtCantidadVisitas;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private ComboBox<String> cmbEstado;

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
        cmbEstado.getItems().addAll("Pendiente", "En proceso", "Finalizada");
        cmbEstado.setValue("Pendiente");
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
            cmbContratante.setDisable(false);
        }else {
            boxNuevoContratante.setVisible(true);
            boxNuevoContratante.setManaged(true);
            btnNuevoContratante.setText("Cancelar registro");
            cmbContratante.setDisable(true);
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

        try {
            int cantidadVisitas = Integer.parseInt(
                    txtCantidadVisitas.getText().trim()
            );
            if (cantidadVisitas < 1 || cantidadVisitas > 100) {
                mostrarError("La cantidad de visitas debe estar entre 1 y 100.");
                return;
            }

            double metrosCuadrados = 0;

            if ("Vidrios".equals(cmbTipo.getValue())){
                metrosCuadrados = Double.parseDouble(
                        txtMetrosCuadrados.getText().trim()
                );
                if (!(metrosCuadrados >= 1 && metrosCuadrados <= 500)) {
                    mostrarError("Los metros cuadrados deben estar entre 1 y 500.");
                    return;
                }
            }



            // OBTENER O CREAR CONTRATANTE
            Contratante contratante;

            if (boxNuevoContratante.isVisible()){
                contratante = new Contratante(txtCodigoContratante.getText().trim(),
                        txtNombreContratante.getText().trim(),
                        txtCorreoContratante.getText().trim()
                );

            }else {
                contratante = cmbContratante.getValue();
            }

            // CREAR LA ORDEN SEGÚN EL TIPO DE LIMPIEZA
            String estado = cmbEstado.getValue();
            OrdenLimpieza orden;

            if ("Vidrios".equals(cmbTipo.getValue())){

                orden = new LimpiezaVidrios(
                txtCodigo.getText().trim(),
                txtDescripcion.getText().trim(),
                cantidadVisitas,
                estado,
                contratante,
                metrosCuadrados,
                cmbAcceso.getValue()
                );
            }else {
                orden = new LimpiezaTapices(
                  txtCodigo.getText().trim(),
                  txtDescripcion.getText().trim(),
                  cantidadVisitas,
                  estado,
                  contratante,
                  cmbMaterial.getValue(),
                  cmbTratamiento.getValue()
                );
            }

            // GUARDAR MEDIANTE EL REPOSITORY
            repository.cargar();

            if (ordenOriginal == null && repository.existeCodigo(orden.getCodigo())) {
                mostrarError("El código de la solicitud ya existe.");
                return;
            }
            if (boxNuevoContratante.isVisible()){
                repository.agregar(contratante);
            }
            if (ordenOriginal == null) {
                repository.agregar(orden);
            } else {
                repository.modificar(ordenOriginal.getCodigo(), orden);
            }

            // CERRAR EL FORMULARIO
            cancelar();

        }catch (NumberFormatException e){
            mostrarError("La cantidad de visitas y los metros cuadrados deben ser números válidos.");
        }catch (IllegalArgumentException e){
            mostrarError(e.getMessage());
        }catch (PersistenciaException e){
            mostrarError(e.getMessage());
        }catch (LimiteSolicitudesException e) {
            mostrarError(e.getMessage());
        }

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
        if (!txtCodigo.getText().trim().matches("LIM-\\d{4}")){
            mostrarError("El código debe tener el formato LIM- seguido de 4 dígitos (ejemplo: LIM-0001).");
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
            if (!txtCodigoContratante.getText().trim().matches("ENT-[0-9]{4}")){
                mostrarError("El código del contratante debe tener el formato ENT- seguido de 4 dígitos (ejemplo: ENT-0001).");
                return false;
            }

            if (txtNombreContratante.getText().trim().isEmpty()){
                mostrarError("Debe ingresar el nombre del contratante.");
                return false;
            }

            if (txtCorreoContratante.getText().trim().isEmpty()){
                mostrarError("Debe ingresar el correo del contratante.");
                return false;
            }
            if (!txtCorreoContratante.getText().trim().matches("[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}")){
                mostrarError("El correo no es válido. Debe tener el formato correo@ejemplo.com");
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

    public void setRepository(RutaLimpiaRepository repository){
        this.repository = repository;
        cmbContratante.getItems().setAll(repository.obtenerContratantes());
    }

    public void cargarOrden(OrdenLimpieza orden) {
        //carga datos
        this.ordenOriginal = orden;
        txtCodigo.setText(orden.getCodigo());
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidadVisitas.setText(
                String.valueOf(orden.getCantidadVisitas())
        );

        // bloquear campos
        txtCodigo.setEditable(false);
        cmbTipo.setDisable(true);
        btnGuardar.setText("Guardar cambios");
        // seleccionar contratante
        for (Contratante c : cmbContratante.getItems()) {

            if (c.getCodigo().equals(orden.getContratante().getCodigo())) {
                cmbContratante.setValue(c);
                break;

            }
        }
        // cargar datos específicos
        if (orden instanceof LimpiezaVidrios) {

            LimpiezaVidrios v = (LimpiezaVidrios) orden;

            cmbTipo.setValue("Vidrios");

            txtMetrosCuadrados.setText(
                    String.valueOf(v.getMetrosCuadrados())
            );
            cmbAcceso.setValue(v.getAcceso());
        } else if (orden instanceof LimpiezaTapices) {

            LimpiezaTapices t = (LimpiezaTapices) orden;
            cmbTipo.setValue("Tapices");
            cmbMaterial.setValue(t.getMaterial());
            cmbTratamiento.setValue(t.getTratamiento());
        }
        seleccionarTipo();
        cmbEstado.setValue(orden.getEstado());
        cmbEstado.setDisable(false);
        btnGuardar.setText("Guardar cambios");
    }
}
