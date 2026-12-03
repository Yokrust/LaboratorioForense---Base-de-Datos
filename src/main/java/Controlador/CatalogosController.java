package Controlador;

import DAO.Conexion;
import DAO.EstadoCuerpoDAO;
import DAO.PuestoTrabajoDAO;
import Modelo.EstadoCuerpo;
import Modelo.PuestoTrabajo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.Optional;

public class CatalogosController {

    @FXML private TableView<EstadoCuerpo> tablaEstados;
    @FXML private TableColumn<EstadoCuerpo, String> colEstadoId;
    @FXML private TableColumn<EstadoCuerpo, String> colEstadoNombre;
    @FXML private TableColumn<EstadoCuerpo, String> colEstadoDescripcion;
    @FXML private TextField txtEstadoNombre;
    @FXML private TextArea txtEstadoDescripcion;

    @FXML private TableView<PuestoTrabajo> tablaPuestos;
    @FXML private TableColumn<PuestoTrabajo, String> colPuestoId;
    @FXML private TableColumn<PuestoTrabajo, String> colPuestoNombre;
    @FXML private TableColumn<PuestoTrabajo, String> colPuestoDescripcion;
    @FXML private TextField txtPuestoNombre;
    @FXML private TextArea txtPuestoDescripcion;

    @FXML private Label lblEstado;

    private EstadoCuerpoDAO estadoDAO;
    private PuestoTrabajoDAO puestoDAO;

    private final ObservableList<EstadoCuerpo> listaEstados = FXCollections.observableArrayList();
    private final ObservableList<PuestoTrabajo> listaPuestos = FXCollections.observableArrayList();

    private EstadoCuerpo estadoSeleccionado;
    private PuestoTrabajo puestoSeleccionado;

