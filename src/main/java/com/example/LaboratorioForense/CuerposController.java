package com.example.LaboratorioForense;

import DAO.Conexion;
import DAO.CuerpoDAO;
import DAO.EstadoCuerpoDAO;
import Modelo.Cuerpo;
import Modelo.EstadoCuerpo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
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
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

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
    private static final DateTimeFormatter HORA_ESCRITA = DateTimeFormatter.ofPattern("H:mm");

    private CuerpoDAO cuerpoDAO;
    private EstadoCuerpoDAO estadoDAO;
    private final ObservableList<Cuerpo> todos = FXCollections.observableArrayList();
    private final FilteredList<Cuerpo> filtrados = new FilteredList<>(todos, c -> true);
    private static final EstadoCuerpo TODOS = new EstadoCuerpo(0, "Todos los estados", null);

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
        SortedList<Cuerpo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaCuerpos.comparatorProperty());
        tablaCuerpos.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroEstado.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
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
            cbFiltroEstado.getItems().setAll(TODOS);
            cbFiltroEstado.getItems().addAll(estados);
            cbFiltroEstado.setValue(TODOS);
        } catch (SQLException e) {
            lblEstado.setText("No se pudieron cargar los estados: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            todos.setAll(cuerpoDAO.listar());
            aplicarFiltro();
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
        aplicarFiltro();
    }

    @FXML
    private void guardar() {
        Cuerpo seleccionado = tablaCuerpos.getSelectionModel().getSelectedItem();
        try {
            Cuerpo cuerpo = leerFormulario(seleccionado == null ? 0 : seleccionado.getIdCuerpo());
            int id;
            if (seleccionado == null) {
                id = cuerpoDAO.insertar(cuerpo);
            } else {
                cuerpoDAO.actualizar(cuerpo);
                id = cuerpo.getIdCuerpo();
            }
            cargarTabla();
            seleccionarPorId(id);
            lblEstado.setText("Cuerpo #" + id + " guardado.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Revisa el formulario", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo guardar", mensajeError(e));
        }
    }

    @FXML
    private void eliminar() {
        Cuerpo seleccionado = tablaCuerpos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminar", "Primero selecciona un cuerpo en la tabla.");
            return;
        }
        int id = seleccionado.getIdCuerpo();
        if (!confirmar("¿Eliminar el cuerpo #" + id + "?",
                "Esta acción no se puede deshacer. También se borrarán sus procedimientos registrados.")) {
            return;
        }
        try {
            int filas = cuerpoDAO.eliminar(id);
            cargarTabla();
            limpiar();
            lblEstado.setText(filas == 1 ? "Cuerpo #" + id + " eliminado." : "El cuerpo #" + id + " ya no existía.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", mensajeError(e));
        }
    }

    @FXML
    private void entregar() {
        Cuerpo seleccionado = tablaCuerpos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Entregar cuerpo", "Primero selecciona un cuerpo en la tabla.");
            return;
        }
        int id = seleccionado.getIdCuerpo();
        if (seleccionado.getFechaDimision() != null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Entregar cuerpo",
                    "El cuerpo #" + id + " ya se entregó el " + seleccionado.getFechaDimision().format(FECHA_HORA) + ".");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(CuerposController.class.getResource("entregar-cuerpo.fxml"));
            Parent raiz = loader.load();
            EntregarCuerpoController dialogo = loader.getController();
            dialogo.iniciar(seleccionado, cuerpoDAO, cbEstado.getItems());

            Stage ventana = new Stage();
            ventana.setTitle("Entregar cuerpo");
            ventana.initOwner(tablaCuerpos.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setResizable(false);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (dialogo.isEntregado()) {
                cargarTabla();
                seleccionarPorId(id);
                lblEstado.setText("Cuerpo #" + id + " entregado.");
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Entregar cuerpo", "No se pudo abrir la ventana: " + e.getMessage());
        }
    }

    //Metodos auxiliares

    private Cuerpo leerFormulario(int id) {
        EstadoCuerpo estado = cbEstado.getValue();
        if (estado == null) {
            throw new IllegalArgumentException("Elige el estado del cuerpo.");
        }
        LocalDateTime llegada = leerFechaHora(dpLlegada, txtHoraLlegada, "llegada");
        if (llegada == null) {
            throw new IllegalArgumentException("La fecha de llegada es obligatoria.");
        }
        return new Cuerpo(
                id,
                estado.getIdEstado(),
                chkAutopsia.isSelected(),
                llegada,
                leerFechaHora(dpDimision, txtHoraDimision, "dimisión"),
                leerFechaHora(dpDefuncion, txtHoraDefuncion, "defunción"),
                cbGenero.getValue(),
                leerDecimal(txtPeso, "El peso"),
                leerDecimal(txtAltura, "La altura"),
                txtDescripcion.getText(),
                txtCausa.getText(),
                txtOrigen.getText(),
                txtDiagnostico.getText(),
                txtDetalles.getText());
    }

    private LocalDateTime leerFechaHora(DatePicker fecha, TextField hora, String campo) {
        LocalDate dia = fecha.getValue();
        String textoHora = hora.getText().trim();
        if (dia == null) {
            if (!textoHora.isEmpty()) {
                throw new IllegalArgumentException("Escribiste la hora de " + campo + " pero falta la fecha.");
            }
            return null;
        }
        if (textoHora.isEmpty()) {
            return dia.atStartOfDay();
        }
        try {
            return dia.atTime(LocalTime.parse(textoHora, HORA_ESCRITA));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La hora de " + campo + " debe tener el formato hh:mm, por ejemplo 14:05.");
        }
    }

    // Convierte el texto a BigDecimal. Vacío = null
    private BigDecimal leerDecimal(TextField campo, String nombre) {
        String texto = campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número, por ejemplo 72.5.");
        }
    }

    private void seleccionarPorId(int id) {
        if (!seleccionar(id)) {
            txtBuscar.clear();
            cbFiltroEstado.setValue(TODOS);
            seleccionar(id);
        }
    }

    private boolean seleccionar(int id) {
        for (Cuerpo c : tablaCuerpos.getItems()) {
            if (c.getIdCuerpo() == id) {
                tablaCuerpos.getSelectionModel().select(c);
                tablaCuerpos.scrollTo(c);
                return true;
            }
        }
        return false;
    }

    //Mensajes

    private boolean confirmar(String encabezado, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(encabezado);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle("Cuerpos");
        alerta.setHeaderText(encabezado);
        alerta.showAndWait();
    }

    // Traduce los códigos de PostgreSQL a un mensaje mas claro
    private String mensajeError(SQLException e) {
        String codigo = e.getSQLState() == null ? "" : e.getSQLState();
        return switch (codigo) {
            case "23503" -> "El estado elegido ya no existe. Vuelve a abrir la pestaña e inténtalo de nuevo.";
            case "23514" -> "Algún valor no cumple las reglas de la tabla: el peso y la altura deben ser mayores que 0.";
            case "22003" -> "Un número es demasiado grande para la columna.";
            case "08001", "08006" -> "Se perdió la conexión con la base de datos.";
            default -> "Error de la base de datos: " + e.getMessage();
        };
    }

    //metodos auxiliares para buscar
    private void aplicarFiltro() {
        String texto = normalizar(txtBuscar.getText());
        EstadoCuerpo estado = cbFiltroEstado.getValue();
        int idEstado = estado == null ? 0 : estado.getIdEstado();

        Cuerpo antes = tablaCuerpos.getSelectionModel().getSelectedItem();
        filtrados.setPredicate(c -> (idEstado == 0 || c.getIdEstado() == idEstado) && coincide(c, texto));
        if (antes != null && !filtrados.contains(antes)) {
            limpiar(); // la fila que se estaba editando quedo oculta
        }

        if (filtrados.size() == todos.size()) {
            lblEstado.setText(todos.size() + " cuerpos. Selecciona una fila para editarla.");
        } else {
            lblEstado.setText("Mostrando " + filtrados.size() + " de " + todos.size() + " cuerpos.");
        }
    }

    private boolean coincide(Cuerpo c, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        return String.valueOf(c.getIdCuerpo()).equals(texto)
                || normalizar(c.getCausaMuerte()).contains(texto)
                || normalizar(c.getOrigenCuerpo()).contains(texto);
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase();
    }
}