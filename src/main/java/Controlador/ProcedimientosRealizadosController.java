package Controlador;

import DAO.Conexion;
import DAO.CuerpoDAO;
import DAO.EstadoCuerpoDAO;
import DAO.PersonalDao;
import DAO.ProcedimientoCuerpoDAO;
import DAO.ProcedimientoDAO;
import Modelo.Cuerpo;
import Modelo.EstadoCuerpo;
import Modelo.Personal;
import Modelo.Procedimiento;
import Modelo.ProcedimientoCuerpo;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.util.StringConverter;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProcedimientosRealizadosController {

    private static final Procedimiento TODOS_PROC = new Procedimiento(0, "Todos los procedimientos", null);

    @FXML private ComboBox<Cuerpo> cbFiltroCuerpo;
    @FXML private ComboBox<Procedimiento> cbFiltroProcedimiento;

    @FXML private TableView<ProcedimientoCuerpo> tablaRegistros;
    @FXML private TableColumn<ProcedimientoCuerpo, String> colCuerpo;
    @FXML private TableColumn<ProcedimientoCuerpo, String> colProcedimiento;
    @FXML private TableColumn<ProcedimientoCuerpo, String> colPersonal;
    @FXML private TableColumn<ProcedimientoCuerpo, String> colResultados;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<Cuerpo> cbCuerpo;
    @FXML private ComboBox<Procedimiento> cbProcedimiento;
    @FXML private ComboBox<Personal> cbPersonal;
    @FXML private TextArea txtResultados;
    @FXML private TextArea txtDetalles;
    @FXML private CheckBox chkAutopsia;
    @FXML private ComboBox<EstadoCuerpo> cbNuevoEstado;
    @FXML private Label lblEstado;

    private Conexion conexion;
    private ProcedimientoCuerpoDAO procCuerpoDAO;
    private CuerpoDAO cuerpoDAO;
    private ProcedimientoDAO procedimientoDAO;
    private PersonalDao personalDAO;
    private EstadoCuerpoDAO estadoDAO;

    private final ObservableList<ProcedimientoCuerpo> todos = FXCollections.observableArrayList();
    private final FilteredList<ProcedimientoCuerpo> filtrados = new FilteredList<>(todos, r -> true);

    private final Map<Integer, Cuerpo> mapaCuerpos = new HashMap<>();
    private final Map<Integer, Procedimiento> mapaProcedimientos = new HashMap<>();
    private final Map<Integer, Personal> mapaPersonal = new HashMap<>();

    private Cuerpo filtroTodosCuerpo;
    private ProcedimientoCuerpo registroSeleccionado;

    @FXML
    private void initialize() {
        colCuerpo.setCellValueFactory(c -> new SimpleStringProperty("Cuerpo #" + c.getValue().getIdCuerpo()));
        colProcedimiento.setCellValueFactory(c -> {
            Procedimiento p = mapaProcedimientos.get(c.getValue().getIdProcedimiento());
            return new SimpleStringProperty(p != null ? p.getCategoria() : "Proc. #" + c.getValue().getIdProcedimiento());
        });
        colPersonal.setCellValueFactory(c -> {
            Personal per = mapaPersonal.get(c.getValue().getIdPersonal());
            return new SimpleStringProperty(per != null ? per.toString() : "Personal #" + c.getValue().getIdPersonal());
        });
        colResultados.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getResultados())));

        StringConverter<Cuerpo> cuerpoConverter = new StringConverter<>() {
            @Override
            public String toString(Cuerpo c) {
                if (c == null) return "";
                if (c.getIdCuerpo() == 0) return "Todos los cuerpos";
                return "Cuerpo #" + c.getIdCuerpo() + " (" + textoSeguro(c.getNombreEstado()) + ")";
            }

            @Override
            public Cuerpo fromString(String s) {
                return null;
            }
        };
        cbCuerpo.setConverter(cuerpoConverter);
        cbFiltroCuerpo.setConverter(cuerpoConverter);

        SortedList<ProcedimientoCuerpo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaRegistros.comparatorProperty());
        tablaRegistros.setItems(ordenados);

        tablaRegistros.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrar(actual);
            }
        });

        cbCuerpo.valueProperty().addListener((obs, anterior, actual) -> {
            if (actual != null && registroSeleccionado == null) {
                chkAutopsia.setSelected(actual.isAutopsiaRealizada());
                seleccionarEstadoPorId(actual.getIdEstado());
            }
        });

        cbFiltroCuerpo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroProcedimiento.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
    }

    public void setConexion(Conexion conexion) {
        this.conexion = conexion;
        this.procCuerpoDAO = new ProcedimientoCuerpoDAO(conexion);
        this.cuerpoDAO = new CuerpoDAO(conexion);
        this.procedimientoDAO = new ProcedimientoDAO(conexion);
        this.personalDAO = new PersonalDao(conexion);
        this.estadoDAO = new EstadoCuerpoDAO(conexion);

        cargarCatalogos();
        cargarTabla();
    }

    private void cargarCatalogos() {
        try {
            List<Cuerpo> cuerpos = cuerpoDAO.listar();
            mapaCuerpos.clear();
            for (Cuerpo c : cuerpos) {
                mapaCuerpos.put(c.getIdCuerpo(), c);
            }
            cbCuerpo.setItems(FXCollections.observableArrayList(cuerpos));

            filtroTodosCuerpo = new Cuerpo(0, 0, false, null, null, null, null, null, null, null, null, null, null, null);
            cbFiltroCuerpo.getItems().setAll(filtroTodosCuerpo);
            cbFiltroCuerpo.getItems().addAll(cuerpos);
            cbFiltroCuerpo.setValue(filtroTodosCuerpo);

            List<Procedimiento> procedimientos = procedimientoDAO.listar();
            mapaProcedimientos.clear();
            for (Procedimiento p : procedimientos) {
                mapaProcedimientos.put(p.getIdProcedimiento(), p);
            }
            cbProcedimiento.setItems(FXCollections.observableArrayList(procedimientos));
            cbFiltroProcedimiento.getItems().setAll(TODOS_PROC);
            cbFiltroProcedimiento.getItems().addAll(procedimientos);
            cbFiltroProcedimiento.setValue(TODOS_PROC);

            List<Personal> personal = personalDAO.listar();
            mapaPersonal.clear();
            for (Personal per : personal) {
                mapaPersonal.put(per.getIdPersonal(), per);
            }
            cbPersonal.setItems(FXCollections.observableArrayList(personal));

            cbNuevoEstado.setItems(FXCollections.observableArrayList(estadoDAO.listar()));
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los catálogos: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            todos.setAll(procCuerpoDAO.listar());
            aplicarFiltro();
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los registros: " + e.getMessage());
        }
    }

    private void mostrar(ProcedimientoCuerpo pc) {
        registroSeleccionado = pc;
        lblTitulo.setText("Editar registro");

        Cuerpo cuerpo = mapaCuerpos.get(pc.getIdCuerpo());
        cbCuerpo.setValue(cuerpo);
        cbProcedimiento.setValue(mapaProcedimientos.get(pc.getIdProcedimiento()));
        cbPersonal.setValue(mapaPersonal.get(pc.getIdPersonal()));

        // Forman la llave primaria: no se pueden cambiar al editar
        cbCuerpo.setDisable(true);
        cbProcedimiento.setDisable(true);
        cbPersonal.setDisable(true);

        txtResultados.setText(textoSeguro(pc.getResultados()));
        txtDetalles.setText(textoSeguro(pc.getDetallesAdicionales()));

        if (cuerpo != null) {
            chkAutopsia.setSelected(cuerpo.isAutopsiaRealizada());
            seleccionarEstadoPorId(cuerpo.getIdEstado());
        }
    }

    private void seleccionarEstadoPorId(int idEstado) {
        for (EstadoCuerpo est : cbNuevoEstado.getItems()) {
            if (est.getIdEstado() == idEstado) {
                cbNuevoEstado.setValue(est);
                break;
            }
        }
    }

    private void aplicarFiltro() {
        Cuerpo cuerpoFiltro = cbFiltroCuerpo.getValue();
        Procedimiento procFiltro = cbFiltroProcedimiento.getValue();

        filtrados.setPredicate(r -> {
            if (cuerpoFiltro != null && cuerpoFiltro.getIdCuerpo() != 0) {
                if (r.getIdCuerpo() != cuerpoFiltro.getIdCuerpo()) {
                    return false;
                }
            }
            if (procFiltro != null && procFiltro.getIdProcedimiento() != 0) {
                if (r.getIdProcedimiento() != procFiltro.getIdProcedimiento()) {
                    return false;
                }
            }
            return true;
        });
    }

    @FXML
    private void nuevo() {
        limpiar();
        cbCuerpo.requestFocus();
    }

    @FXML
    private void limpiar() {
        tablaRegistros.getSelectionModel().clearSelection();
        registroSeleccionado = null;
        lblTitulo.setText("Registrar procedimiento en un cuerpo");

        cbCuerpo.setDisable(false);
        cbProcedimiento.setDisable(false);
        cbPersonal.setDisable(false);

        cbCuerpo.setValue(null);
        cbProcedimiento.setValue(null);
        cbPersonal.setValue(null);
        txtResultados.clear();
        txtDetalles.clear();
        chkAutopsia.setSelected(false);
        cbNuevoEstado.setValue(null);
        lblEstado.setText("");
    }

    @FXML
    private void guardar() {
        if (conexion == null) return;

        Cuerpo cuerpo = cbCuerpo.getValue();
        Procedimiento proc = cbProcedimiento.getValue();
        Personal personal = cbPersonal.getValue();

        if (cuerpo == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un cuerpo.");
            cbCuerpo.requestFocus();
            return;
        }
        if (proc == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un procedimiento.");
            cbProcedimiento.requestFocus();
            return;
        }
        if (personal == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona al personal que realizó el procedimiento.");
            cbPersonal.requestFocus();
            return;
        }

        ProcedimientoCuerpo pc = new ProcedimientoCuerpo(
                cuerpo.getIdCuerpo(),
                proc.getIdProcedimiento(),
                personal.getIdPersonal(),
                txtResultados.getText(),
                txtDetalles.getText()
        );

        try (Connection conn = conexion.abrir()) {
            conn.setAutoCommit(false);
            try {
                if (registroSeleccionado == null) {
                    procCuerpoDAO.insertar(conn, pc);
                } else {
                    procCuerpoDAO.actualizar(conn, pc);
                }

                // Actualizar también el cuerpo dentro de la misma transacción
                Cuerpo cuerpoActual = cuerpoDAO.buscarPorId(cuerpo.getIdCuerpo());
                if (cuerpoActual == null) {
                    throw new IllegalArgumentException("El cuerpo seleccionado ya no existe en la base de datos.");
                }
                cuerpoActual.setAutopsiaRealizada(chkAutopsia.isSelected());
                if (cbNuevoEstado.getValue() != null) {
                    cuerpoActual.setIdEstado(cbNuevoEstado.getValue().getIdEstado());
                }
                cuerpoDAO.actualizar(conn, cuerpoActual);

                conn.commit();
                boolean eraNuevo = (registroSeleccionado == null);
                cargarCatalogos();
                cargarTabla();
                limpiar();
                lblEstado.setText("Registro " + (eraNuevo ? "guardado" : "actualizado")
                        + " y cuerpo #" + cuerpoActual.getIdCuerpo() + " actualizado en transacción.");
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación (rollback aplicado)", e.getMessage());
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                mostrarAlerta(Alert.AlertType.WARNING, "Registro duplicado (rollback aplicado)",
                        "Ya existe un registro para ese cuerpo, procedimiento y personal.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos (rollback aplicado)",
                        "No se pudo guardar el registro: " + e.getMessage());
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (procCuerpoDAO == null) return;
        if (registroSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un registro de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el registro \"" + registroSeleccionado + "\"?");
        if (lblEstado.getScene() != null) {
            confirmacion.initOwner(lblEstado.getScene().getWindow());
        }
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            procCuerpoDAO.eliminar(
                    registroSeleccionado.getIdProcedimiento(),
                    registroSeleccionado.getIdCuerpo(),
                    registroSeleccionado.getIdPersonal()
            );
            cargarTabla();
            limpiar();
            lblEstado.setText("Registro eliminado.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo eliminar el registro: " + e.getMessage());
        }
    }

    private String textoSeguro(String texto) {
        return texto == null ? "" : texto;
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