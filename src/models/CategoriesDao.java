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

public class CategoriesDao {
    //instaciamos la conexion

    ConnectionMYSQL cn = new ConnectionMYSQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    //registrar categoria
    public boolean RegisterCategoryQuery(Categories category) {
        String query = "insert into categories (name,created,updated) Values (?,?,?)";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setString(1, category.getName());
            pst.setTimestamp(2, datetime);
            pst.setTimestamp(3, datetime);
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al registrar la categoria " + e);
            return false;
        }
    }

    // listar categories
    public List listCategoriesQuery(String value) {
        List<Categories> list_categories = new ArrayList();
        String query = "select * from categories ";
        String query_search_categories = "Select * from categories where name LIKE '%" + value + "%'";

        try {
            conn = cn.getConnection();
            if (value.equalsIgnoreCase("")) {
                pst = conn.prepareStatement(query);
                rs = pst.executeQuery();
            } else {
                pst = conn.prepareStatement(query_search_categories);
                rs = pst.executeQuery();
            }
            while (rs.next()) {
                Categories category = new Categories();
                category.setId(rs.getInt("id"));
                category.setName(rs.getString("name"));

                list_categories.add(category);

            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.toString());

        }
        return list_categories;
    }

    //modificar categoria
    public boolean updateCategoryrQuery(Categories categoy) {
        String query = "update categories set name =? ,updated = ? where id =?";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            pst.setString(1, categoy.getName());
            pst.setTimestamp(2, datetime);
            pst.setInt(3, categoy.getId());
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al modificar los datos de la categoria " + e);
            return false;
        }
    }

    //eliminar categoria
    public boolean deleteCategoryQuery(int id) {

        String query = "delete from categories where id =  " + id;

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            //enviamos los parametros
            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "no se puede eliminar una categoria que tenga relacion con otra tabla");

        }
        return false;

    }

}
