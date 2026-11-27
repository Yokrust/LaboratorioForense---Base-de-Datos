package com.example.LaboratorioForense;

import java.sql.*;
import java.util.ArrayList;

public class Manejador {
    //Clase para administrar las fucniones crud en una ArrayList

    private ArrayList<Empleado> empleados;

    private String url;
    private String user;
    private String password;

    public Manejador(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection abrirConexion(){
        /* En las versiones mas nuevas de java, segun el IDE utilizado no es necesario indicar el driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

         */

        try {
            DriverManager.setLoginTimeout(10);
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void cerrarConexion(Connection conn){
        if(conn != null){
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean probarConexion(){
        Connection conn = abrirConexion();
        if (conn != null){
            cerrarConexion(conn);
            return true;
        }
        return false;
    }

    //C - Create (INSERT) - Statement
    public int insertar(Empleado empleado) throws SQLException {
        validarDatos(empleado);

        String query = "INSERT INTO empresads3.empleados (nombre, puesto, salario)" +
                "VALUES (' "+empleado.getNombre()+" ', '  "+empleado.getPuesto()+" ' , "+empleado.getSalario()+") ";

        try (Connection conn = abrirConexion();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(query);
        }
    }

    //C - Create (INSERT) - PreparedStatement
    public int insertarPS(Empleado empleado) throws SQLException {
        validarDatos(empleado);

        String query = "INSERT INTO empresads3.empleados (nombre, puesto, salario)" +
                "VALUES (?, ?, ?) ";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {
            //Se asigan los valores a los parametros '?'
            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getPuesto());
            ps.setDouble(3, empleado.getSalario());
            return ps.executeUpdate();
        }
    }

    //C - Create (INSERT) - CallableStatement
    public int insertarCS(Empleado empleado) throws SQLException {
        validarDatos(empleado);

        String call = "{CALL empresads3.insertar_empleado(?,?,?)}";

        try (Connection conn = abrirConexion();
             CallableStatement cs = conn.prepareCall(call)) {
            //Se asigan los valores a los parametros '?'
            cs.setString(1, empleado.getNombre());
            cs.setString(2, empleado.getPuesto());
            cs.setDouble(3, empleado.getSalario());
            return cs.executeUpdate();
        }
    }

    //R - Read(SELECT) - Statement
    public ArrayList<Empleado> getListaEmpleados() throws SQLException {
        empleados = new ArrayList<>();
        //Definir la consulta
        String query = "SELECT * FROM empresads3.empleados";

        try(Connection conn = abrirConexion();
        Statement stmt = conn.createStatement();
        ResultSet rs =  stmt.executeQuery(query)){

            while(rs.next()){ // Recorre las tuplas de la tabla
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String puesto = rs.getString("puesto");
                Double salario = rs.getDouble("salario");

                empleados.add(new Empleado(id, nombre, puesto, salario));
            }
        }

        return empleados;
    }

    //R - Read(SELECT) - PreparedStatement
    public ArrayList<Empleado> getListaEmpleadosPS() throws SQLException {
        empleados = new ArrayList<>();
        //Definir la consulta
        String query = "SELECT * FROM empresads3.empleados";

        try(Connection conn = abrirConexion();
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery()){

            while(rs.next()){ // Recorre las tuplas de la tabla
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String puesto = rs.getString("puesto");
                Double salario = rs.getDouble("salario");

                empleados.add(new Empleado(id, nombre, puesto, salario));
            }
        }

        return empleados;
    }

    //R - Read(SELECT) - CallableStatement
    public ArrayList<Empleado> getListaEmpleadosCS() throws SQLException {
        empleados = new ArrayList<>();
        //Definir la consulta
        String call = "{CALL empresads3.obtener_empleados()}";

        try(Connection conn = abrirConexion();
            CallableStatement cs = conn.prepareCall(call);
            ResultSet rs = cs.executeQuery()){

            while(rs.next()){ // Recorre las tuplas de la tabla
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String puesto = rs.getString("puesto");
                Double salario = rs.getDouble("salario");

                empleados.add(new Empleado(id, nombre, puesto, salario));
            }
        }

        return empleados;
    }

    // Metodo para buscar empleados mediante filtros - PreparedStatement
    public ArrayList<Empleado> getEmpleadosPorFiltroPS(String nombreFiltro, String puestoFiltro, double salarioFiltro) throws SQLException {

        ArrayList<Empleado> lista = new ArrayList<>();

        // Definir la consulta
        StringBuilder query = new StringBuilder("SELECT * FROM empleados WHERE 1=1");

        // Agregar los filtros que tengan valor
        if (!nombreFiltro.isEmpty()) {
            query.append(" AND nombre LIKE ?");
        }

        if (!puestoFiltro.isEmpty()) {
            query.append(" AND puesto LIKE ?");
        }

        if (salarioFiltro > 0) {
            query.append(" AND salario = ?");
        }

        try (Connection conn = abrirConexion();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            int index = 1;

            // Asignar los parámetros
            if (!nombreFiltro.isEmpty()) {
                stmt.setString(index++, "%" + nombreFiltro + "%");
            }

            if (!puestoFiltro.isEmpty()) {
                stmt.setString(index++, "%" + puestoFiltro + "%");
            }

            if (salarioFiltro > 0) {
                stmt.setDouble(index++, salarioFiltro);
            }

            // Ejecutar la consulta
            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nombre = rs.getString("nombre");
                    String puesto = rs.getString("puesto");
                    double salario = rs.getDouble("salario");

                    lista.add(new Empleado(id, nombre, puesto, salario));
                }
            }
        }

        return lista;
    }

    // Metodo para buscar empleados mediante filtros - CallableStatement
    public ArrayList<Empleado> getEmpleadosPorFiltroCS(String nombreFiltro, String puestoFiltro, double salarioFiltro) throws SQLException {

        ArrayList<Empleado> lista = new ArrayList<>();

        // Definir la consulta
        String call = "{CALL empresads3.obtener_empleados_filtro(?,?,?)}";

        try (Connection conn = abrirConexion();
             CallableStatement stmt = conn.prepareCall(call)){

            // Asignar los parámetros
            stmt.setString(1, "%" + nombreFiltro + "%");
            stmt.setString(2, "%" + puestoFiltro + "%");
            stmt.setDouble(3, salarioFiltro);

            // Ejecutar la consulta
            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nombre = rs.getString("nombre");
                    String puesto = rs.getString("puesto");
                    double salario = rs.getDouble("salario");

                    lista.add(new Empleado(id, nombre, puesto, salario));
                }
            }
        }

        return lista;
    }

