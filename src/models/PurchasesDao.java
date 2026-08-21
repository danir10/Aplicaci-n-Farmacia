package models;

import java.sql.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

public class PurchasesDao {

    //instaciamos la conexion
    ConnectionMYSQL cn = new ConnectionMYSQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    //registrar producto
    public boolean RegisterPurchaseQuery(int supplier_id, int employee_id, double total) {
        String query = "insert into purchases (supplier_id,employe_id,total, created) Values (?,?,?,?)";

        System.out.println(supplier_id);
        System.out.println(employee_id);
        System.out.println(total);
        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, supplier_id);
            pst.setInt(2, employee_id);
            pst.setDouble(3, total);
            pst.setTimestamp(4, datetime);
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al registrar la compra " + e);
            return false;
        }
    }

    //registrar detalles de la compora
    public boolean RegisterPurchaseDetailtQuery(int purchase_id, double purchase_price, int purchase_amount, double purchase_subtotal, int product_id) {
        String query = "insert into purchase_details (purchase_id,purchase_price,purchase_amount,purchase_subtotal,product_id) Values (?,?,?,?,?)";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, purchase_id);
            pst.setDouble(2, purchase_price);
            pst.setInt(3, purchase_amount);
            pst.setDouble(4, purchase_subtotal);
            pst.setInt(5, product_id);
            pst.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "error al registrar los detalles de la compra " + e);
            return false;
        }
    }

    //obtener id de la compra
    public int purchaseId() {
        int id = 0;
        String query = "SELECT MAX(id) AS id FROM purchases";

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);

            rs = pst.executeQuery();

            if (rs.next()) {
                id = rs.getInt("id");
            }

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return id;
    }

    //listar todas las compras realizadas
    public List listAllPurchasesQuery() {
        List<Purchases> list_purchase = new ArrayList();
        String query = "Select pu.*, su.name AS supplier_name from purchases pu, suppliers su "
                + "where pu.supplier_id = su.id Order by pu.id asc";
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            rs = pst.executeQuery();
            while (rs.next()) {
                Purchases purchase = new Purchases();
                purchase.setId(rs.getInt("id"));
                purchase.setSupplier_name_product(rs.getString("supplier_name"));
                purchase.setTotal(rs.getDouble("total"));
                purchase.setCreated(rs.getString("created"));

                list_purchase.add(purchase);

            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());

        }
        return list_purchase;
    }

    //listar compras para imprimir facturas
    public List listPurchaseDetailQuery(int id) {
        List<Purchases> list_purchases = new ArrayList();
        String query = "SELECT pu.id, pu.created, pude.purchase_price, "
                + "pude.purchase_amount, pude.purchase_subtotal, "
                + "su.name AS supplier_name, "
                + "pro.name AS product_name, "
                + "em.full_name "
                + "FROM purchases pu "
                + "INNER JOIN purchase_details pude ON pu.id = pude.purchase_id "
                + "INNER JOIN products pro ON pude.product_id = pro.id "
                + "INNER JOIN suppliers su ON pu.supplier_id = su.id "
                + "INNER JOIN employees em ON pu.employe_id = em.id "
                + "WHERE pu.id = ?";
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();
            while (rs.next()) {

                Purchases purchase = new Purchases();

                purchase.setId(rs.getInt("id"));
                purchase.setProduct_name(rs.getString("product_name"));
                purchase.setPurchase_amount(rs.getInt("purchase_amount"));
                purchase.setPurchase_price(rs.getDouble("purchase_price"));
                purchase.setPurchase_subtotal(rs.getDouble("purchase_subtotal"));
                purchase.setSupplier_name_product(rs.getString("supplier_name"));
                purchase.setCreated(rs.getString("created"));
                purchase.setPurcharser(rs.getString("full_name"));

                list_purchases.add(purchase);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());

        }
        return list_purchases;
    }
}
