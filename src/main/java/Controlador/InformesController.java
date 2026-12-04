package Controlador;

import DAO.Conexion;
import DAO.EstadoCuerpoDAO;
import Modelo.EstadoCuerpo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleGroup;
import javafx.stage.FileChooser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InformesController {

    private static final String TODOS = "Todos";
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private ToggleGroup tgInforme;
    @FXML private RadioButton rbCuerpos;
    @FXML private RadioButton rbPersonal;
    @FXML private RadioButton rbEquipo;

    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private ComboBox<String> cbEstado;

    @FXML private Label lblTituloInforme;
    @FXML private TableView<String[]> tablaInforme;
    @FXML private TableColumn<String[], String> colInforme1;
    @FXML private TableColumn<String[], String> colInforme2;
    @FXML private TableColumn<String[], String> colInforme3;
    @FXML private TableColumn<String[], String> colInforme4;
    @FXML private Label lblResumen;

    private Conexion conexion;
    private EstadoCuerpoDAO estadoCuerpoDAO;
    private final ObservableList<String[]> filas = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colInforme1.setCellValueFactory(c -> new SimpleStringProperty(valorColumna(c.getValue(), 0)));
        colInforme2.setCellValueFactory(c -> new SimpleStringProperty(valorColumna(c.getValue(), 1)));
        colInforme3.setCellValueFactory(c -> new SimpleStringProperty(valorColumna(c.getValue(), 2)));
        colInforme4.setCellValueFactory(c -> new SimpleStringProperty(valorColumna(c.getValue(), 3)));
        tablaInforme.setItems(filas);

        tgInforme.selectedToggleProperty().addListener((obs, anterior, actual) -> {
            actualizarEncabezadosYFiltros();
            if (conexion != null) {
                verDatos();
            }
        });

        actualizarEncabezadosYFiltros();
    }

    public void setConexion(Conexion conexion) {
        this.conexion = conexion;
        this.estadoCuerpoDAO = new EstadoCuerpoDAO(conexion);
        actualizarEncabezadosYFiltros();
        verDatos();
    }

    private void actualizarEncabezadosYFiltros() {
        if (rbCuerpos.isSelected()) {
            lblTituloInforme.setText("Vista previa: Cuerpos por estado");
            colInforme1.setText("Estado");
            colInforme2.setText("Cuerpos");
            colInforme3.setText("% del total");
            colInforme4.setText("Con autopsia");

            dpDesde.setDisable(false);
            dpHasta.setDisable(false);
            cbEstado.setDisable(false);
            cargarEstadosCuerpoEnCombo();
        } else if (rbPersonal.isSelected()) {
            lblTituloInforme.setText("Vista previa: Personal por puesto");
            colInforme1.setText("Puesto");
            colInforme2.setText("Activos");
            colInforme3.setText("De baja");
            colInforme4.setText("Total");

            dpDesde.setDisable(false);
            dpHasta.setDisable(false);
            cbEstado.getItems().setAll(TODOS);
            cbEstado.setValue(TODOS);
            cbEstado.setDisable(true);
        } else {
            lblTituloInforme.setText("Vista previa: Inventario de equipo");
            colInforme1.setText("Equipo");
            colInforme2.setText("Estado");
            colInforme3.setText("Disponible");
            colInforme4.setText("Usado en (procedimientos)");

            dpDesde.setDisable(true);
            dpHasta.setDisable(true);
            cbEstado.setDisable(false);
            cbEstado.getItems().setAll(TODOS, "Disponible", "En mantenimiento", "Fuera de servicio");
            cbEstado.setValue(TODOS);
        }
    }

    private void cargarEstadosCuerpoEnCombo() {
        cbEstado.getItems().setAll(TODOS);
        if (estadoCuerpoDAO != null) {
            try {
                for (EstadoCuerpo est : estadoCuerpoDAO.listar()) {
                    cbEstado.getItems().add(est.getNombreEstado());
                }
            } catch (SQLException ignored) {
                // Si falla la carga, se conserva "Todos"
            }
        }
        cbEstado.setValue(TODOS);
    }

    @FXML
    private void verDatos() {
        if (conexion == null) return;

        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Rango de fechas inválido",
                    "La fecha \"Hasta\" no puede ser anterior a \"Desde\".");
            return;
        }

        try {
            if (rbCuerpos.isSelected()) {
                cargarInformeCuerpos(desde, hasta, cbEstado.getValue());
            } else if (rbPersonal.isSelected()) {
                cargarInformePersonal(desde, hasta);
            } else {
                cargarInformeEquipo(cbEstado.getValue());
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de consulta",
                    "No se pudo generar el informe: " + e.getMessage());
        }
    }

    private void cargarInformeCuerpos(LocalDate desde, LocalDate hasta, String estadoFiltro) throws SQLException {
        String filtroEstado = (estadoFiltro == null || TODOS.equals(estadoFiltro)) ? null : estadoFiltro;
        Timestamp tsDesde = desde == null ? null : Timestamp.valueOf(desde.atStartOfDay());
        Timestamp tsHasta = hasta == null ? null : Timestamp.valueOf(hasta.atTime(LocalTime.MAX));

        String sql = "SELECT e.nombre_estado, " +
                "COUNT(c.id_cuerpo) AS total_cuerpos, " +
                "COALESCE(SUM(CASE WHEN c.autopsia_realizada THEN 1 ELSE 0 END), 0) AS con_autopsia " +
                "FROM estado_cuerpo e " +
                "LEFT JOIN cuerpo c ON c.id_estado = e.id_estado " +
                "  AND (?::timestamp IS NULL OR c.fecha_llegada >= ?) " +
                "  AND (?::timestamp IS NULL OR c.fecha_llegada <= ?) " +
                "WHERE (?::varchar IS NULL OR e.nombre_estado = ?) " +
                "GROUP BY e.id_estado, e.nombre_estado " +
                "ORDER BY e.id_estado";

        List<String> nombres = new ArrayList<>();
        List<Integer> totales = new ArrayList<>();
        List<Integer> autopsias = new ArrayList<>();
        int granTotal = 0;
        int totalAutopsias = 0;

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarTimestamp(ps, 1, tsDesde);
            asignarTimestamp(ps, 2, tsDesde);
            asignarTimestamp(ps, 3, tsHasta);
            asignarTimestamp(ps, 4, tsHasta);
            asignarVarchar(ps, 5, filtroEstado);
            asignarVarchar(ps, 6, filtroEstado);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nombre = rs.getString("nombre_estado");
                    int total = rs.getInt("total_cuerpos");
                    int autopsia = rs.getInt("con_autopsia");
                    nombres.add(nombre);
                    totales.add(total);
                    autopsias.add(autopsia);
                    granTotal += total;
                    totalAutopsias += autopsia;
                }
            }
        }

        filas.clear();
        for (int i = 0; i < nombres.size(); i++) {
            int cant = totales.get(i);
            double pct = granTotal == 0 ? 0.0 : (cant * 100.0) / granTotal;
            filas.add(new String[]{
                    nombres.get(i),
                    String.valueOf(cant),
                    String.format("%.1f%%", pct),
                    String.valueOf(autopsias.get(i))
            });
        }
        lblResumen.setText("Total de cuerpos: " + granTotal + "  |  Con autopsia: " + totalAutopsias);
    }

    private void cargarInformePersonal(LocalDate desde, LocalDate hasta) throws SQLException {
        Date dDesde = desde == null ? null : Date.valueOf(desde);
        Date dHasta = hasta == null ? null : Date.valueOf(hasta);

        String sql = "SELECT pt.nombre_trabajo, " +
                "COUNT(CASE WHEN p.id_personal IS NOT NULL AND p.fecha_baja IS NULL THEN 1 END) AS activos, " +
                "COUNT(CASE WHEN p.id_personal IS NOT NULL AND p.fecha_baja IS NOT NULL THEN 1 END) AS bajas, " +
                "COUNT(p.id_personal) AS total " +
                "FROM puesto_trabajo pt " +
                "LEFT JOIN personal p ON p.id_trabajo = pt.id_trabajo " +
                "  AND (?::date IS NULL OR p.fecha_alta >= ?) " +
                "  AND (?::date IS NULL OR p.fecha_alta <= ?) " +
                "GROUP BY pt.id_trabajo, pt.nombre_trabajo " +
                "ORDER BY pt.id_trabajo";

        filas.clear();
        int totalActivos = 0;
        int totalBajas = 0;
        int granTotal = 0;

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarDate(ps, 1, dDesde);
            asignarDate(ps, 2, dDesde);
            asignarDate(ps, 3, dHasta);
            asignarDate(ps, 4, dHasta);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int activos = rs.getInt("activos");
                    int bajas = rs.getInt("bajas");
                    int total = rs.getInt("total");
                    totalActivos += activos;
                    totalBajas += bajas;
                    granTotal += total;

                    filas.add(new String[]{
                            rs.getString("nombre_trabajo"),
                            String.valueOf(activos),
                            String.valueOf(bajas),
                            String.valueOf(total)
                    });
                }
            }
        }
        lblResumen.setText("Total de personal: " + granTotal + "  |  Activos: " + totalActivos + "  |  De baja: " + totalBajas);
    }

    private void cargarInformeEquipo(String estadoFiltro) throws SQLException {
        String filtroEstado = (estadoFiltro == null || TODOS.equals(estadoFiltro)) ? null : estadoFiltro;

        String sql = "SELECT eq.detalles, eq.estado, eq.cantidad_disponible, " +
                "COUNT(pe.id_procedimiento) AS procedimientos " +
                "FROM equipo eq " +
                "LEFT JOIN procedimiento_equipo pe ON pe.id_equipo = eq.id_equipo " +
                "WHERE (?::varchar IS NULL OR eq.estado = ?) " +
                "GROUP BY eq.id_equipo, eq.detalles, eq.estado, eq.cantidad_disponible " +
                "ORDER BY eq.id_equipo";

        filas.clear();
        int totalRegistros = 0;
        int totalUnidades = 0;

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarVarchar(ps, 1, filtroEstado);
            asignarVarchar(ps, 2, filtroEstado);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int unidades = rs.getInt("cantidad_disponible");
                    int procs = rs.getInt("procedimientos");
                    totalRegistros++;
                    totalUnidades += unidades;

                    filas.add(new String[]{
                            rs.getString("detalles"),
                            rs.getString("estado"),
                            String.valueOf(unidades),
                            String.valueOf(procs)
                    });
                }
            }
        }
        lblResumen.setText("Equipos listados: " + totalRegistros + "  |  Unidades disponibles: " + totalUnidades);
    }

    @FXML
    private void exportarPdf() {
        if (filas.isEmpty()) {
            verDatos();
        }
        if (filas.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin datos", "No hay filas para exportar al PDF.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar informe en PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo PDF (*.pdf)", "*.pdf"));
        chooser.setInitialFileName(nombreArchivoSugerido());

        File archivo = chooser.showSaveDialog(tablaInforme.getScene().getWindow());
        if (archivo == null) return;

        try {
            byte[] pdfBytes = construirPdf();
            Files.write(archivo.toPath(), pdfBytes);
            mostrarAlerta(Alert.AlertType.INFORMATION, "PDF exportado",
                    "Informe guardado correctamente en:\n" + archivo.getAbsolutePath());
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al exportar",
                    "No se pudo escribir el archivo PDF: " + e.getMessage());
        }
    }

    private String nombreArchivoSugerido() {
        if (rbCuerpos.isSelected()) return "informe_cuerpos_por_estado.pdf";
        if (rbPersonal.isSelected()) return "informe_personal_por_puesto.pdf";
        return "informe_inventario_equipo.pdf";
    }

    private byte[] construirPdf() {
        String titulo = lblTituloInforme.getText().replace("Vista previa: ", "");
        String subtitulo = "Generado: " + LocalDateTime.now().format(FECHA_HORA)
                + "   |   Estado: " + (cbEstado.isDisable() ? "N/A" : cbEstado.getValue());

        String[] headers = {
                colInforme1.getText(),
                colInforme2.getText(),
                colInforme3.getText(),
                colInforme4.getText()
        };

        int[] colX = {45, 290, 385, 470};
        List<String> paginasContenido = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        int y = 780;
        sb.append("BT /F2 15 Tf 45 ").append(y).append(" Td (")
                .append(escaparPdf("Laboratorio Forense - " + titulo)).append(") Tj ET\n");
        y -= 20;
        sb.append("BT /F1 9 Tf 45 ").append(y).append(" Td (")
                .append(escaparPdf(subtitulo)).append(") Tj ET\n");
        y -= 18;
        sb.append("0.7 w 45 ").append(y).append(" m 550 ").append(y).append(" l S\n");
        y -= 18;

        for (int i = 0; i < 4; i++) {
            sb.append("BT /F2 10 Tf ").append(colX[i]).append(" ").append(y).append(" Td (")
                    .append(escaparPdf(recortar(headers[i], i == 0 ? 40 : 18))).append(") Tj ET\n");
        }
        y -= 8;
        sb.append("0.4 w 45 ").append(y).append(" m 550 ").append(y).append(" l S\n");
        y -= 16;

        for (String[] fila : filas) {
            if (y < 70) {
                paginasContenido.add(sb.toString());
                sb.setLength(0);
                y = 780;
                for (int i = 0; i < 4; i++) {
                    sb.append("BT /F2 10 Tf ").append(colX[i]).append(" ").append(y).append(" Td (")
                            .append(escaparPdf(recortar(headers[i], i == 0 ? 40 : 18))).append(") Tj ET\n");
                }
                y -= 18;
            }
            for (int i = 0; i < 4; i++) {
                String texto = recortar(valorColumna(fila, i), i == 0 ? 42 : 18);
                sb.append("BT /F1 10 Tf ").append(colX[i]).append(" ").append(y).append(" Td (")
                        .append(escaparPdf(texto)).append(") Tj ET\n");
            }
            y -= 16;
        }

        y -= 8;
        sb.append("0.7 w 45 ").append(y).append(" m 550 ").append(y).append(" l S\n");
        y -= 18;
        sb.append("BT /F2 10 Tf 45 ").append(y).append(" Td (")
                .append(escaparPdf(lblResumen.getText())).append(") Tj ET\n");
        paginasContenido.add(sb.toString());

        return ensamblarDocumentoPdf(paginasContenido);
    }

    private byte[] ensamblarDocumentoPdf(List<String> paginasContenido) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        escribirAscii(out, "%PDF-1.4\n");

        int numPaginas = paginasContenido.size();
        // Objetos: 1=Catalog, 2=Pages, 3=Font F1, 4=Font F2, luego pares (Page, Content)
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < numPaginas; i++) {
            int pageObjId = 5 + i * 2;
            kids.append(pageObjId).append(" 0 R ");
        }

        offsets.add(out.size());
        escribirAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(out.size());
        escribirAscii(out, "2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + numPaginas + " >>\nendobj\n");

        offsets.add(out.size());
        escribirAscii(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        offsets.add(out.size());
        escribirAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        for (int i = 0; i < numPaginas; i++) {
            int pageObjId = 5 + i * 2;
            int contentObjId = pageObjId + 1;
            byte[] streamBytes = paginasContenido.get(i).getBytes(StandardCharsets.ISO_8859_1);

            offsets.add(out.size());
            escribirAscii(out, pageObjId + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentObjId + " 0 R >>\nendobj\n");

            offsets.add(out.size());
            escribirAscii(out, contentObjId + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
            out.writeBytes(streamBytes);
            escribirAscii(out, "\nendstream\nendobj\n");
        }

        int xrefOffset = out.size();
        int totalObjs = offsets.size() + 1;
        escribirAscii(out, "xref\n0 " + totalObjs + "\n");
        escribirAscii(out, "0000000000 65535 f \n");
        for (int off : offsets) {
            escribirAscii(out, String.format("%010d 00000 n \n", off));
        }
        escribirAscii(out, "trailer\n<< /Size " + totalObjs + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF");

        return out.toByteArray();
    }

    private void escribirAscii(ByteArrayOutputStream out, String texto) {
        out.writeBytes(texto.getBytes(StandardCharsets.ISO_8859_1));
    }

    private String escaparPdf(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private String recortar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() <= max ? texto : texto.substring(0, max - 3) + "...";
    }

    private String valorColumna(String[] fila, int idx) {
        return (fila != null && idx < fila.length && fila[idx] != null) ? fila[idx] : "";
    }

    private void asignarTimestamp(PreparedStatement ps, int idx, Timestamp valor) throws SQLException {
        if (valor == null) ps.setNull(idx, Types.TIMESTAMP);
        else ps.setTimestamp(idx, valor);
    }

    private void asignarDate(PreparedStatement ps, int idx, Date valor) throws SQLException {
        if (valor == null) ps.setNull(idx, Types.DATE);
        else ps.setDate(idx, valor);
    }

    private void asignarVarchar(PreparedStatement ps, int idx, String valor) throws SQLException {
        if (valor == null) ps.setNull(idx, Types.VARCHAR);
        else ps.setString(idx, valor);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        if (tablaInforme.getScene() != null) {
            alerta.initOwner(tablaInforme.getScene().getWindow());
        }
        alerta.showAndWait();
    }
}