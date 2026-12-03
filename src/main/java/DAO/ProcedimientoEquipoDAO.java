package DAO;

import Modelo.ProcedimientoEquipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProcedimientoEquipoDAO {
    private final Conexion conexion;
    public ProcedimientoEquipoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    // R - Read(SELECT)
    public List<ProcedimientoEquipo> listar() throws SQLException {
        String sql = "SELECT id_procedimiento, id_equipo, cantidad_equipo " +
                "FROM procedimiento_equipo ORDER BY id_procedimiento";
        List<ProcedimientoEquipo> lista = new ArrayList<>();

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<ProcedimientoEquipo> listarPorProcedimiento(int idProcedimiento) throws SQLException {
        String sql = "SELECT id_procedimiento, id_equipo, cantidad_equipo " +
                "FROM procedimiento_equipo WHERE id_procedimiento = ? ORDER BY id_equipo";
        List<ProcedimientoEquipo> lista = new ArrayList<>();

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProcedimiento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    // C - Create(INSERT) con conexión propia
    public int insertar(ProcedimientoEquipo PE) throws SQLException {
        try (Connection conn = conexion.abrir()) {
            return insertar(conn, PE);
        }
    }

    // C - Create(INSERT) dentro de una transacción
    public int insertar(Connection conn, ProcedimientoEquipo PE) throws SQLException {
        validar(PE);
        String sql = "INSERT INTO procedimiento_equipo (" +
                "id_procedimiento, id_equipo, cantidad_equipo) " +
                "VALUES (?, ?, ?) RETURNING id_procedimiento";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, PE.getIdProcedimiento());
            ps.setInt(2, PE.getIdEquipo());
            ps.setInt(3, PE.getCantidadEquipo());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");
            }
        }
    }

    // U - Update(UPDATE)
    public int actualizar(ProcedimientoEquipo PE) throws SQLException {
        validar(PE);
        String sql = "UPDATE procedimiento_equipo SET cantidad_equipo = ?" +
                "WHERE id_procedimiento = ? AND id_equipo = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, PE.getCantidadEquipo());
            ps.setInt(2, PE.getIdProcedimiento());
            ps.setInt(3, PE.getIdEquipo());
            return ps.executeUpdate();
        }
    }

    // D - Delete de todo el equipo de un procedimiento dentro de una transacción
    public int eliminarPorProcedimiento(Connection conn, int idProcedimiento) throws SQLException {
        String sql = "DELETE FROM procedimiento_equipo WHERE id_procedimiento = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProcedimiento);
            return ps.executeUpdate();
        }
    }

    private ProcedimientoEquipo mapear(ResultSet rs) throws SQLException {
        return new ProcedimientoEquipo(
                rs.getInt("id_procedimiento"),
                rs.getInt("id_equipo"),
                rs.getInt("cantidad_equipo"));
    }

    private void validar(ProcedimientoEquipo PE) {
        if (PE.getIdProcedimiento() <= 0) {
            throw new IllegalArgumentException("Debe elegir un procedimiento");
        }
        if (PE.getIdEquipo() <= 0) {
            throw new IllegalArgumentException("Debe elegir un equipo");
        }
        if(PE.getCantidadEquipo() <= 0 || PE.getCantidadEquipo() > 999){
            throw new IllegalArgumentException("La cantidad de equipo tiene que ser mayor a 0 y menor a 999");
        }
    }
}
