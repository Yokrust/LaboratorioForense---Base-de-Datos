package com.example.LaboratorioForense;

import DAO.Conexion;
import DAO.CuerpoDAO;
import DAO.EstadoCuerpoDAO;
import Modelo.Cuerpo;
import Modelo.EstadoCuerpo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CuerposController {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<EstadoCuerpo> cbFiltroEstado;

    @FXML private TableView<Cuerpo> tablaCuerpos;
    @FXML private TableColumn<Cuerpo, String> colId;
    @FXML private TableColumn<Cuerpo, String> colEstado;
    @FXML private TableColumn<Cuerpo, String> colLlegada;
    @FXML private TableColumn<Cuerpo, String> colGenero;
    @FXML private TableColumn<Cuerpo, String> colCausa;
    @FXML private TableColumn<Cuerpo, String> colOrigen;
    @FXML private TableColumn<Cuerpo, String> colAutopsia;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<EstadoCuerpo> cbEstado;
    @FXML private DatePicker dpLlegada;
    @FXML private TextField txtHoraLlegada;
    @FXML private DatePicker dpDefuncion;
    @FXML private TextField txtHoraDefuncion;
    @FXML private DatePicker dpDimision;
    @FXML private TextField txtHoraDimision;
    @FXML private CheckBox chkAutopsia;
    @FXML private ComboBox<String> cbGenero;
    @FXML private TextField txtPeso;
    @FXML private TextField txtAltura;
    @FXML private TextField txtCausa;
    @FXML private TextField txtOrigen;
    @FXML private TextArea txtDescripcion;
    @FXML private TextArea txtDiagnostico;
    @FXML private TextArea txtDetalles;

    @FXML private Label lblEstado;

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private CuerpoDAO cuerpoDAO;
    private EstadoCuerpoDAO estadoDAO;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdCuerpo())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEstado()));
        colLlegada.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaLlegada().format(FECHA_HORA)));
        colGenero.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGenero()));
        colCausa.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCausaMuerte()));
        colOrigen.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrigenCuerpo()));
        colAutopsia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAutopsiaRealizada() ? "Sí" : "No"));

        cbGenero.setItems(FXCollections.observableArrayList("Masculino", "Femenino", "No especificado"));

        tablaCuerpos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrar(actual);
            }
        });
    }

    public void setConexion(Conexion conexion) {
        cuerpoDAO = new CuerpoDAO(conexion);
        estadoDAO = new EstadoCuerpoDAO(conexion);
        cargarEstados();
        cargarTabla();
    }

    private void cargarEstados() {
        try {
            List<EstadoCuerpo> estados = estadoDAO.listar();
            cbEstado.setItems(FXCollections.observableArrayList(estados));
            cbFiltroEstado.setItems(FXCollections.observableArrayList(estados));
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los estados: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            List<Cuerpo> cuerpos = cuerpoDAO.listar();
            tablaCuerpos.setItems(FXCollections.observableArrayList(cuerpos));
            lblEstado.setText(cuerpos.size() + " cuerpos. Selecciona una fila para editarla.");
        } catch (SQLException e) {
            lblEstado.setText("No se pudo cargar la tabla: " + e.getMessage());
        }
    }

    private void mostrar(Cuerpo c) {
        lblTitulo.setText("Cuerpo #" + c.getIdCuerpo());
        for (EstadoCuerpo e : cbEstado.getItems()) {
            if (e.getIdEstado() == c.getIdEstado()) {
                cbEstado.setValue(e);
            }
        }
        ponerFecha(dpLlegada, txtHoraLlegada, c.getFechaLlegada());
        ponerFecha(dpDefuncion, txtHoraDefuncion, c.getFechaEstimadaDefuncion());
        ponerFecha(dpDimision, txtHoraDimision, c.getFechaDimision());
        chkAutopsia.setSelected(c.isAutopsiaRealizada());
        cbGenero.setValue(c.getGenero());
        txtPeso.setText(texto(c.getPeso()));
        txtAltura.setText(texto(c.getAltura()));
        txtCausa.setText(texto(c.getCausaMuerte()));
        txtOrigen.setText(texto(c.getOrigenCuerpo()));
        txtDescripcion.setText(texto(c.getDescripcionFisica()));
        txtDiagnostico.setText(texto(c.getDiagnostico()));
        txtDetalles.setText(texto(c.getDetallesAdicionales()));
    }

    private void ponerFecha(DatePicker fecha, TextField hora, LocalDateTime valor) {
        fecha.setValue(valor == null ? null : valor.toLocalDate());
        hora.setText(valor == null ? "" : valor.toLocalTime().format(HORA));
    }

    private String texto(Object valor) {
        if (valor == null) return "";
        if (valor instanceof BigDecimal numero) return numero.toPlainString();
        return valor.toString();
    }

    @FXML
    private void limpiar() {
        tablaCuerpos.getSelectionModel().clearSelection();
        lblTitulo.setText("Nuevo cuerpo");
        cbEstado.setValue(null);
        cbGenero.setValue(null);
        for (DatePicker dp : List.of(dpLlegada, dpDefuncion, dpDimision)) dp.setValue(null);
        for (TextField tf : List.of(txtHoraLlegada, txtHoraDefuncion, txtHoraDimision, txtPeso, txtAltura, txtCausa, txtOrigen)) tf.clear();
        for (TextArea ta : List.of(txtDescripcion, txtDiagnostico, txtDetalles)) ta.clear();
        chkAutopsia.setSelected(false);
    }

    @FXML
    private void nuevo() {
        limpiar();
        cbEstado.requestFocus();
    }

    @FXML
    private void buscar() {
    }

    @FXML
    private void guardar() {
    }

    @FXML
    private void eliminar() {
    }

    @FXML
    private void entregar() {
    }
}