package DAO;

import Modelo.Equipo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAO {

    private final Conexion conexion;

    public EquipoDAO(Conexion conexion){
        this.conexion = conexion;
    }

    // R - Read(SELECT)
    public List<Equipo> listar() throws SQLException {
        String sql = "SELECT id_equipo, detalles, estado, cantidad_disponible" +
                "FROM equipo ORDER BY id_equipo";
        List<Equipo> lista = new ArrayList<>();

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
    public Equipo buscarPorId(int idEquipo) throws SQLException {
        String sql = "SELECT id_equipo, detalles, estado, cantidad_disponible " +
                "FROM equipo WHERE id_equipo = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    // C - Create(INSERT)
    public int insertar(Equipo equipo) throws SQLException {
        validar(equipo);
        String sql = "INSERT INTO equipo ( detalles, estado, cantidad_disponible) " +
                "VALUES (?, ?, ?) RETURNING id_equipo";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipo.getDetalles().trim());
            ps.setString(2, equipo.getEstado());
            ps.setInt(3, equipo.getCantidadDisponible());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");
            }
        }
    }

    // U - Update(UPDATE)
    public int actualizar(Equipo equipo) throws SQLException {
        validar(equipo);
        String sql = "UPDATE equipo SET detalles = ?, " +
                "estado = ?, " +
                "cantidad_disponible = ? " +
                "WHERE id_equipo = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipo.getDetalles().trim());
            ps.setString(2, equipo.getEstado());
            ps.setInt(3, equipo.getCantidadDisponible());
            return ps.executeUpdate();
        }
    }

    // D - Delete(DELETE)
    // Si hay Personal con ese puesto, la BD lo rechaza (ON DELETE RESTRICT, SQLState 23001).
    public int eliminar(int idEquipo) throws SQLException {
        String sql = "DELETE FROM equipo WHERE id_equipo = ?";

        try (Connection conn = conexion.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEquipo);
            return ps.executeUpdate();
        }
    }

    private Equipo mapear(ResultSet rs) throws SQLException {
        return new Equipo(
                rs.getInt("id_equipo"),
                rs.getString("detalles"),
                rs.getString("estado"),
                rs.getInt("id_equipo"));
    }

    private void validar(Equipo equipo) {
        String detalles = equipo.getDetalles();
        String estado = equipo.getEstado();
        int cantidadDisponible = equipo.getCantidadDisponible();

        if (detalles == null || detalles.trim().isEmpty()) {
            throw new IllegalArgumentException("Los detalles del equipo no pueden ser vacíos");
        }
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado del equipo no puede ser vacío");
        }
        if (estado.trim().length() > 50) {
            throw new IllegalArgumentException("El estado del equipo no puede pasar de 50 caracteres");
        }
        if(cantidadDisponible < 0 || cantidadDisponible > 999){
            throw new IllegalArgumentException("La cantidad disponible tiene que srr mayor a 0 y menor a 999");
        }
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }
}
