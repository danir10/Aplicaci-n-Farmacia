/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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

/**
 *
 * @author Dani
 */
public class SalesDao {

    //instaciamos la conexion
    ConnectionMYSQL cn = new ConnectionMYSQL();
    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    // registrar compra
    public boolean registerSaleQuery(int customer_id, int employee_id, double total) {

        String query = "insert into sales (customer_id,employee_id,total,sales_date) Values (?,?,?,?)";

        Timestamp datetime = new Timestamp(new Date().getTime());
        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, customer_id);
            pst.setInt(2, employee_id);
            pst.setDouble(3, total);
            pst.setTimestamp(4, datetime);
            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());

        }
        return false;
    }

    // registrar los detalles de las compras
    public boolean registerSaleDetailQuery(int product_id, double sale_id, int sale_quantity, double sale_price, double sale_subtotal) {

        String query = "insert into sale_details (product_id, sale_id, sale_quantity, sale_price, sale_subtotal) Values (?,?,?,?,?)";

        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, product_id);
            pst.setDouble(2, sale_id);
            pst.setInt(3, sale_quantity);
            pst.setDouble(4, sale_price);
            pst.setDouble(5, sale_subtotal);

            pst.execute();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());

        }
        return false;
    }

    //obtener id de la venta
    public int saleId() {
        int id = 0;
        String query = "Select MAX(id) AS id from sales";

        try {

            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            rs = pst.executeQuery();
            if (rs.next()) {
                id = rs.getInt("id");
            }
            pst.execute();

        } catch (SQLException e) {
            System.err.println(e.getMessage());
            JOptionPane.showMessageDialog(null, "error al obetener el id de la venta " + e);

        }
        return id;
    }

    //listar todas las ventas realizadas
// listar todas las ventas realizadas
    public List<Sales> listAllSalesQuery() {
        List<Sales> list_sales = new ArrayList<>();

        String query = "SELECT s.id AS invoice, s.customer_id, c.full_name AS customer, "
                + "s.employee_id, e.full_name AS employee, s.total, s.sales_date "
                + "FROM sales s "
                + "INNER JOIN customers c ON s.customer_id = c.id "
                + "INNER JOIN employees e ON s.employee_id = e.id "
                + "ORDER BY s.id ASC";
        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            rs = pst.executeQuery();

            while (rs.next()) {
                Sales sale = new Sales();
                sale.setId(rs.getInt("invoice"));
                sale.setCustomer_id(rs.getInt("customer_id"));
                sale.setCustomer_name(rs.getString("customer"));

                // ATENCIÓN AQUÍ: Debes usar rs.getInt("employee_id")
                sale.setEmployee_id(rs.getInt("employee_id"));

                sale.setEmployee_name(rs.getString("employee"));
                sale.setTotal_to_pay(rs.getDouble("total"));
                sale.setSale_date(rs.getString("sales_date"));

                list_sales.add(sale);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return list_sales;
    }

    // Listar ventas para imprimir facturas
// Listar detalles de ventas para la factura
// Listar detalles de ventas para la factura/tabla de detalles
    public List<SaleDetail> listSaleDetailQuery(int id) {
        List<SaleDetail> list_sales = new ArrayList<>();

        // Agregamos sa.customer_id y sa.employee_id a la consulta
        String query = "SELECT sade.id, sade.sale_quantity, sade.sale_price, sade.sale_subtotal, "
                + "pro.name AS product_name, sa.sales_date, sa.customer_id, sa.employee_id, "
                + "cu.full_name AS customer_name, em.full_name AS employee_name "
                + "FROM sale_details sade "
                + "INNER JOIN sales sa ON sade.sale_id = sa.id "
                + "INNER JOIN products pro ON sade.product_id = pro.id "
                + "INNER JOIN customers cu ON sa.customer_id = cu.id "
                + "INNER JOIN employees em ON sa.employee_id = em.id "
                + "WHERE sade.sale_id = ?";

        try {
            conn = cn.getConnection();
            pst = conn.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();

            while (rs.next()) {
                SaleDetail item = new SaleDetail();
                item.setId(rs.getInt("id"));
                item.setProduct_name(rs.getString("product_name"));
                item.setSale_quantity(rs.getInt("sale_quantity"));
                item.setSale_price(rs.getDouble("sale_price"));
                item.setSale_subtotal(rs.getDouble("sale_subtotal"));

                // --- CAMPOS NUEVOS Y CORREGIDOS ---
                item.setCustomer_id(rs.getInt("customer_id"));     // ID del cliente
                item.setEmployee_id(rs.getInt("employee_id"));     // ID del empleado
                item.setCustomer_name(rs.getString("customer_name"));
                item.setEmployee_name(rs.getString("employee_name"));
                item.setSale_date(rs.getString("sales_date"));

                list_sales.add(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }

        return list_sales;
    }
}
