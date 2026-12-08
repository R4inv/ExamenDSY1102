package controller;

import exception.LimiteActivoException;
import exception.PersistenciaException;
import exception.ValidacionException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.*;
import repository.SelloRepository;

public class FormularioOrdenController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<EstadoOrden> cmbEstado;

    @FXML private CheckBox chkNuevoComprador;
    @FXML private ComboBox<Comprador> cmbComprador;
    @FXML private GridPane panelNuevoComprador;
    @FXML private TextField txtCompCodigo;
    @FXML private TextField txtCompNombre;
    @FXML private TextField txtCompCorreo;

    @FXML private VBox panelManual;
    @FXML private TextField txtCaracteres;
    @FXML private ComboBox<String> cmbMaterial;

    @FXML private VBox panelAutomatico;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbTinta;

    private SelloRepository repository;
    private OrdenSello ordenEditar;
    private Runnable alGuardar;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Manual", "Automático"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cmbMaterial.setItems(FXCollections.observableArrayList("goma", "polímero"));
        cmbTamano.setItems(FXCollections.observableArrayList("pequeño", "grande"));
        cmbTinta.setItems(FXCollections.observableArrayList("negra", "color"));

        cmbTipo.valueProperty().addListener((obs, ant, tipo) -> actualizarPanelesTipo(tipo));

        chkNuevoComprador.selectedProperty().addListener((obs, ant, nuevo) -> {
            cmbComprador.setDisable(nuevo);
            panelNuevoComprador.setDisable(!nuevo);
        });
    }

    public void inicializar(SelloRepository repository, OrdenSello ordenEditar, Runnable alGuardar) {
        this.repository = repository;
        this.ordenEditar = ordenEditar;
        this.alGuardar = alGuardar;

        try {
            cmbComprador.setItems(FXCollections.observableArrayList(repository.listarCompradores()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los compradores: " + e.getMessage());
        }

        if (ordenEditar == null) {
            lblTitulo.setText("Nueva Solicitud");
            cmbTipo.setValue("Manual");
            cmbEstado.setValue(EstadoOrden.PENDIENTE);
            cmbEstado.setDisable(true);
            cmbMaterial.setValue("goma");
            cmbTamano.setValue("pequeño");
            cmbTinta.setValue("negra");
            actualizarPanelesTipo("Manual");
        } else {
            lblTitulo.setText("Editar Solicitud");
            txtCodigo.setText(ordenEditar.getCodigo());
            txtCodigo.setDisable(true);
            txtDescripcion.setText(ordenEditar.getDescripcion());
            txtCantidad.setText(String.valueOf(ordenEditar.getCantidad()));
            cmbEstado.setValue(ordenEditar.getEstado());
            cmbComprador.setValue(ordenEditar.getComprador());

            if (ordenEditar instanceof SelloManual manual) {
                cmbTipo.setValue("Manual");
                txtCaracteres.setText(String.valueOf(manual.getCaracteres()));
                cmbMaterial.setValue(manual.getMaterial());
                cmbTamano.setValue("pequeño");
                cmbTinta.setValue("negra");
            } else if (ordenEditar instanceof SelloAutomatico auto) {
                cmbTipo.setValue("Automático");
                cmbTamano.setValue(auto.getTamano());
                cmbTinta.setValue(auto.getTinta());
                cmbMaterial.setValue("goma");
            }
            actualizarPanelesTipo(cmbTipo.getValue());
        }
    }

    private void actualizarPanelesTipo(String tipo) {
        boolean esManual = "Manual".equals(tipo);
        panelManual.setDisable(!esManual);
        panelAutomatico.setDisable(esManual);
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText();
            String descripcion = txtDescripcion.getText();
            int cantidad = parsearEntero(txtCantidad.getText(), "La cantidad debe ser un número entero.");
            EstadoOrden estado = cmbEstado.getValue();

            Comprador comprador;
            if (chkNuevoComprador.isSelected()) {
                comprador = new Comprador(
                        txtCompCodigo.getText(),
                        txtCompNombre.getText(),
                        txtCompCorreo.getText()
                );
            } else {
                comprador = cmbComprador.getValue();
            }

            OrdenSello orden;
            if ("Manual".equals(cmbTipo.getValue())) {
                int caracteres = parsearEntero(txtCaracteres.getText(), "Los caracteres deben ser un número entero.");
                orden = new SelloManual(codigo, descripcion, cantidad, estado, comprador, caracteres, cmbMaterial.getValue());
            } else {
                orden = new SelloAutomatico(codigo, descripcion, cantidad, estado, comprador, cmbTamano.getValue(), cmbTinta.getValue());
            }

            if (ordenEditar == null) {
                repository.registrarOrden(orden, chkNuevoComprador.isSelected());
            } else {
                repository.actualizarOrden(orden, chkNuevoComprador.isSelected());
            }

            if (alGuardar != null) alGuardar.run();
            cerrarVentana();

        } catch (ValidacionException | LimiteActivoException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private int parsearEntero(String texto, String mensajeError) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de validación");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}