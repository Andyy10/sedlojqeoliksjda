package com.example.crudjavafx;

import java.sql.*;
import java.util.ArrayList;

public class ManejadorEmpleadoDB {

    private String url;
    private String user;
    private String password;

    public ManejadorEmpleadoDB(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    //metodos para realizar la conexión a la base de datos
    public Connection abrirConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        try {
            DriverManager.setLoginTimeout(10);  //max 10 seg
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void cerrarConexion(Connection connection) {
        //significa que hay una conexion
        try {
            if (connection != null)
                connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean probarConexion(){
        Connection conn = abrirConexion();
        if (conn!=null) {
            cerrarConexion(conn);
            return true;
        }
        else
            return false;
    }
    //metodos CRUD

    //C - Create (INSERT)
    public int insertar(Empleado empleado) {
        String query = "INSERT INTO empleados (nombre, puesto, salario) VALUES ('" + empleado.getNombre() + "', '" + empleado.getPuesto() + "', " + empleado.getSalario() + ")";
        try (Connection connection = abrirConexion(); Statement statement = connection.createStatement()) {
            return statement.executeUpdate(query);  //devuelve el número de registros agregados en la base de datos
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }

    }

    //C - Create (INSERT) - Prepared Statement
    public int insertarPS(Empleado empleado) {
        String query = "INSERT INTO empleados (nombre, puesto, salario) VALUES (?, ?, ?)";
        try (Connection connection = abrirConexion(); PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1,empleado.getNombre());
            ps.setString(2,empleado.getPuesto());
            ps.setDouble(3,empleado.getSalario());
            return ps.executeUpdate();  //devuelve el número de registros agregados en la base de datos
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }

    }

    //C - Create (INSERT) - Callable Statement
    public int insertarCS(Empleado empleado) {
        String query = "{CALL insertar_empleado VALUES (?, ?, ?)}";
        try (Connection connection = abrirConexion(); CallableStatement cs = connection.prepareCall(query)) {
            cs.setString(1,empleado.getNombre());
            cs.setString(2,empleado.getPuesto());
            cs.setDouble(3,empleado.getSalario());
            return cs.executeUpdate();  //devuelve el número de registros agregados en la base de datos
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }

    }

    // R - Read  (SELECT)
    public ArrayList<Empleado> getEmpleados() {
        ArrayList<Empleado> empleados = new ArrayList<>();
        String query = "SELECT * FROM empleados";

        try (Connection connection = abrirConexion();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {   //recorrer cada línea del resultSet
                int id = resultSet.getInt("id");
                String nombre = resultSet.getNString("nombre");
                String puesto = resultSet.getNString("puesto");
                double salario = resultSet.getDouble("salario");
                empleados.add(new Empleado(id, nombre, puesto, salario));

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return empleados;
    }

    // R - Read (SELECT) filtrado
    public ArrayList<Empleado> getEmpleadosPorFiltro(String nombreFiltro, String puestoFiltro, double salarioFiltro) {
        ArrayList<Empleado> empleados = new ArrayList<>();
        String query = "SELECT * FROM empleados WHERE 1=1";
        if (nombreFiltro != null) {
            query += " AND nombre = '" + nombreFiltro + "'";
        }

        if (puestoFiltro != null){
            query += " AND puesto = '"+puestoFiltro+"'";
        }

        if (salarioFiltro != 0){
            query += " AND salario = '"+salarioFiltro+"'";
        }

        try (Connection connection = abrirConexion();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {   //recorrer cada línea del resultSet
                int id = resultSet.getInt("id");
                String nombre = resultSet.getNString("nombre");
                String puesto = resultSet.getNString("puesto");
                double salario = resultSet.getDouble("salario");
                empleados.add(new Empleado(id, nombre, puesto, salario));

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return empleados;
    }

    // R - Read  (SELECT) - PreparedStatement
    public ArrayList<Empleado> getEmpleadosPS() {
        ArrayList<Empleado> empleados = new ArrayList<>();
        String query = "SELECT * FROM empleados";

        try (Connection connection = abrirConexion();
             PreparedStatement ps = connection.prepareStatement(query);
             //Statement statement = connection.createStatement();
             ResultSet resultSet = ps.executeQuery(query)) {
            while (resultSet.next()) {   //recorrer cada línea del resultSet
                int id = resultSet.getInt("id");
                String nombre = resultSet.getNString("nombre");
                String puesto = resultSet.getNString("puesto");
                double salario = resultSet.getDouble("salario");
                empleados.add(new Empleado(id, nombre, puesto, salario));

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return empleados;
    }

    // R - Read (SELECT) filtrado - PreparedStatement
    public ArrayList<Empleado> getEmpleadosPorFiltroPS(String nombreFiltro, String puestoFiltro, double salarioFiltro) {
        ArrayList<Empleado> empleados = new ArrayList<>();
        String query = "SELECT * FROM empleados WHERE 1=1";
        if (nombreFiltro != null) {
            query += " AND nombre = ?";
        }

        if (puestoFiltro != null){
            query += " AND puesto = ?";
        }

        if (salarioFiltro != 0){
            query += " AND salario = ?";
        }

        try (Connection connection = abrirConexion();
             PreparedStatement ps = connection.prepareStatement(query)) {

            int index = 1;

            if (nombreFiltro!=null){
                ps.setString(index,nombreFiltro);
                index++;
            }

            if (puestoFiltro!=null){
                ps.setString(index,puestoFiltro);
                index++;
            }

            if (salarioFiltro!=0){
                ps.setDouble(index,salarioFiltro);
            }

            ResultSet resultSet = ps.executeQuery();

            while (resultSet.next()) {   //recorrer cada línea del resultSet
                int id = resultSet.getInt("id");
                String nombre = resultSet.getNString("nombre");
                String puesto = resultSet.getNString("puesto");
                double salario = resultSet.getDouble("salario");
                empleados.add(new Empleado(id, nombre, puesto, salario));

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return empleados;
    }

    // R - Read  (SELECT) - CallableStatement
    public ArrayList<Empleado> getEmpleadosCS() {
        ArrayList<Empleado> empleados = new ArrayList<>();
        String query = "{CALL obtener_empleados()}";

        try (Connection connection = abrirConexion();
             CallableStatement cs = connection.prepareCall(query);
             //Statement statement = connection.createStatement();
             ResultSet resultSet = cs.executeQuery(query)) {
            while (resultSet.next()) {   //recorrer cada línea del resultSet
                int id = resultSet.getInt("id");
                String nombre = resultSet.getNString("nombre");
                String puesto = resultSet.getNString("puesto");
                double salario = resultSet.getDouble("salario");
                empleados.add(new Empleado(id, nombre, puesto, salario));

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return empleados;
    }

    // R - Read (Select) filtrado - CallableStatement
    public ArrayList<Empleado> getEmpleadosPorFiltroCS(String nombreFiltro, String puestoFiltro, double salarioFiltro) {
        ArrayList<Empleado> empleados = new ArrayList<>();
        String call = "{CALL obtener_empleados_filtro(?, ?, ?)}";

        try (Connection conn = abrirConexion();
             CallableStatement cs = conn.prepareCall(call)) {

            if (nombreFiltro != null)
                cs.setString(1, nombreFiltro);
            else
                cs.setNull(1, Types.VARCHAR);

            if (puestoFiltro != null)
                cs.setString(2, puestoFiltro);
            else
                cs.setNull(2, Types.VARCHAR);

            cs.setDouble(3, salarioFiltro);

            ResultSet rs = cs.executeQuery();

            while (rs.next()) {
                empleados.add(new Empleado(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("puesto"),
                        rs.getDouble("salario")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return empleados;
    }

    //U - Update (UPDATE)
    public int actualizar(Empleado empleado) {
        String query = "UPDATE empleados SET " +
                "nombre='" + empleado.getNombre() + "'," +
                "puesto='" + empleado.getPuesto() + "'," +
                "salario=" + empleado.getSalario() + " " +
                "WHERE id=" + empleado.getId();

        try (Connection connection = abrirConexion(); Statement statement = connection.createStatement()) {
            return statement.executeUpdate(query);  //devuelve el número de registros agregados en la base de datos
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }

    }

    // U - Update (UPDATE) - PreparedStatement
    public int actualizarPS(Empleado empleado) {

        String query = "UPDATE empleados SET " +
                "nombre= ? ," +
                "puesto= ? ," +
                "salario= ? " +
                "WHERE id = ? ";

        try (Connection conn = abrirConexion();
             // Statement stmt = conn.createStatement())
             PreparedStatement ps = conn.prepareStatement(query)){
            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getPuesto());
            ps.setDouble(3, empleado.getSalario());
            ps.setInt(4, empleado.getId());
            return ps.executeUpdate(); // devuelve el número de registros agregados en la base de datos

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    //D - DELETE (DROP)
    public int eliminar(Empleado empleado) {
        String query = "DELETE FROM empleados WHERE id ="+ empleado.getId();

        try (Connection conn = abrirConexion();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(query); // devuelve el número de registros agregados en la base de datos

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }

    }

    // D - Delete (DELETE) - PreparedStatement
    public int eliminarPS(Empleado empleado) {

        String query = "DELETE FROM empleados WHERE id = ?";

        try (Connection conn = abrirConexion();
             // Statement stmt = conn.createStatement()) {
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, empleado.getId());
            return ps.executeUpdate(); // devuelve el número de registros agregados en la base de datos

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // metodo para llamar el Procedure IN y OUT
    public int contarEmpleadosPorPuestoCS(String puesto) {
        String call = "{CALL contar_empleados_por_puesto(?, ?)}";

        try (Connection conn = abrirConexion();
             CallableStatement cs = conn.prepareCall(call)) {

            cs.setString(1, puesto);               // Parámetro de entrada
            cs.registerOutParameter(2, Types.INTEGER); // Parámetro de salida

            cs.execute(); // Ejecuta el procedimiento

            int total = cs.getInt(2); // Recupera el valor del parámetro OUT
            return total;

        } catch (SQLException e) {
            e.printStackTrace();
            return -1; // Devuelve -1 si ocurre un error
        }
    }

    // metodo para llamar un Procedure IN-OUT
    public String aumentarPuestoCS(String puesto, String sufijo) {
        String call = "{CALL aumentar_puesto(?, ?)}";

        try (Connection conn = abrirConexion();
             CallableStatement cs = conn.prepareCall(call)) {

            // Parámetro INOUT
            cs.setString(1, puesto);
            cs.registerOutParameter(1, Types.VARCHAR);

            // Parámetro IN
            cs.setString(2, sufijo);

            cs.execute();

            // Recupera el valor actualizado del parámetro INOUT
            String nuevoPuesto = cs.getString(1);
            return nuevoPuesto;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // para cargar todos los puestos en la base de datos, util para ponerlos en un combobox
    public ArrayList<String> obtenerPuestos() {
        ArrayList<String> puestos = new ArrayList<>();
        String query = "SELECT DISTINCT puesto FROM empleados ORDER BY puesto ASC";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                puestos.add(rs.getString("puesto"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return puestos;
    }


}
