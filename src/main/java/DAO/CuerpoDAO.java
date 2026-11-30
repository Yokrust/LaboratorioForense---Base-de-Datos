package DAO;
import Modelo.Cuerpo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CuerpoDAO {
    private static final BigDecimal PESO_MAX = new BigDecimal("999.99");
    private static final BigDecimal ALTURA_MAX = new BigDecimal("99.99");

    private static final String SELECT_BASE = "SELECT c.id_cuerpo, c.id_estado, e.nombre_estado, c.autopsia_realizada, " +
            "c.fecha_llegada, c.fecha_dimision, c.fecha_estimada_defuncion, c.genero, " +
            "c.peso, c.altura, c.descripcion_fisica, c.causa_muerte, c.origen_cuerpo, " +
            "c.diagnostico, c.detalles_adicionales " +
            "FROM cuerpo c JOIN estado_cuerpo e ON e.id_estado = c.id_estado ";

    private final Conexion conexion;

    public CuerpoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    //R - Read(SELECT) Todos
    public List<Cuerpo> listar() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY c.id_cuerpo";
        List<Cuerpo> lista = new ArrayList<>();
        try(Connection conn = conexion.abrir();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Cuerpo buscarPorId(int idCuerpo) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.id_cuerpo = ?";
        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCuerpo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    //C - Create(INSERT)
    public int insertar(Cuerpo cuerpo) throws SQLException{
        try(Connection conn = conexion.abrir()){
            return insertar(conn, cuerpo);
        }
    }

    public int insertar(Connection conn, Cuerpo cuerpo) throws SQLException {
        validar(cuerpo);
        String sql = "INSERT INTO cuerpo (id_estado, autopsia_realizada, fecha_llegada, " +
                "fecha_dimision, fecha_estimada_defuncion, genero, peso, altura, " +
                "descripcion_fisica, causa_muerte, origen_cuerpo, diagnostico, " +
                "detalles_adicionales) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_cuerpo";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarCampos(ps, cuerpo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");
            }
        }
    }
    // U - Update (abre su propia conexión)
    public int actualizar(Cuerpo cuerpo) throws SQLException {
        try (Connection conn = conexion.abrir()) {
            return actualizar(conn, cuerpo);
        }
    }

    // U - Update dentro de una transacción
    public int actualizar(Connection conn, Cuerpo cuerpo) throws SQLException {
        validar(cuerpo);
        String sql = "UPDATE cuerpo SET id_estado = ?, autopsia_realizada = ?, " +
                "fecha_llegada = ?, fecha_dimision = ?, fecha_estimada_defuncion = ?, " +
                "genero = ?, peso = ?, altura = ?, descripcion_fisica = ?, " +
                "causa_muerte = ?, origen_cuerpo = ?, diagnostico = ?, " +
                "detalles_adicionales = ? " +
                "WHERE id_cuerpo = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarCampos(ps, cuerpo);
            ps.setInt(14, cuerpo.getIdCuerpo());
            return ps.executeUpdate();
        }
    }

    // D - Delete. OJO: Procedimiento_Cuerpo tiene ON DELETE CASCADE hacia Cuerpo,
    // así que borrar un cuerpo borra también sus procedimientos registrados.
    public int eliminar(int idCuerpo) throws SQLException {
        String sql = "DELETE FROM cuerpo WHERE id_cuerpo = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCuerpo);
            return ps.executeUpdate();
        }
    }

    // Las 13 columnas editables, en el mismo orden para el INSERT y el UPDATE
    private void asignarCampos(PreparedStatement ps, Cuerpo c) throws SQLException {
        ps.setInt(1, c.getIdEstado());
        ps.setBoolean(2, c.isAutopsiaRealizada());
        ps.setTimestamp(3, aTimestamp(c.getFechaLlegada()));
        ps.setTimestamp(4, aTimestamp(c.getFechaDimision()));
        ps.setTimestamp(5, aTimestamp(c.getFechaEstimadaDefuncion()));
        ps.setString(6, vacioANull(c.getGenero()));
        ps.setBigDecimal(7, c.getPeso());
        ps.setBigDecimal(8, c.getAltura());
        ps.setString(9, vacioANull(c.getDescripcionFisica()));
        ps.setString(10, vacioANull(c.getCausaMuerte()));
        ps.setString(11, vacioANull(c.getOrigenCuerpo()));
        ps.setString(12, vacioANull(c.getDiagnostico()));
        ps.setString(13, vacioANull(c.getDetallesAdicionales()));
    }

    private Cuerpo mapear(ResultSet rs) throws SQLException {
        Cuerpo c = new Cuerpo(
                rs.getInt("id_cuerpo"),
                rs.getInt("id_estado"),
                rs.getBoolean("autopsia_realizada"),
                aLocalDateTime(rs.getTimestamp("fecha_llegada")),
                aLocalDateTime(rs.getTimestamp("fecha_dimision")),
                aLocalDateTime(rs.getTimestamp("fecha_estimada_defuncion")),
                rs.getString("genero"),
                rs.getBigDecimal("peso"),
                rs.getBigDecimal("altura"),
                rs.getString("descripcion_fisica"),
                rs.getString("causa_muerte"),
                rs.getString("origen_cuerpo"),
                rs.getString("diagnostico"),
                rs.getString("detalles_adicionales"));
        c.setNombreEstado(rs.getString("nombre_estado"));
        return c;
    }

    // Refleja las restricciones de la tabla para dar mensajes claros antes de llegar a la BD
    private void validar(Cuerpo c) {
        if (c.getIdEstado() <= 0) {
            throw new IllegalArgumentException("Debe elegir un estado para el cuerpo");
        }
        if (c.getFechaLlegada() == null) {
            throw new IllegalArgumentException("La fecha de llegada es obligatoria");
        }
        if (c.getFechaDimision() != null && c.getFechaDimision().isBefore(c.getFechaLlegada())) {
            throw new IllegalArgumentException("La fecha de dimisión no puede ser anterior a la de llegada");
        }
        if (c.getPeso() != null
                && (c.getPeso().signum() <= 0 || c.getPeso().compareTo(PESO_MAX) > 0)) {
            throw new IllegalArgumentException("El peso debe ser mayor que 0 y no pasar de 999.99 kg");
        }
        if (c.getAltura() != null
                && (c.getAltura().signum() <= 0 || c.getAltura().compareTo(ALTURA_MAX) > 0)) {
            throw new IllegalArgumentException("La altura debe ser mayor que 0 y no pasar de 99.99 m");
        }
        largoMaximo(c.getGenero(), 20, "El género");
        largoMaximo(c.getCausaMuerte(), 150, "La causa de muerte");
        largoMaximo(c.getOrigenCuerpo(), 150, "El origen del cuerpo");
    }

    private void largoMaximo(String texto, int max, String campo) {
        if (texto != null && texto.trim().length() > max) {
            throw new IllegalArgumentException(campo + " no puede pasar de " + max + " caracteres");
        }
    }

    // Las columnas opcionales guardan NULL, no ""
    private String vacioANull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }

    private Timestamp aTimestamp(LocalDateTime fecha) {
        return fecha == null ? null : Timestamp.valueOf(fecha);
    }

    private LocalDateTime aLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}
