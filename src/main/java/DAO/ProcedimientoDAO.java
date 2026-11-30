package DAO;

import Modelo.Procedimiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProcedimientoDAO {

    private final Conexion conexion;

    public ProcedimientoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    // R - Read(SELECT)
    public List<Procedimiento> listar() throws SQLException {
        String sql = "SELECT id_procedimiento, categoria, detalles_procedimiento " +
                "FROM procedimiento ORDER BY id_procedimiento";
        List<Procedimiento> lista = new ArrayList<>();

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // R - Read(SELECT)
    public Procedimiento buscarPorId(int idProcedimiento) throws SQLException {
        String sql = "SELECT id_procedimiento, categoria, detalles_procedimiento " +
                "FROM procedimiento WHERE id_procedimiento = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProcedimiento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int insertar(Procedimiento procedimiento) throws SQLException {
        try (Connection conn = conexion.abrir()) {
            return insertar(conn, procedimiento);
        }
    }

    // C - Create(INSERT)
    public int insertar(Connection conn, Procedimiento procedimiento) throws SQLException {
        validar(procedimiento);
        String sql = "INSERT INTO procedimiento (categoria, detalles_procedimiento) " +
                "VALUES (?, ?) RETURNING id_procedimiento";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, procedimiento.getCategoria().trim());
            ps.setString(2, vacioANull(procedimiento.getDetallesProcedimiento()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");
            }
        }
    }

    public int actualizar(Procedimiento procedimiento) throws SQLException {
        try (Connection conn = conexion.abrir()) {
            return actualizar(conn, procedimiento);
        }
    }

    // U - Update(UPDATE)
    public int actualizar(Connection conn, Procedimiento procedimiento) throws SQLException {
        validar(procedimiento);
        String sql = "UPDATE procedimiento SET categoria = ?, detalles_procedimiento = ? " +
                "WHERE id_procedimiento = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, procedimiento.getCategoria().trim());
            ps.setString(2, vacioANull(procedimiento.getDetallesProcedimiento()));
            ps.setInt(3, procedimiento.getIdProcedimiento());
            return ps.executeUpdate();
        }
    }

    // D - Delete(DELETE)
    public int eliminar(int idProcedimiento) throws SQLException {
        String sql = "DELETE FROM procedimiento WHERE id_procedimiento = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProcedimiento);
            return ps.executeUpdate();
        }
    }

    private Procedimiento mapear(ResultSet rs) throws SQLException {
        return new Procedimiento(
                rs.getInt("id_procedimiento"),
                rs.getString("categoria"),
                rs.getString("detalles_procedimiento"));
    }

    private void validar(Procedimiento procedimiento) {
        String categoria = procedimiento.getCategoria();
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría del procedimiento no puede ser vacía");
        }
        if (categoria.trim().length() > 100) {
            throw new IllegalArgumentException("La categoría no puede pasar de 100 caracteres");
        }
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }
}