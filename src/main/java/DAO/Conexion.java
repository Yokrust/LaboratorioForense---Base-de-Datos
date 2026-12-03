package DAO;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private final String url;
    private final String user;
    private final String password;

    public Conexion(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public String getUser() {
        return user;
    }

    public Connection abrir() throws SQLException {
        DriverManager.setLoginTimeout(10);
        return DriverManager.getConnection(url, user, password);
    }

    public boolean probarConexion(){
        try(Connection conn = DriverManager.getConnection(url, user, password)){
            return conn != null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
