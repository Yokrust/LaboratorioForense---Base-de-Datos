package DAO;

import Modelo.PuestoTrabajo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PuestoTrabajoDAO {
    private final Conexion conexion;
    public PuestoTrabajoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    // R - Read(SELECT)
    public List<PuestoTrabajo> listar() throws SQLException {
        String sql = "SELECT id_trabajo, nombre_trabajo, descripcion_trabajo " +
                "FROM puesto_trabajo ORDER BY id_trabajo";
        List<PuestoTrabajo> lista = new ArrayList<>();

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // C - Create(INSERT)
    public int insertar(PuestoTrabajo puesto) throws SQLException {
        validar(puesto);
        String sql = "INSERT INTO puesto_trabajo (nombre_trabajo, descripcion_trabajo) " +
                "VALUES (?, ?) RETURNING id_trabajo";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, puesto.getNombreTrabajo().trim());
            ps.setString(2, vacioANull(puesto.getDescripcionTrabajo()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");
            }
        }
    }

    // U - Update(UPDATE)
    public int actualizar(PuestoTrabajo puesto) throws SQLException {
        validar(puesto);
        String sql = "UPDATE puesto_trabajo SET nombre_trabajo = ?, descripcion_trabajo = ? " +
                "WHERE id_trabajo = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, puesto.getNombreTrabajo().trim());
            ps.setString(2, vacioANull(puesto.getDescripcionTrabajo()));
            ps.setInt(3, puesto.getIdTrabajo());
            return ps.executeUpdate();
        }
    }

    // D - Delete(DELETE)
    // Si hay Personal con ese puesto, la BD lo rechaza (ON DELETE RESTRICT, SQLState 23001).
    public int eliminar(int idTrabajo) throws SQLException {
        String sql = "DELETE FROM puesto_trabajo WHERE id_trabajo = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTrabajo);
            return ps.executeUpdate();
        }
    }

    private PuestoTrabajo mapear(ResultSet rs) throws SQLException {
        return new PuestoTrabajo(
                rs.getInt("id_trabajo"),
                rs.getString("nombre_trabajo"),
                rs.getString("descripcion_trabajo"));
    }

    private void validar(PuestoTrabajo puesto) {
        String nombre = puesto.getNombreTrabajo();
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del puesto no puede ser vacío");
        }
        if (nombre.trim().length() > 100) {
            throw new IllegalArgumentException("El nombre del puesto no puede pasar de 100 caracteres");
        }
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }
}