    //U - Update (UPDATE) -  Statement
    public int actualizar(Empleado empleado) throws SQLException {
        validarDatos(empleado);

        String query = "UPDATE empresads3.empleados " +
                "SET nombre='"+empleado.getNombre()+"', " +
                "puesto='"+empleado.getPuesto()+"', " +
                "salario= "+empleado.getSalario()+" " +
                "WHERE id="+empleado.getId()+" ";

        try (Connection conn = abrirConexion();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(query);
        }
    }

    //U - Update (UPDATE) - PreparedStatement
    public int actualizarPS(Empleado empleado) throws SQLException {
        validarDatos(empleado);

        String query = "UPDATE empresads3.empleados SET nombre= ?, puesto = ?, salario = ? where id = ?";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getPuesto());
            ps.setDouble(3, empleado.getSalario());
            ps.setInt(4, empleado.getId());

            return ps.executeUpdate();
        }
    }

    //U - Update (UPDATE) - CallableStatement
    public int actualizarCS(Empleado empleado) throws SQLException {
        validarDatos(empleado);

        String call = "{CALL empresads3.actualizar_empleado(?, ?, ?, ?)}";

        try (Connection conn = abrirConexion();
             CallableStatement cs = conn.prepareCall(call)) {
            cs.setInt(1, empleado.getId());
            cs.setString(2, empleado.getNombre());
            cs.setString(3, empleado.getPuesto());
            cs.setDouble(4, empleado.getSalario());

            return cs.executeUpdate();
        }
    }

    //D - Delete (DELETE) - Statement
    public int eliminar(int id) throws SQLException {
        String query = "DELETE FROM empresads3.empleados WHERE id = " + id;

        try (Connection conn = abrirConexion();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(query);
        }
    }

    //D - Delete (DELETE) - PreparedStatement
    public int eliminarPS(int id) throws SQLException {
        String query = "DELETE FROM empresads3.empleados WHERE id = ?";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    //D - Delete (DELETE) - CallableStatement
    public int eliminarCS(int id) throws SQLException {
        String call = "{CALL empresads3.eliminar_empleado(?)}";

        try (Connection conn = abrirConexion();
             CallableStatement cs = conn.prepareCall(call)) {
            cs.setInt(1, id);
            return cs.executeUpdate();
        }
    }

    private void validarDatos(Empleado empleado) {

        String nombre = empleado.getNombre();
        String puesto = empleado.getPuesto();
        double salario = empleado.getSalario();

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser vacio");
        }
        if (puesto == null || puesto.trim().isEmpty()) {
            throw new IllegalArgumentException("El puesto no puede ser vacio");
        }
        if (salario <= 0) {
            throw new IllegalArgumentException("El salario debe ser mayor que cero");
        }
    }
}