    @FXML
    private void initialize() {
        colEstadoId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdEstado())));
        colEstadoNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEstado()));
        colEstadoDescripcion.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getDescripcionEstado())));
        tablaEstados.setItems(listaEstados);

        tablaEstados.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            estadoSeleccionado = actual;
            if (actual != null) {
                txtEstadoNombre.setText(actual.getNombreEstado());
                txtEstadoDescripcion.setText(textoSeguro(actual.getDescripcionEstado()));
            }
        });

        colPuestoId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdTrabajo())));
        colPuestoNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreTrabajo()));
        colPuestoDescripcion.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getDescripcionTrabajo())));
        tablaPuestos.setItems(listaPuestos);

        tablaPuestos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            puestoSeleccionado = actual;
            if (actual != null) {
                txtPuestoNombre.setText(actual.getNombreTrabajo());
                txtPuestoDescripcion.setText(textoSeguro(actual.getDescripcionTrabajo()));
            }
        });
    }

    public void setConexion(Conexion conexion) {
        estadoDAO = new EstadoCuerpoDAO(conexion);
        puestoDAO = new PuestoTrabajoDAO(conexion);
        cargarEstados();
        cargarPuestos();
    }

    private void cargarEstados() {
        try {
            listaEstados.setAll(estadoDAO.listar());
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los estados: " + e.getMessage());
        }
    }

    private void cargarPuestos() {
        try {
            listaPuestos.setAll(puestoDAO.listar());
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los puestos: " + e.getMessage());
        }
    }

    // --- CRUD Estados del cuerpo ---

    @FXML
    private void nuevoEstado() {
        tablaEstados.getSelectionModel().clearSelection();
        estadoSeleccionado = null;
        txtEstadoNombre.clear();
        txtEstadoDescripcion.clear();
        txtEstadoNombre.requestFocus();
        lblEstado.setText("Listo para registrar un nuevo estado del cuerpo.");
    }

    @FXML
    private void guardarEstado() {
        if (estadoDAO == null) return;

        String nombre = txtEstadoNombre.getText();
        String descripcion = txtEstadoDescripcion.getText();

        try {
            if (estadoSeleccionado == null) {
                int idGenerado = estadoDAO.insertar(new EstadoCuerpo(0, nombre, descripcion));
                cargarEstados();
                nuevoEstado();
                lblEstado.setText("Estado #" + idGenerado + " guardado correctamente.");
            } else {
                EstadoCuerpo actualizado = new EstadoCuerpo(estadoSeleccionado.getIdEstado(), nombre, descripcion);
                estadoDAO.actualizar(actualizado);
                cargarEstados();
                nuevoEstado();
                lblEstado.setText("Estado #" + actualizado.getIdEstado() + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Nombre duplicado",
                        "Ya existe un estado con ese nombre.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                        "No se pudo guardar el estado: " + e.getMessage());
            }
        }
    }

    @FXML
    private void eliminarEstado() {
        if (estadoDAO == null) return;
        if (estadoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un estado de la tabla para eliminar.");
            return;
        }

        if (!confirmar("¿Eliminar el estado \"" + estadoSeleccionado.getNombreEstado() + "\"?")) {
            return;
        }

        try {
            int id = estadoSeleccionado.getIdEstado();
            estadoDAO.eliminar(id);
            cargarEstados();
            nuevoEstado();
            lblEstado.setText("Estado #" + id + " eliminado.");
        } catch (SQLException e) {
            if ("23001".equals(e.getSQLState()) || "23503".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Registro en uso",
                        "No se puede eliminar este estado porque ya está asignado a uno o más cuerpos.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                        "No se pudo eliminar el estado: " + e.getMessage());
            }
        }
    }

    // --- CRUD Puestos de trabajo ---

    @FXML
    private void nuevoPuesto() {
        tablaPuestos.getSelectionModel().clearSelection();
        puestoSeleccionado = null;
        txtPuestoNombre.clear();
        txtPuestoDescripcion.clear();
        txtPuestoNombre.requestFocus();
        lblEstado.setText("Listo para registrar un nuevo puesto de trabajo.");
    }

    @FXML
    private void guardarPuesto() {
        if (puestoDAO == null) return;

        String nombre = txtPuestoNombre.getText();
        String descripcion = txtPuestoDescripcion.getText();

        try {
            if (puestoSeleccionado == null) {
                int idGenerado = puestoDAO.insertar(new PuestoTrabajo(0, nombre, descripcion));
                cargarPuestos();
                nuevoPuesto();
                lblEstado.setText("Puesto #" + idGenerado + " guardado correctamente.");
            } else {
                PuestoTrabajo actualizado = new PuestoTrabajo(puestoSeleccionado.getIdTrabajo(), nombre, descripcion);
                puestoDAO.actualizar(actualizado);
                cargarPuestos();
                nuevoPuesto();
                lblEstado.setText("Puesto #" + actualizado.getIdTrabajo() + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Nombre duplicado",
                        "Ya existe un puesto de trabajo con ese nombre.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                        "No se pudo guardar el puesto: " + e.getMessage());
            }
        }
    }

    @FXML
    private void eliminarPuesto() {
        if (puestoDAO == null) return;
        if (puestoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un puesto de la tabla para eliminar.");
            return;
        }

        if (!confirmar("¿Eliminar el puesto \"" + puestoSeleccionado.getNombreTrabajo() + "\"?")) {
            return;
        }

        try {
            int id = puestoSeleccionado.getIdTrabajo();
            puestoDAO.eliminar(id);
            cargarPuestos();
            nuevoPuesto();
            lblEstado.setText("Puesto #" + id + " eliminado.");
        } catch (SQLException e) {
            if ("23001".equals(e.getSQLState()) || "23503".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Registro en uso",
                        "No se puede eliminar este puesto porque hay personal asignado a él.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                        "No se pudo eliminar el puesto: " + e.getMessage());
            }
        }
    }

    // --- Utilidades ---

    private String textoSeguro(String texto) {
        return texto == null ? "" : texto;
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        if (lblEstado.getScene() != null) {
            alerta.initOwner(lblEstado.getScene().getWindow());
        }
        Optional<ButtonType> resultado = alerta.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        if (lblEstado.getScene() != null) {
            alerta.initOwner(lblEstado.getScene().getWindow());
        }
        alerta.showAndWait();
    }
}