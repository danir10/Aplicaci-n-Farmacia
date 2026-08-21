package models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

public class CustomersDao {
    //instaciamos la conexion

    ConnectionMYSQL cn = new ConnectionMYSQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    // registrar cliente
    public boolean RegisterCustomerQuery(Customers customer) {
        String query = "insert into customers(id,full_name,address,telephone,email,created,updated) Values (?,?,?,?,?,?,?)";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, customer.getId());
            pst.setString(2, customer.getFull_name());
            pst.setString(3, customer.getAddress());
            pst.setString(4, customer.getTelephone());
            pst.setString(5, customer.getEmail());
            pst.setTimestamp(6, datetime);
            pst.setTimestamp(7, datetime);

            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al registrar el cliente ");
            return false;
        }
    }

    //listar cliente
    public List listCustomerQuery(String value) {
        List<Customers> list_customers = new ArrayList();
        String query = "select * from customers";
        String query_search_customer = "Select * from customers where id LIKE '%" + value + "%'";

        try {
            conn = cn.getConnection();
            if (value.equalsIgnoreCase("")) {
                pst = conn.prepareStatement(query);
                rs = pst.executeQuery();
            } else {
                pst = conn.prepareStatement(query_search_customer);
                rs = pst.executeQuery();
            }
            while (rs.next()) {
                Customers customer = new Customers();
                customer.setId(rs.getInt("id"));
                customer.setFull_name(rs.getString("full_name"));
                customer.setAddress(rs.getString("address"));
                customer.setTelephone(rs.getString("telephone"));
                customer.setEmail(rs.getString("email"));

                list_customers.add(customer);

            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.toString());

        }
        return list_customers;
    }

    // modificar cliente
    public boolean UpdateCustomerQuery(Customers customer) {
        String query = "UPDATE customers set full_name =?,address=?,telephone=?,email=?,updated=? "
                + "where id =?";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setString(1, customer.getFull_name());
            pst.setString(2, customer.getAddress());
            pst.setString(3, customer.getTelephone());
            pst.setString(4, customer.getEmail());
            pst.setTimestamp(5, datetime);
            pst.setInt(6, customer.getId());
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al modificar los datos del cliente ");
            return false;
        }
    }

    //eliminar cliente
    public boolean deleteCustomerQuery(int id) {

        String query = "delete from customers where id =  " + id;

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            //enviamos los parametros
            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "no se puede eliminar un cliente que tenga relacion con otra tabla");

        }
        return false;

    }

    // Buscar cliente por id
    public Customers searchCustomer(int id) {
        String query = "SELECT * FROM customers WHERE id = ?";
        Customers customer = new Customers();

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();

            if (rs.next()) {
                customer.setId(rs.getInt("id"));
                customer.setFull_name(rs.getString("full_name"));
                customer.setAddress(rs.getString("address"));
                customer.setTelephone(rs.getString("telephone"));
                customer.setEmail(rs.getString("email"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }

        return customer;
    }
}
