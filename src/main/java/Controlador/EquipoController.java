package Controlador;

import DAO.Conexion;
import DAO.EquipoDAO;
import Modelo.Equipo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.text.Normalizer;
import java.util.Optional;

public class EquipoController {

    private static final String TODOS = "Todos";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroEstado;

    @FXML private TableView<Equipo> tablaEquipo;
    @FXML private TableColumn<Equipo, String> colId;
    @FXML private TableColumn<Equipo, String> colDetalles;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCantidad;

    @FXML private Label lblTitulo;
    @FXML private TextArea txtDetalles;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextField txtCantidad;
    @FXML private Label lblEstado;

    private EquipoDAO equipoDAO;
    private final ObservableList<Equipo> todos = FXCollections.observableArrayList();
    private final FilteredList<Equipo> filtrados = new FilteredList<>(todos, e -> true);
    private Equipo equipoSeleccionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdEquipo())));
        colDetalles.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalles()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCantidad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidadDisponible())));

        ObservableList<String> estados = FXCollections.observableArrayList(
                "Disponible", "En mantenimiento", "Fuera de servicio"
        );
        cbEstado.setItems(estados);
        cbEstado.setValue("Disponible");

        cbFiltroEstado.getItems().add(TODOS);
        cbFiltroEstado.getItems().addAll(estados);
        cbFiltroEstado.setValue(TODOS);

        SortedList<Equipo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaEquipo.comparatorProperty());
        tablaEquipo.setItems(ordenados);

        tablaEquipo.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrar(actual);
            }
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroEstado.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
    }

    public void setConexion(Conexion conexion) {
        equipoDAO = new EquipoDAO(conexion);
        cargarTabla();
    }

    @FXML
    private void buscar() {
        aplicarFiltro();
    }

    @FXML
    private void nuevo() {
        limpiar();
        txtDetalles.requestFocus();
    }

    @FXML
    private void limpiar() {
        tablaEquipo.getSelectionModel().clearSelection();
        equipoSeleccionado = null;
        lblTitulo.setText("Nuevo equipo");
        txtDetalles.clear();
        cbEstado.setValue("Disponible");
        txtCantidad.clear();
        lblEstado.setText("");
    }

    @FXML
    private void guardar() {
        if (equipoDAO == null) return;

        String detalles = txtDetalles.getText();
        String estado = cbEstado.getValue();
        String cantidadStr = txtCantidad.getText() == null ? "" : txtCantidad.getText().trim();

        if (cantidadStr.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Ingresa la cantidad disponible.");
            txtCantidad.requestFocus();
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "La cantidad debe ser un número entero válido.");
            txtCantidad.requestFocus();
            return;
        }

        try {
            if (equipoSeleccionado == null) {
                int idGenerado = equipoDAO.insertar(new Equipo(0, detalles, estado, cantidad));
                cargarTabla();
                limpiar();
                lblEstado.setText("Equipo #" + idGenerado + " guardado correctamente.");
            } else {
                Equipo actualizado = new Equipo(equipoSeleccionado.getIdEquipo(), detalles, estado, cantidad);
                equipoDAO.actualizar(actualizado);
                cargarTabla();
                limpiar();
                lblEstado.setText("Equipo #" + actualizado.getIdEquipo() + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo guardar el equipo: " + e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (equipoDAO == null) return;
        if (equipoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un equipo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el equipo #" + equipoSeleccionado.getIdEquipo() + "?");
        if (lblEstado.getScene() != null) {
            confirmacion.initOwner(lblEstado.getScene().getWindow());
        }
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            int id = equipoSeleccionado.getIdEquipo();
            equipoDAO.eliminar(id);
            cargarTabla();
            limpiar();
            lblEstado.setText("Equipo #" + id + " eliminado.");
        } catch (SQLException e) {
            if ("23001".equals(e.getSQLState()) || "23503".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Registro en uso",
                        "No se puede eliminar este equipo porque está asignado a uno o más procedimientos.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                        "No se pudo eliminar el equipo: " + e.getMessage());
            }
        }
    }


    // --- Utilidades ---
    private void cargarTabla() {
        try {
            todos.setAll(equipoDAO.listar());
            aplicarFiltro();
        } catch (SQLException e) {
            lblEstado.setText("No se pudo cargar el equipo: " + e.getMessage());
        }
    }

    private void mostrar(Equipo e) {
        equipoSeleccionado = e;
        lblTitulo.setText("Equipo #" + e.getIdEquipo());
        txtDetalles.setText(e.getDetalles() == null ? "" : e.getDetalles());
        cbEstado.setValue(e.getEstado());
        txtCantidad.setText(String.valueOf(e.getCantidadDisponible()));
    }

    private void aplicarFiltro() {
        String texto = normalizar(txtBuscar.getText());
        String estadoFiltro = cbFiltroEstado.getValue();

        filtrados.setPredicate(e -> {
            if (estadoFiltro != null && !TODOS.equals(estadoFiltro)) {
                if (!estadoFiltro.equals(e.getEstado())) {
                    return false;
                }
            }
            if (!texto.isEmpty()) {
                String id = String.valueOf(e.getIdEquipo());
                String detalles = normalizar(e.getDetalles());
                String estado = normalizar(e.getEstado());
                return id.contains(texto) || detalles.contains(texto) || estado.contains(texto);
            }
            return true;
        });
    }

    private String normalizar(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase().trim();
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
