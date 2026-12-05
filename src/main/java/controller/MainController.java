package controller;

import dao.CompradorMySQLDAO;
import dao.OrdenSelloMySQLDAO;
import exception.PersistenciaException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.EstadoOrden;
import model.OrdenSello;
import repository.SelloRepository;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenSello> tablaOrdenes;
    @FXML private TableColumn<OrdenSello, String> colCodigo;
    @FXML private TableColumn<OrdenSello, String> colTipo;
    @FXML private TableColumn<OrdenSello, String> colComprador;
    @FXML private TableColumn<OrdenSello, String> colDescripcion;
    @FXML private TableColumn<OrdenSello, String> colEstado;
    @FXML private TableColumn<OrdenSello, String> colValor;
    @FXML private Label lblResumen;

    private final SelloRepository repository;
    private final ObservableList<OrdenSello> listaMaster = FXCollections.observableArrayList();
    private FilteredList<OrdenSello> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    public MainController() {
        this.repository = new SelloRepository(new OrdenSelloMySQLDAO(), new CompradorMySQLDAO());
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosPorEstado(); // Variante I2
        configurarFiltroTiempoReal(); // RF3

        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                lblResumen.setText(sel.obtenerResumen());
            } else {
                lblResumen.setText("Selecciona una solicitud para ver su resumen.");
            }
        });

        cargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colComprador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getComprador().getNombre()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty(formatoMoneda.format(d.getValue().calcularValor())));
    }

    private void configurarEstilosPorEstado() {
        tablaOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenSello item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.getEstado() == EstadoOrden.PENDIENTE) {
                    setStyle("-fx-background-color: #fef9c3;");
                } else if (item.getEstado() == EstadoOrden.EN_PROCESO) {
                    setStyle("-fx-background-color: #dbeafe;");
                } else if (item.getEstado() == EstadoOrden.FINALIZADA) {
                    setStyle("-fx-background-color: #dcfce7;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void configurarFiltroTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaster, p -> true);
        txtBuscar.textProperty().addListener((obs, ant, nuevoTexto) -> {
            String filtro = (nuevoTexto == null) ? "" : nuevoTexto.trim().toLowerCase();
            listaFiltrada.setPredicate(orden -> {
                if (filtro.isEmpty()) return true;
                return orden.getCodigo().toLowerCase().contains(filtro)
                        || orden.getComprador().getNombre().toLowerCase().contains(filtro);
            });
        });
        tablaOrdenes.setItems(listaFiltrada);
    }

    private void cargarDatos() {
        try {
            listaMaster.setAll(repository.listarOrdenes());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }
    }

    @FXML
    private void onNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarSolicitud() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Debes seleccionar una solicitud para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarSolicitud() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Debes seleccionar una solicitud para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                cargarDatos();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenSello ordenEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/formulario-orden.fxml"));
            Parent root = loader.load();

            FormularioOrdenController controller = loader.getController();
            controller.inicializar(repository, ordenEditar, this::cargarDatos);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/view/sellocraft.css").toExternalForm());

            Stage stage = new Stage();
            stage.setTitle(ordenEditar == null ? "Nueva Solicitud" : "Editar Solicitud " + ordenEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir ventana", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
