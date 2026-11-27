package DAO;
import Modelo.EstadoCuerpo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstadoCuerpoDAO {
    private final Conexion conexion;

    public EstadoCuerpoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    //R - Read(SELECT)
    public List<EstadoCuerpo> listar() throws SQLException {
        String sql = "SELECT id_estado, nombre_estado, descripcion_estado FROM estado_cuerpo ORDER BY id_estado";
        List<EstadoCuerpo> lista = new ArrayList<>();
        try(Connection conn = conexion.abrir();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }
    //C - Create(INSERT)
    public int insertar(EstadoCuerpo estado) throws SQLException{
        validar(estado);
        String sql = "INSERT INTO estado_cuerpo (nombre_estado, descripcion_estado) VALUES (?,?) RETURNING id_estado";

        try(Connection conn = conexion.abrir();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, estado.getNombreEstado().trim());
            ps.setString(2, vacioANull(estado.getDescripcionEstado()));
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    return rs.getInt(1);
                }
                throw new SQLException("El INSERT no devolvió el id generado");

            }
        }
    }

    //U - Update(UPDATE)
    public int actualizar(EstadoCuerpo estado) throws SQLException {
        validar(estado);
        String sql = "UPDATE estado_cuerpo SET nombre_estado = ?, descripcion_estado = ? " + "WHERE id_estado = ?";
        try(Connection conn = conexion.abrir();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, estado.getNombreEstado().trim());
            ps.setString(2, vacioANull(estado.getDescripcionEstado()));
            ps.setInt(3, estado.getIdEstado());
            return ps.executeUpdate();
        }
    }

    //D - Delete(DELETE)
    public int eliminar(int idEstado) throws SQLException {
        String sql = "DELETE FROM estado_cuerpo WHERE id_estado = ?";
        try(Connection conn = conexion.abrir();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, idEstado);
            return ps.executeUpdate();
        }
    }

    private EstadoCuerpo mapear(ResultSet rs) throws SQLException {
        return new EstadoCuerpo(
                rs.getInt("id_estado"),
                rs.getString("nombre_estado"),
                rs.getString("descripcion_estado"));
    }
    private void validar(EstadoCuerpo estado) {
        String nombre = estado.getNombreEstado();
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del estado no puede ser vacío");
        }
        if (nombre.trim().length() > 50) {
            throw new IllegalArgumentException("El nombre del estado no puede pasar de 50 caracteres");
        }
    }
    private String vacioANull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }
}
