package DAO;

import Modelo.ProcedimientoCuerpo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProcedimientoCuerpoDAO {
    private final Conexion conexion;
    public ProcedimientoCuerpoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    // R - Read(SELECT)
    public List<ProcedimientoCuerpo> listar() throws SQLException {
        String sql = "SELECT id_procedimiento, id_cuerpo, id_personal, " +
                "resultados, detalles_adicionales " +
                "FROM procedimiento_cuerpo ORDER BY id_procedimiento";
        List<ProcedimientoCuerpo> lista = new ArrayList<>();

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // C - Create(INSERT) con conexión propia
    public int insertar(ProcedimientoCuerpo PC) throws SQLException {
        try (Connection conn = conexion.abrir()) {
            return insertar(conn, PC);
        }
    }

    // C - Create(INSERT) dentro de una transacción
    public int insertar(Connection conn, ProcedimientoCuerpo PC) throws SQLException {
        validar(PC);
        String sql = "INSERT INTO procedimiento_cuerpo (" +
                "id_procedimiento, id_cuerpo, id_personal, resultados, detalles_adicionales) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id_procedimiento";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, PC.getIdProcedimiento());
            ps.setInt(2, PC.getIdCuerpo());
            ps.setInt(3, PC.getIdPersonal());
            ps.setString(4, vacioANull(PC.getResultados()));
            ps.setString(5, vacioANull(PC.getDetallesAdicionales()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");
            }
        }
    }

    // U - Update(UPDATE) con conexión propia
    public int actualizar(ProcedimientoCuerpo PC) throws SQLException {
        try (Connection conn = conexion.abrir()) {
            return actualizar(conn, PC);
        }
    }

    // U - Update(UPDATE) dentro de una transacción
    public int actualizar(Connection conn, ProcedimientoCuerpo PC) throws SQLException {
        validar(PC);
        String sql = "UPDATE procedimiento_cuerpo SET " +
                "resultados = ?, detalles_adicionales = ? " +
                "WHERE id_procedimiento = ? AND id_cuerpo = ? AND id_personal = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vacioANull(PC.getResultados()));
            ps.setString(2, vacioANull(PC.getDetallesAdicionales()));
            ps.setInt(3, PC.getIdProcedimiento());
            ps.setInt(4, PC.getIdCuerpo());
            ps.setInt(5, PC.getIdPersonal());
            return ps.executeUpdate();
        }
    }

    // D - Delete(DELETE)
    // Si hay Personal con ese puesto, la BD lo rechaza (ON DELETE RESTRICT, SQLState 23001).
    public int eliminar(int idProcedimeinto, int idEquipo, int idPersonal) throws SQLException {
        String sql = "DELETE FROM procedimiento_cuerpo " +
                "WHERE id_procedimiento = ? AND id_cuerpo = ? AND id_personal = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProcedimeinto);
            ps.setInt(2, idEquipo);
            ps.setInt(3, idPersonal);
            return ps.executeUpdate();
        }
    }

    private ProcedimientoCuerpo mapear(ResultSet rs) throws SQLException {
        return new ProcedimientoCuerpo(
                rs.getInt("id_cuerpo"),
                rs.getInt("id_procedimiento"),
                rs.getInt("id_personal"),
                rs.getString("resultados"),
                rs.getString("detalles_adicionales"));
    }

    private void validar(ProcedimientoCuerpo PC) {
        if (PC.getIdProcedimiento() <= 0) {
            throw new IllegalArgumentException("Debe elegir un procedimiento");
        }
        if (PC.getIdCuerpo() <= 0) {
            throw new IllegalArgumentException("Debe elegir un cuerpo");
        }
        if (PC.getIdPersonal() <= 0) {
            throw new IllegalArgumentException("Debe elegir al personal");
        }
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }
}
