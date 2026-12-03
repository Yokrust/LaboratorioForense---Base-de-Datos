package Controlador;

import DAO.Conexion;
import DAO.EquipoDAO;
import DAO.ProcedimientoDAO;
import DAO.ProcedimientoEquipoDAO;
import Modelo.Equipo;
import Modelo.Procedimiento;
import Modelo.ProcedimientoEquipo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProcedimientosController {

    @FXML private TextField txtBuscar;

    @FXML private TableView<Procedimiento> tablaProcedimientos;
    @FXML private TableColumn<Procedimiento, String> colId;
    @FXML private TableColumn<Procedimiento, String> colCategoria;
    @FXML private TableColumn<Procedimiento, String> colDetalles;
    @FXML private TableColumn<Procedimiento, String> colEquipos;

    @FXML private Label lblTitulo;
    @FXML private TextField txtCategoria;
    @FXML private TextArea txtDetalles;

    @FXML private TableView<ProcedimientoEquipo> tablaEquipo;
    @FXML private TableColumn<ProcedimientoEquipo, String> colEquipo;
    @FXML private TableColumn<ProcedimientoEquipo, String> colCantidad;
    @FXML private ComboBox<Equipo> cbEquipo;
    @FXML private TextField txtCantidad;

    @FXML private Label lblEstado;

    private Conexion conexion;
    private ProcedimientoDAO procedimientoDAO;
    private ProcedimientoEquipoDAO procEquipoDAO;
    private EquipoDAO equipoDAO;

    private final ObservableList<Procedimiento> todos = FXCollections.observableArrayList();
    private final FilteredList<Procedimiento> filtrados = new FilteredList<>(todos, p -> true);
    private final ObservableList<ProcedimientoEquipo> equiposAsignados = FXCollections.observableArrayList();

    private final Map<Integer, Equipo> mapaEquipos = new HashMap<>();
    private final Map<Integer, Integer> conteoEquipos = new HashMap<>();

    private Procedimiento procedimientoSeleccionado;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdProcedimiento())));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria()));
        colDetalles.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getDetallesProcedimiento())));
        colEquipos.setCellValueFactory(c -> {
            int count = conteoEquipos.getOrDefault(c.getValue().getIdProcedimiento(), 0);
            return new SimpleStringProperty(String.valueOf(count));
        });

        SortedList<Procedimiento> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaProcedimientos.comparatorProperty());
        tablaProcedimientos.setItems(ordenados);

        colEquipo.setCellValueFactory(c -> {
            Equipo eq = mapaEquipos.get(c.getValue().getIdEquipo());
            String nombre = eq != null ? eq.getDetalles() : "Equipo #" + c.getValue().getIdEquipo();
            return new SimpleStringProperty(nombre);
        });
        colCantidad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidadEquipo())));
        tablaEquipo.setItems(equiposAsignados);

        tablaProcedimientos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrar(actual);
            }
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
    }

    public void setConexion(Conexion conexion) {
        this.conexion = conexion;
        this.procedimientoDAO = new ProcedimientoDAO(conexion);
        this.procEquipoDAO = new ProcedimientoEquipoDAO(conexion);
        this.equipoDAO = new EquipoDAO(conexion);
        cargarEquipos();
        cargarTabla();
    }

    private void cargarEquipos() {
        try {
            List<Equipo> equipos = equipoDAO.listar();
            mapaEquipos.clear();
            for (Equipo eq : equipos) {
                mapaEquipos.put(eq.getIdEquipo(), eq);
            }
            cbEquipo.setItems(FXCollections.observableArrayList(equipos));
        } catch (SQLException e) {
            lblEstado.setText("No se pudo cargar el catálogo de equipo: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            cargarEquipos();
            conteoEquipos.clear();
            for (ProcedimientoEquipo pe : procEquipoDAO.listar()) {
                conteoEquipos.merge(pe.getIdProcedimiento(), 1, Integer::sum);
            }
            todos.setAll(procedimientoDAO.listar());
            aplicarFiltro();
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los procedimientos: " + e.getMessage());
        }
    }

    private void mostrar(Procedimiento p) {
        procedimientoSeleccionado = p;
        lblTitulo.setText("Procedimiento #" + p.getIdProcedimiento());
        txtCategoria.setText(textoSeguro(p.getCategoria()));
        txtDetalles.setText(textoSeguro(p.getDetallesProcedimiento()));

        try {
            equiposAsignados.setAll(procEquipoDAO.listarPorProcedimiento(p.getIdProcedimiento()));
        } catch (SQLException e) {
            equiposAsignados.clear();
            lblEstado.setText("No se pudo cargar el equipo del procedimiento: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = normalizar(txtBuscar.getText());
        filtrados.setPredicate(p -> {
            if (texto.isEmpty()) return true;
            String id = String.valueOf(p.getIdProcedimiento());
            String categoria = normalizar(p.getCategoria());
            String detalles = normalizar(p.getDetallesProcedimiento());
            return id.contains(texto) || categoria.contains(texto) || detalles.contains(texto);
        });
    }

    @FXML
    private void buscar() {
        aplicarFiltro();
    }

    @FXML
    private void nuevo() {
        limpiar();
        txtCategoria.requestFocus();
    }

    @FXML
    private void agregarEquipo() {
        Equipo equipo = cbEquipo.getValue();
        if (equipo == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un equipo para agregar.");
            cbEquipo.requestFocus();
            return;
        }

        String cantStr = txtCantidad.getText() == null ? "" : txtCantidad.getText().trim();
        int cantidad = 1;
        if (!cantStr.isEmpty()) {
            try {
                cantidad = Integer.parseInt(cantStr);
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación", "La cantidad debe ser un número entero.");
                txtCantidad.requestFocus();
                return;
            }
        }

        if (cantidad <= 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "La cantidad debe ser mayor a 0.");
            txtCantidad.requestFocus();
            return;
        }

        for (ProcedimientoEquipo existente : equiposAsignados) {
            if (existente.getIdEquipo() == equipo.getIdEquipo()) {
                existente.setCantidadEquipo(cantidad);
                tablaEquipo.refresh();
                txtCantidad.clear();
                return;
            }
        }

        int idProc = procedimientoSeleccionado == null ? 0 : procedimientoSeleccionado.getIdProcedimiento();
        equiposAsignados.add(new ProcedimientoEquipo(idProc, equipo.getIdEquipo(), cantidad));
        cbEquipo.setValue(null);
        txtCantidad.clear();
    }

    @FXML
    private void quitarEquipo() {
        ProcedimientoEquipo seleccionado = tablaEquipo.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona una fila de la tabla de equipo para quitarla.");
            return;
        }
        equiposAsignados.remove(seleccionado);
    }

    @FXML
    private void limpiar() {
        tablaProcedimientos.getSelectionModel().clearSelection();
        procedimientoSeleccionado = null;
        lblTitulo.setText("Nuevo procedimiento");
        txtCategoria.clear();
        txtDetalles.clear();
        equiposAsignados.clear();
        cbEquipo.setValue(null);
        txtCantidad.clear();
        lblEstado.setText("");
    }

    @FXML
    private void guardar() {
        if (conexion == null) return;

        String categoria = txtCategoria.getText();
        String detalles = txtDetalles.getText();

        try (Connection conn = conexion.abrir()) {
            conn.setAutoCommit(false);
            try {
                int idProc;
                if (procedimientoSeleccionado == null) {
                    idProc = procedimientoDAO.insertar(conn, new Procedimiento(0, categoria, detalles));
                } else {
                    idProc = procedimientoSeleccionado.getIdProcedimiento();
                    procedimientoDAO.actualizar(conn, new Procedimiento(idProc, categoria, detalles));
                    procEquipoDAO.eliminarPorProcedimiento(conn, idProc);
                }

                for (ProcedimientoEquipo pe : equiposAsignados) {
                    Equipo eq = equipoDAO.buscarPorId(pe.getIdEquipo());
                    if (eq == null) {
                        throw new IllegalArgumentException("El equipo #" + pe.getIdEquipo() + " ya no existe.");
                    }
                    if (pe.getCantidadEquipo() > eq.getCantidadDisponible()) {
                        throw new IllegalArgumentException(
                                "La cantidad solicitada de \"" + eq.getDetalles() + "\" (" + pe.getCantidadEquipo()
                                        + ") supera la disponible (" + eq.getCantidadDisponible() + ").");
                    }
                    pe.setIdProcedimiento(idProc);
                    procEquipoDAO.insertar(conn, pe);
                }

                conn.commit();
                boolean eraNuevo = (procedimientoSeleccionado == null);
                cargarTabla();
                limpiar();
                lblEstado.setText("Procedimiento #" + idProc + (eraNuevo ? " guardado" : " actualizado") + " correctamente.");
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación (rollback aplicado)", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos (rollback aplicado)",
                    "No se pudo guardar el procedimiento: " + e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (procedimientoDAO == null) return;
        if (procedimientoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un procedimiento de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el procedimiento #" + procedimientoSeleccionado.getIdProcedimiento()
                + " (" + procedimientoSeleccionado.getCategoria() + ")?");
        if (lblEstado.getScene() != null) {
            confirmacion.initOwner(lblEstado.getScene().getWindow());
        }
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            int id = procedimientoSeleccionado.getIdProcedimiento();
            procedimientoDAO.eliminar(id);
            cargarTabla();
            limpiar();
            lblEstado.setText("Procedimiento #" + id + " eliminado.");
        } catch (SQLException e) {
            if ("23001".equals(e.getSQLState()) || "23503".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Registro en uso",
                        "No se puede eliminar este procedimiento porque ya fue aplicado a uno o más cuerpos.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                        "No se pudo eliminar el procedimiento: " + e.getMessage());
            }
        }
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