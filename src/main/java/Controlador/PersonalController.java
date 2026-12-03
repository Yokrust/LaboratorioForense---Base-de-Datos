package Controlador;

import DAO.Conexion;
import DAO.PersonalDao;
import DAO.PuestoTrabajoDAO;
import Modelo.Personal;
import Modelo.PuestoTrabajo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class PersonalController {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final PuestoTrabajo TODOS = new PuestoTrabajo(0, "Todos los puestos", null);

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<PuestoTrabajo> cbFiltroPuesto;
    @FXML private CheckBox chkMostrarBajas;

    @FXML private TableView<Personal> tablaPersonal;
    @FXML private TableColumn<Personal, String> colId;
    @FXML private TableColumn<Personal, String> colNombre;
    @FXML private TableColumn<Personal, String> colApellido;
    @FXML private TableColumn<Personal, String> colPuesto;
    @FXML private TableColumn<Personal, String> colAlta;
    @FXML private TableColumn<Personal, String> colBaja;

    @FXML private Label lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private ComboBox<PuestoTrabajo> cbPuesto;
    @FXML private ComboBox<String> cbGenero;
    @FXML private DatePicker dpNacimiento;
    @FXML private DatePicker dpAlta;
    @FXML private DatePicker dpBaja;
    @FXML private TextField txtCualificacion;
    @FXML private TextArea txtDetalles;
    @FXML private Label lblEstado;

    private PersonalDao personalDAO;
    private PuestoTrabajoDAO puestoDAO;
    private final ObservableList<Personal> todos = FXCollections.observableArrayList();
    private final FilteredList<Personal> filtrados = new FilteredList<>(todos, p -> true);
    private Personal personalSeleccionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdPersonal())));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colApellido.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApellido()));
        colPuesto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreTrabajo()));
        colAlta.setCellValueFactory(c -> new SimpleStringProperty(formatearFecha(c.getValue().getFechaAlta())));
        colBaja.setCellValueFactory(c -> new SimpleStringProperty(formatearFecha(c.getValue().getFechaBaja())));

        cbGenero.setItems(FXCollections.observableArrayList("Masculino", "Femenino", "No especificado"));

        SortedList<Personal> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaPersonal.comparatorProperty());
        tablaPersonal.setItems(ordenados);

        tablaPersonal.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrar(actual);
            }
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroPuesto.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        chkMostrarBajas.selectedProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
    }

    public void setConexion(Conexion conexion) {
        personalDAO = new PersonalDao(conexion);
        puestoDAO = new PuestoTrabajoDAO(conexion);
        cargarPuestos();
        cargarTabla();
    }

    private void cargarPuestos() {
        try {
            List<PuestoTrabajo> puestos = puestoDAO.listar();
            cbPuesto.setItems(FXCollections.observableArrayList(puestos));
            cbFiltroPuesto.getItems().setAll(TODOS);
            cbFiltroPuesto.getItems().addAll(puestos);
            cbFiltroPuesto.setValue(TODOS);
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los puestos: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            todos.setAll(personalDAO.listar());
            aplicarFiltro();
        } catch (SQLException e) {
            lblEstado.setText("No se pudo cargar el personal: " + e.getMessage());
        }
    }

    private void mostrar(Personal p) {
        personalSeleccionado = p;
        lblTitulo.setText("Empleado #" + p.getIdPersonal());
        txtNombre.setText(textoSeguro(p.getNombre()));
        txtApellido.setText(textoSeguro(p.getApellido()));

        for (PuestoTrabajo pt : cbPuesto.getItems()) {
            if (pt.getIdTrabajo() == p.getIdTrabajo()) {
                cbPuesto.setValue(pt);
                break;
            }
        }

        cbGenero.setValue(p.getGenero());
        dpNacimiento.setValue(aLocalDate(p.getFechaNacimiento()));
        dpAlta.setValue(aLocalDate(p.getFechaAlta()));
        dpBaja.setValue(aLocalDate(p.getFechaBaja()));
        txtCualificacion.setText(textoSeguro(p.getCualificacion()));
        txtDetalles.setText(textoSeguro(p.getDetallesAdicionales()));
    }

    private void aplicarFiltro() {
        String texto = normalizar(txtBuscar.getText());
        PuestoTrabajo puestoFiltro = cbFiltroPuesto.getValue();
        boolean mostrarBajas = chkMostrarBajas.isSelected();

        filtrados.setPredicate(p -> {
            if (!mostrarBajas && p.getFechaBaja() != null) {
                return false;
            }
            if (puestoFiltro != null && puestoFiltro.getIdTrabajo() != 0) {
                if (p.getIdTrabajo() != puestoFiltro.getIdTrabajo()) {
                    return false;
                }
            }
            if (!texto.isEmpty()) {
                String id = String.valueOf(p.getIdPersonal());
                String nombreCompleto = normalizar(p.getNombre() + " " + p.getApellido());
                String puesto = normalizar(p.getNombreTrabajo());
                String cualificacion = normalizar(p.getCualificacion());
                return id.contains(texto)
                        || nombreCompleto.contains(texto)
                        || puesto.contains(texto)
                        || cualificacion.contains(texto);
            }
            return true;
        });
    }

    @FXML
    private void buscar() {
        aplicarFiltro();
    }

    @FXML
    private void nuevo() {
        limpiar();
        dpAlta.setValue(LocalDate.now());
        txtNombre.requestFocus();
    }

    @FXML
    private void limpiar() {
        tablaPersonal.getSelectionModel().clearSelection();
        personalSeleccionado = null;
        lblTitulo.setText("Nuevo empleado");
        txtNombre.clear();
        txtApellido.clear();
        cbPuesto.setValue(null);
        cbGenero.setValue(null);
        dpNacimiento.setValue(null);
        dpAlta.setValue(null);
        dpBaja.setValue(null);
        txtCualificacion.clear();
        txtDetalles.clear();
        lblEstado.setText("");
    }

    @FXML
    private void guardar() {
        if (personalDAO == null) return;

        PuestoTrabajo puesto = cbPuesto.getValue();
        if (puesto == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un puesto de trabajo.");
            cbPuesto.requestFocus();
            return;
        }

        Personal personal = new Personal(
                personalSeleccionado == null ? 0 : personalSeleccionado.getIdPersonal(),
                puesto.getIdTrabajo(),
                txtNombre.getText(),
                txtApellido.getText(),
                cbGenero.getValue(),
                aInicioDia(dpNacimiento.getValue()),
                aInicioDia(dpAlta.getValue()),
                aInicioDia(dpBaja.getValue()),
                txtCualificacion.getText(),
                txtDetalles.getText()
        );

        try {
            if (personalSeleccionado == null) {
                int idGenerado = personalDAO.insertar(personal);
                cargarTabla();
                limpiar();
                lblEstado.setText("Empleado #" + idGenerado + " guardado correctamente.");
            } else {
                personalDAO.actualizar(personal);
                cargarTabla();
                limpiar();
                lblEstado.setText("Empleado #" + personal.getIdPersonal() + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo guardar el empleado: " + e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (personalDAO == null) return;
        if (personalSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un empleado de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar a \"" + personalSeleccionado + "\"?");
        if (lblEstado.getScene() != null) {
            confirmacion.initOwner(lblEstado.getScene().getWindow());
        }
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            int id = personalSeleccionado.getIdPersonal();
            personalDAO.eliminar(id);
            cargarTabla();
            limpiar();
            lblEstado.setText("Empleado #" + id + " eliminado.");
        } catch (SQLException e) {
            if ("23001".equals(e.getSQLState()) || "23503".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Registro en uso",
                        "No se puede eliminar este empleado porque tiene procedimientos registrados.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                        "No se pudo eliminar el empleado: " + e.getMessage());
            }
        }
    }

    private String formatearFecha(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.toLocalDate().format(FECHA);
    }

    private LocalDate aLocalDate(LocalDateTime fecha) {
        return fecha == null ? null : fecha.toLocalDate();
    }

    private LocalDateTime aInicioDia(LocalDate fecha) {
        return fecha == null ? null : fecha.atStartOfDay();
    }

    private String textoSeguro(String texto) {
        return texto == null ? "" : texto;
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