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

public class ProductsDao {

    //instaciamos la conexion
    ConnectionMYSQL cn = new ConnectionMYSQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    //registrar producto
    public boolean RegisterProductQuery(Products product) {
        String query = "insert into products (code,name,description,unit_price,created,updated,category_id) Values (?,?,?,?,?,?,?)";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, product.getCode());
            pst.setString(2, product.getName());
            pst.setString(3, product.getDescription());
            pst.setDouble(4, product.getUnit_price());
            pst.setTimestamp(5, datetime);
            pst.setTimestamp(6, datetime);
            pst.setInt(7, product.getCategory_id());
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al registrar el producto " + e);
            return false;
        }
    }

    // listar productos
    public List listProdructsQuery(String value) {
        List<Products> list_products = new ArrayList();
        String query = "Select pro.*, ca.name as category_name from products pro, categories ca where pro.category_id = ca.id";
        String query_search_product = "Select pro.*, ca.name as category_name from products pro INNER JOIN  categories ca on pro.category_id = ca.id where pro.name like '%" + value + "%'";

        try {
            conn = cn.getConnection();
            if (value.equalsIgnoreCase("")) {
                pst = conn.prepareStatement(query);
                rs = pst.executeQuery();
            } else {
                pst = conn.prepareStatement(query_search_product);
                rs = pst.executeQuery();
            }
            while (rs.next()) {
                Products product = new Products();
                product.setId(rs.getInt("id"));
                product.setCode(rs.getInt("code"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setUnit_price(rs.getDouble("unit_price"));
                product.setProduct_quantity(rs.getInt("product_quantity"));
                product.setCategory_name(rs.getString("category_name"));

                list_products.add(product);

            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.toString());

        }
        return list_products;
    }

    //modificar producto
    public boolean updateProductQuery(Products product) {
        String query = "update products set code =? , name =?,description =?, unit_price =?, updated = ?, category_id =? where id =?";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            pst.setInt(1, product.getCode());
            pst.setString(2, product.getName());
            pst.setString(3, product.getDescription());
            pst.setDouble(4, product.getUnit_price());
            pst.setTimestamp(5, datetime);
            pst.setInt(6, product.getCategory_id());
            pst.setInt(7, product.getId());
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al modificar los datos del producto " + e);
            return false;
        }
    }

    //eliminar producto
    public boolean deleteProductQuery(int id) {

        String query = "delete from products where id =  " + id;

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            //enviamos los parametros
            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "no se puede eliminar un producto que tenga relacion con otra tabla");

        }
        return false;

    }

    //buscar prodcuto
    public Products searchProduct(int id) {

        String query = "SELECT pro.*, ca.name AS category_name "
                + "FROM products pro "
                + "INNER JOIN categories ca ON pro.category_id = ca.id "
                + "WHERE pro.id = ?";

        Products product = new Products();

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            // AQUÍ estaba el error
            pst.setInt(1, id);

            rs = pst.executeQuery();

            if (rs.next()) {

                product.setId(rs.getInt("id"));
                product.setCode(rs.getInt("code"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setUnit_price(rs.getDouble("unit_price"));
                product.setCategory_id(rs.getInt("category_id"));
                product.setCategory_name(rs.getString("category_name"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }

        return product;
    }

    //uscar producto por codigo
    public Products searchCode(int code) {
        String query = "SELECT * FROM products WHERE code = ?";
        Products product = new Products();

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, code);
            rs = pst.executeQuery();

            if (rs.next()) {
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                // ASEGÚRATE DE USAR EXACTAMENTE LOS NOMBRES DE LA BD
                product.setUnit_price(rs.getDouble("unit_price")); // Si en BD se llama price, cambia a "price"
                product.setProduct_quantity(rs.getInt("product_quantity")); // Si en BD se llama stock, cambia a "stock"
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }

        return product;
    }

    // traer la cantidad de productos
    public Products searchId(int id) {

        String query = "Select pro.product_quantity , pro.name from products pro where pro.code = ?";

        Products product = new Products();

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, id);
            //enviamos los parametros
            rs = pst.executeQuery();

            if (rs.next()) {
                product.setProduct_quantity(rs.getInt("product_quantity"));

            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());

        }
        return product;

    }

    //actualizar stock
    public boolean UpdateStockQuery(int amount, int product_id) {
        String query = "UPDATE products SET product_quantity = product_quantity - ? WHERE id = ?";

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            pst.setInt(1, amount);
            pst.setInt(2, product_id);

            int rows = pst.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }
}
