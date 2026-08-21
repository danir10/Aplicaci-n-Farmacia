package models;

import java.sql.*;
import java.util.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class EmployeesDao {

    //instaciamos la conexion
    ConnectionMYSQL cn = new ConnectionMYSQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    //variables para mandar los datos entre intefaces
    public static int id_user = 0;
    public static String full_name_user = "";
    public static String username_user = "";
    public static String address_user = "";
    public static String telephone_user = "";
    public static String rol_user = "";
    public static String email_user = "";

    //metodo del login
    public Employees loginQuery(String user, String password) {
        String query = "Select * from employees WHERE username = ? AND password = ?";
        Employees employee = new Employees();
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            //enviamos los parametros
            pst.setString(1, user);
            pst.setString(2, password);
            rs = pst.executeQuery();

            if (rs.next()) {
                employee.setId(rs.getInt("id"));
                id_user = employee.getId();
                employee.setFull_name(rs.getString("full_name"));
                full_name_user = employee.getFull_name();
                employee.setUsername(rs.getString("username"));
                username_user = employee.getUsername();
                employee.setAddress(rs.getString("address"));
                address_user = employee.getAddress();
                employee.setTelephone(rs.getString("telephone"));
                telephone_user = employee.getTelephone();
                employee.setRol(rs.getString("rol"));
                rol_user = employee.getRol();
                employee.setEmail(rs.getString("email"));
                email_user = employee.getEmail();

            }
        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null, "error al obtener el empleado " + e);

        }
        return employee;

    }

    // registrar empleado
    public boolean RegisterEmployeeQuery(Employees employee) {
        String query = "insert into employees(id,full_name,username,address,telephone,email,password,rol,created,updated) Values (?,?,?,?,?,?,?,?,?,?)";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, employee.getId());
            pst.setString(2, employee.getFull_name());
            pst.setString(3, employee.getUsername());
            pst.setString(4, employee.getAddress());
            pst.setString(5, employee.getTelephone());
            pst.setString(6, employee.getEmail());
            pst.setString(7, employee.getPassword());
            pst.setString(8, employee.getRol());
            pst.setTimestamp(9, datetime);
            pst.setTimestamp(10, datetime);
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al obtener el empleado " + e);
            return false;
        }
    }

    // listar empleados
    public List listEmployeesQuery(String value) {

        List<Employees> list_employees = new ArrayList();
        String query = "select * from employees order by rol ASC ";
        String query_search_employee = "Select * from employees where id LIKE '%" + value + "%'";

        try {
            conn = cn.getConnection();
            if (value.equalsIgnoreCase("")) {
                pst = conn.prepareStatement(query);
                rs = pst.executeQuery();
            } else {
                pst = conn.prepareStatement(query_search_employee);
                rs = pst.executeQuery();
            }

            while (rs.next()) {
                Employees employee = new Employees();
                employee.setId(rs.getInt("id"));
                employee.setFull_name(rs.getString("full_name"));
                employee.setUsername(rs.getString("username"));
                employee.setAddress(rs.getString("address"));
                employee.setTelephone(rs.getString("telephone"));
                employee.setEmail(rs.getString("email"));
                employee.setRol(rs.getString("rol"));

                list_employees.add(employee);

            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.toString());

        }
        return list_employees;
    }

    //modificar empleado
    public boolean updateEmployeeQuery(Employees employee) {
        String query = "update employees set full_name =? ,username =?,address =?,telephone=?,email=?,rol=?,updated = ? where id =?";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            pst.setString(1, employee.getFull_name());
            pst.setString(2, employee.getUsername());
            pst.setString(3, employee.getAddress());
            pst.setString(4, employee.getTelephone());
            pst.setString(5, employee.getEmail());
            pst.setString(6, employee.getRol());
            pst.setTimestamp(7, datetime);
            pst.setInt(8, employee.getId());
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al modificar los datos del empleado " + e);
            return false;
        }
    }

    //eliminar empleado
    public boolean deleteEmployeeQuery(int id) {

        String query = "delete from employees where id =  " + id;

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            //enviamos los parametros
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "no se puede eliminar un empleado que tenga relacion con otra tabla");

        }
        return false;

    }

    //cambiar la contraseña
    public boolean updateEmployeePassword(Employees employee) {

        String query = ("UPDATE employees SET password =? WHERE username ='" + username_user + "'");

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            //enviamos los parametros
            pst.setString(1, employee.getPassword());
            pst.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "ha ocurrido un error al modificar la contraseña" + e);
        }
        return false;

    }
}
