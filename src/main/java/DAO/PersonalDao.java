package DAO;

import Modelo.Personal;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PersonalDao {

    private static final String SELECT_BASE = "SELECT p.id_personal, p.id_trabajo, " +
            "p.nombre, p.apellido, p.genero, pt.nombre_trabajo," +
            "p.fecha_nacimiento, p.fecha_alta, p.fecha_baja," +
            "p.cualificacion, p.detalles_adicionales " +
            "FROM personal p JOIN puesto_trabajo pt ON p.id_trabajo = pt.id_trabajo ";

    private final Conexion conexion;

    public PersonalDao(Conexion conexion) {
        this.conexion = conexion;
    }

    //R - Read(SELECT) Todos
    public List<Personal> listar() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY p.id_personal";
        List<Personal> lista = new ArrayList<>();
        try(Connection conn = conexion.abrir();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Personal buscarPorId(int idPersonal) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id_personal = ?";
        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPersonal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    //C - Create(INSERT)
    public int insertar(Personal personal) throws SQLException{
        try(Connection conn = conexion.abrir()){
            return insertar(conn, personal);
        }
    }

    public int insertar(Connection conn, Personal personal) throws SQLException {
        validar(personal);
        String sql = "INSERT INTO personal (id_trabajo, nombre, apellido, " +
                "genero, fecha_nacimiento, fecha_alta, " +
                "fecha_baja, cualificacion, detalles_adicionales) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_personal";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarCampos(ps, personal);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");
            }
        }
    }
    // U - Update (abre su propia conexión)
    public int actualizar(Personal personal) throws SQLException {
        try (Connection conn = conexion.abrir()) {
            return actualizar(conn, personal);
        }
    }

    // U - Update dentro de una transacción
    public int actualizar(Connection conn, Personal personal) throws SQLException {
        validar(personal);
        String sql = "UPDATE personal SET id_trabajo = ?, nombre = ?, apellido = ?, " +
                "genero = ?, fecha_nacimiento = ?, fecha_alta = ?, " +
                "fecha_baja = ?, cualificacion = ?, detalles_adicionales = ? " +
                "WHERE id_personal = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarCampos(ps, personal);
            ps.setInt(10, personal.getIdPersonal());
            return ps.executeUpdate();
        }
    }

    // D - Delete. OJO: Procedimiento_Cuerpo tiene ON DELETE CASCADE hacia Cuerpo,
    // así que borrar un cuerpo borra también sus procedimientos registrados.
    public int eliminar(int idCuerpo) throws SQLException {
        String sql = "DELETE FROM personal WHERE id_personal = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCuerpo);
            return ps.executeUpdate();
        }
    }

    // Las 9 columnas editables, en el mismo orden para el INSERT y el UPDATE
    private void asignarCampos(PreparedStatement ps, Personal p) throws SQLException {
        ps.setInt(1, p.getIdTrabajo());
        ps.setString(2, p.getNombre());
        ps.setString(3, p.getApellido());
        ps.setString(4, vacioANull(p.getGenero()));
        ps.setTimestamp(5, aTimestamp(p.getFechaNacimiento()));
        ps.setTimestamp(6, aTimestamp(p.getFechaAlta()));
        ps.setTimestamp(7, aTimestamp(p.getFechaBaja()));
        ps.setString(8, p.getCualificacion());
        ps.setString(9, vacioANull(p.getDetallesAdicionales()));
    }

    private Personal mapear(ResultSet rs) throws SQLException {
        Personal p = new Personal(
                rs.getInt("id_personal"),
                rs.getInt("id_trabajo"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("genero"),
                aLocalDateTime(rs.getTimestamp("fecha_nacimiento")),
                aLocalDateTime(rs.getTimestamp("fecha_alta")),
                aLocalDateTime(rs.getTimestamp("fecha_baja")),
                rs.getString("cualificacion"),
                rs.getString("detalles_adicionales"));
        p.setNombreTrabajo(rs.getString("nombre_trabajo"));
        return p;
    }

    // Refleja las restricciones de la tabla para dar mensajes claros antes de llegar a la BD
    private void validar(Personal p) {
        String nombre = p.getNombre();
        String apellido = p.getApellido();
        String cualificacion = p.getCualificacion();
        if (p.getIdTrabajo() <= 0) {
            throw new IllegalArgumentException("Debe elegir un trabajo para el personal");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del personal no puede ser vacío");
        }
        if (apellido == null || apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido del personal no puede ser vacío");
        }
        if (p.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
        }
        if (p.getFechaAlta() == null) {
            throw new IllegalArgumentException("La fecha de alta es obligatoria");
        }
        if (p.getFechaBaja() != null && p.getFechaBaja().isBefore(p.getFechaAlta())) {
            throw new IllegalArgumentException("La fecha de baja no puede ser anterior a la de alta");
        }
        if (cualificacion == null || cualificacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La cualificacion del personal no puede ser vacío");
        }
        largoMaximo(nombre, 80, "El nombre");
        largoMaximo(apellido, 80, "El apellido");
        largoMaximo(p.getGenero(), 20, "El genero");
        largoMaximo(cualificacion, 150, "La cualificacion");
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
