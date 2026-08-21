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

public class SuppliersDao {

    //instaciamos la conexion
    ConnectionMYSQL cn = new ConnectionMYSQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    //registrar proveedor
    public boolean RegisterSupplierQuery(Suppliers supplier) {
        String query = "insert into suppliers (name,description,address,telephone,email,city,created,updated) Values (?,?,?,?,?,?,?,?)";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setString(1, supplier.getName());
            pst.setString(2, supplier.getDescription());
            pst.setString(3, supplier.getAddress());
            pst.setString(4, supplier.getTelephone());
            pst.setString(5, supplier.getEmail());
            pst.setString(6, supplier.getCity());
            pst.setTimestamp(7, datetime);
            pst.setTimestamp(8, datetime);
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al registrar el proveedor " + e);
            return false;
        }
    }

    // listar empleados
    public List listSuppliersQuery(String value) {
        List<Suppliers> list_supplier = new ArrayList();
        String query = "select * from suppliers ";
        String query_search_supplier = "Select * from suppliers where name LIKE '%" + value + "%'";

        try {
            conn = cn.getConnection();
            if (value.equalsIgnoreCase("")) {
                pst = conn.prepareStatement(query);
               rs = pst.executeQuery();
            } else {
                pst = conn.prepareStatement(query_search_supplier);
                rs = pst.executeQuery();
            }
            while (rs.next()) {
                Suppliers supplier = new Suppliers();
                supplier.setId(rs.getInt("id"));
                supplier.setName(rs.getString("name"));
                supplier.setDescription(rs.getString("description"));
                supplier.setAddress(rs.getString("address"));
                supplier.setTelephone(rs.getString("telephone"));
                supplier.setEmail(rs.getString("email"));
                supplier.setCity(rs.getString("city"));

                list_supplier.add(supplier);

            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.toString());

        }
        return list_supplier;
    }

    //modificar proveedor
    public boolean updateSupplierQuery(Suppliers supplier) {
        String query = "update suppliers set name =? ,description =?,address =?,telephone=?,email=?,city=?,updated = ? where id =?";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            pst.setString(1, supplier.getName());
            pst.setString(2, supplier.getDescription());
            pst.setString(3, supplier.getAddress());
            pst.setString(4, supplier.getTelephone());
            pst.setString(5, supplier.getEmail());
            pst.setString(6, supplier.getCity());
            pst.setTimestamp(7, datetime);
            pst.setInt(8, supplier.getId());
             pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al modificar los datos del proveedor " + e);
            return false;
        }
    }

    //eliminar proveedor
    public boolean deleteSupplierQuery(int id) {

        String query = "delete from suppliers where id =  " + id;

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            //enviamos los parametros
            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "no se puede eliminar un proveedor que tenga relacion con otra tabla");

        }
        return false;

    }
}
