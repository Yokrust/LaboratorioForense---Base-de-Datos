package com.example.LaboratorioForense;

import DAO.CuerpoDAO;
import Modelo.Cuerpo;
import Modelo.EstadoCuerpo;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class EntregarCuerpoController {

    @FXML private Label lblTitulo;
    @FXML private Label lblResumen;
    @FXML private DatePicker dpEntrega;
    @FXML private TextField txtHoraEntrega;
    @FXML private ComboBox<EstadoCuerpo> cbEstadoFinal;
    @FXML private TextArea txtDetalles;
    @FXML private Label lblRevision;

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter HORA_ESCRITA = DateTimeFormatter.ofPattern("H:mm");
    private Cuerpo cuerpo;
    private CuerpoDAO cuerpoDAO;
    private boolean entregado = false;

    public void iniciar(Cuerpo cuerpo, CuerpoDAO cuerpoDAO, List<EstadoCuerpo> estados) {
        this.cuerpo = cuerpo;
        this.cuerpoDAO = cuerpoDAO;

        lblTitulo.setText("Entregar cuerpo #" + cuerpo.getIdCuerpo());
        String origen = cuerpo.getOrigenCuerpo() == null ? "origen sin registrar" : cuerpo.getOrigenCuerpo();
        lblResumen.setText("Llegó el " + cuerpo.getFechaLlegada().format(FECHA_HORA) + " · " + origen
                + " · Estado actual: " + cuerpo.getNombreEstado());

        LocalDateTime ahora = LocalDateTime.now();
        dpEntrega.setValue(ahora.toLocalDate());
        txtHoraEntrega.setText(ahora.format(HORA));
        cbEstadoFinal.setItems(FXCollections.observableArrayList(estados));
        for (EstadoCuerpo e : estados) {
            if (e.getNombreEstado().equalsIgnoreCase("Entregado")) {
                cbEstadoFinal.setValue(e);
            }
        }
        txtDetalles.setText(cuerpo.getDetallesAdicionales() == null ? "" : cuerpo.getDetallesAdicionales());

        if (cuerpo.isAutopsiaRealizada()) {
            lblRevision.setText("Autopsia registrada: sí.");
            lblRevision.setStyle("-fx-text-fill: #2e7d32;");
        } else {
            lblRevision.setText("Atención: este cuerpo no tiene la autopsia marcada como realizada.");
            lblRevision.setStyle("-fx-text-fill: #9a5b00;");
        }
    }

    public boolean isEntregado() {
        return entregado;
    }

    @FXML
    private void confirmar() {
        try {
            LocalDateTime fechaEntrega = leerFechaEntrega();
            if (fechaEntrega.isBefore(cuerpo.getFechaLlegada())) {
                throw new IllegalArgumentException("La fecha de entrega no puede ser anterior a la llegada ("
                        + cuerpo.getFechaLlegada().format(FECHA_HORA) + ").");
            }
            EstadoCuerpo estadoFinal = cbEstadoFinal.getValue();
            if (estadoFinal == null) {
                throw new IllegalArgumentException("Elige el estado final.");
            }
            if (!cuerpo.isAutopsiaRealizada()
                    && !preguntar("El cuerpo #" + cuerpo.getIdCuerpo() + " no tiene autopsia registrada.",
                    "¿Quieres entregarlo de todos modos?")) {
                return;
            }

            Cuerpo actualizado = new Cuerpo(
                    cuerpo.getIdCuerpo(),
                    estadoFinal.getIdEstado(),
                    cuerpo.isAutopsiaRealizada(),
                    cuerpo.getFechaLlegada(),
                    fechaEntrega,
                    cuerpo.getFechaEstimadaDefuncion(),
                    cuerpo.getGenero(),
                    cuerpo.getPeso(),
                    cuerpo.getAltura(),
                    cuerpo.getDescripcionFisica(),
                    cuerpo.getCausaMuerte(),
                    cuerpo.getOrigenCuerpo(),
                    cuerpo.getDiagnostico(),
                    txtDetalles.getText());
            cuerpoDAO.actualizar(actualizado);
            entregado = true;
            cerrar();
        } catch (IllegalArgumentException e) {
            avisar(Alert.AlertType.WARNING, "Revisa los datos de la entrega", e.getMessage());
        } catch (SQLException e) {
            avisar(Alert.AlertType.ERROR, "No se pudo registrar la entrega", "Error de la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private LocalDateTime leerFechaEntrega() {
        LocalDate dia = dpEntrega.getValue();
        if (dia == null) {
            throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
        }
        String textoHora = txtHoraEntrega.getText().trim();
        if (textoHora.isEmpty()) {
            return dia.atStartOfDay();
        }
        try {
            return dia.atTime(LocalTime.parse(textoHora, HORA_ESCRITA));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La hora de entrega debe tener el formato hh:mm, por ejemplo 16:00.");
        }
    }

    private void cerrar() {
        ((Stage) lblTitulo.getScene().getWindow()).close();
    }

    private boolean preguntar(String encabezado, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(encabezado);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void avisar(Alert.AlertType tipo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle("Entregar cuerpo");
        alerta.setHeaderText(encabezado);
        alerta.showAndWait();
    }
}