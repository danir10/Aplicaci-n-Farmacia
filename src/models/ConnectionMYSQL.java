package models;

import java.sql.*;

public class ConnectionMYSQL {

    private String database_name = "pharmacy_database";
    private String user = "root";
    private String password = "root";
    private String url = "jdbc:mysql://localhost:3306/" + database_name;
    Connection conn = null;

    public  Connection getConnection() {
        try {
            //obtenemos el valor del driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            //obtenemos la conecxin
            conn = DriverManager.getConnection(url, user, password);

        } catch (ClassNotFoundException e) {
            System.err.print("ha ocurido un eeror ClassNotFoundException" + e.getMessage());
        } catch (SQLException e) {
            System.err.print("ha ocurrido un error SQLException" + e.getMessage());
        }
        return conn;
    }

}
