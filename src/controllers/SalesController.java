package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import models.Customers;
import models.CustomersDao;
import static models.EmployeesDao.id_user;
import static models.EmployeesDao.rol_user;
import models.Products;
import models.ProductsDao;
import models.Sales;
import models.SalesDao;
import views.Print;
import views.SalesPrint;
import views.SystemView;

/**
 *
 * @author Dani
 */
public class SalesController implements ActionListener, MouseListener, KeyListener {

    private Sales sale;
    private SalesDao saleDao;
    private SystemView views;
    Products product = new Products();
    ProductsDao productDao = new ProductsDao();
    Customers customer = new Customers();
    CustomersDao customerDao = new CustomersDao();

    private int item = 0;
    int employee_id = id_user;
    String rol = rol_user;

    DefaultTableModel model = new DefaultTableModel();
    DefaultTableModel temp;

    public SalesController(Sales sale, SalesDao saleDao, SystemView views) {
        this.sale = sale;
        this.saleDao = saleDao;
        this.views = views;
        this.views.txt_sale_product_code.addKeyListener(this);
        this.views.txt_sale_price.addKeyListener(this);
        this.views.txt_sale_product_name.addKeyListener(this);
        this.views.txt_sale_subtotal.addKeyListener(this);
        this.views.txt_sale_quantity.addKeyListener(this);
        this.views.txt_sale_stock.addKeyListener(this);
        this.views.txt_sale_customer_id.addKeyListener(this);
        this.views.txt_sale_customer_name.addKeyListener(this);
        this.views.txt_sale_total_to_pay.addKeyListener(this);
        this.views.jLabelSales.addMouseListener(this);

        //boton agregar
        this.views.btn_add_product_sale.addActionListener(this);
        //boton vender
        this.views.btn_confirm_sale.addActionListener(this);
        //boton eliminar
        this.views.btn_remove_sale.addActionListener(this);
        //boton nuevo
        this.views.btn_new_sale.addActionListener(this);

        listAllSales();

    }

    private void insertSale() {

        int customer_id = Integer.parseInt(views.txt_sale_customer_id.getText());

        int id = id_user;

        double total = Double.parseDouble(views.txt_sale_total_to_pay.getText());

        if (saleDao.registerSaleQuery(customer_id, employee_id, total)) {

            Products product = new Products();

            ProductsDao productDao = new ProductsDao();

            int sale_id = saleDao.saleId();

            // registerPurchaseDetailQuery();
            for (int i = 0; i < views.sales_table.getRowCount(); i++) {

                int product_id = Integer.parseInt(views.sales_table.getValueAt(i, 0).toString());

                int sale_quantity = Integer.parseInt(views.sales_table.getValueAt(i, 2).toString());

                double sale_price = Double.parseDouble(views.sales_table.getValueAt(i, 3).toString());

                double sale_subtotal = sale_quantity * sale_price;

                saleDao.registerSaleDetailQuery(product_id, sale_id, sale_quantity, sale_price, sale_subtotal);

                //Traer la cantidad de productos
                product = productDao.searchId(product_id);

                //Obtener cantidad actual y restar la cantidad comprada
                //int amount = product.getProduct_quantity() - sale_quantity;

                productDao.UpdateStockQuery(sale_quantity, product_id);

            }

            JOptionPane.showMessageDialog(null, "Venta generada");

            cleanTableTemp();

            cleanAllFieldsSales();
            
            SalesPrint print = new SalesPrint(sale_id);
            print.setVisible(true);

        }

    }

    //Listar todas las ventas
public void listAllSales() {

    if (rol.equals("Administrador")) {

        List<Sales> list = saleDao.listAllSalesQuery();
        model = (DefaultTableModel) views.table_all_sales.getModel();
        
        model.setRowCount(0); // Limpiar tabla

        // 6 columnas según la interfaz actual
        Object[] row = new Object[6];

        for (int i = 0; i < list.size(); i++) {


            row[0] = list.get(i).getId(); // 
            row[1] = list.get(i).getCustomer_id();  
            row[2] = list.get(i).getEmployee_name();  
            row[3] = list.get(i).getTotal_to_pay();   
            row[4] = list.get(i).getSale_date();    

            model.addRow(row);
        }

        views.table_all_sales.setModel(model);
    }
}

    //Calcular total a pagar tabla de ventas
    private void calculateSales() {

        double total = 0.00;

        int numRow = views.sales_table.getRowCount();

        for (int i = 0; i < numRow; i++) {

            total = total + Double.parseDouble(String.valueOf(views.sales_table.getValueAt(i, 3)));

        }

        views.txt_sale_total_to_pay.setText("" + total);

    }

    //Limpiar tabla
    public void cleanTable() {

        for (int i = 0; i < model.getRowCount(); i++) {

            model.removeRow(i);

            i = i - 1;

        }

    }

    //Limpiar tabla temporal
    public void cleanTableTemp() {

        for (int i = 0; i < temp.getRowCount(); i++) {

            temp.removeRow(i);

            i = i - 1;

        }

    }

    // Limpiar algunos campos
    public void cleanFieldsSales() {

        views.txt_sale_product_code.setText("");

        views.txt_sale_product_name.setText("");

        views.txt_sale_quantity.setText("");

        views.txt_sale_product_id.setText("");

        views.txt_sale_price.setText("");

        views.txt_sale_subtotal.setText("");

        views.txt_sale_stock.setText("");

    }

    //Limpiar todos los campos
    public void cleanAllFieldsSales() {

        views.txt_sale_product_code.setText("");

        views.txt_sale_product_name.setText("");

        views.txt_sale_quantity.setText("");

        views.txt_sale_product_id.setText("");

        views.txt_sale_price.setText("");

        views.txt_sale_subtotal.setText("");

        views.txt_sale_customer_id.setText("");

        views.txt_sale_customer_name.setText("");

        views.txt_sale_total_to_pay.setText("");

        views.txt_sale_stock.setText("");

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == views.btn_confirm_sale) {
            insertSale();
        } else if (e.getSource() == views.btn_new_sale) {
            cleanAllFieldsSales();
            cleanTableTemp();
        } else if (e.getSource() == views.btn_remove_sale) {
            model = (DefaultTableModel) views.sales_table.getModel();
            model.removeRow(views.sales_table.getSelectedRow());
            calculateSales();
            views.txt_sale_product_code.requestFocus();
        } else if (e.getSource() == views.btn_add_product_sale) { // Corregido aquí
            if ("".equals(views.txt_sale_quantity.getText()) || "".equals(views.txt_sale_price.getText())) {
                JOptionPane.showMessageDialog(null, "Ingrese cantidad y seleccione un producto válido");
                return;
            }

            int amount = Integer.parseInt(views.txt_sale_quantity.getText());
            String product_name = views.txt_sale_product_name.getText();
            double price = Double.parseDouble(views.txt_sale_price.getText());
            int sale_id = Integer.parseInt(views.txt_sale_product_id.getText());
            double subtotal = amount * price;
            int stock = Integer.parseInt(views.txt_sale_stock.getText());
            String full_name = views.txt_sale_customer_name.getText();

            if (stock >= amount) {
                item = item + 1;
                temp = (DefaultTableModel) views.sales_table.getModel();

                for (int i = 0; i < views.sales_table.getRowCount(); i++) {
                    if (views.sales_table.getValueAt(i, 1).equals(views.txt_sale_product_name.getText())) {
                        JOptionPane.showMessageDialog(null, "El producto ya está registrado en la tabla de ventas");
                        return;
                    }
                }

                Object[] obj = new Object[6];
                obj[0] = sale_id;
                obj[1] = product_name;
                obj[2] = amount;
                obj[3] = price;
                obj[4] = stock;
                obj[5] = full_name;

                temp.addRow(obj);
                views.sales_table.setModel(temp);
                calculateSales();
                cleanFieldsSales();
                views.txt_sale_product_code.requestFocus();
            } else {
                JOptionPane.showMessageDialog(null, "Stock no disponible");
            }
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {

        if (e.getSource() == views.jLabelSales) {

            views.jtabbedPane10.setSelectedIndex(2);

        } else if (e.getSource() == views.JlabelReports) {

            if (rol.equals("Administrador")) {

                views.jtabbedPane10.setSelectedIndex(7);

                listAllSales();

            } else {

                views.jtabbedPane10.setEnabledAt(7, false);

                views.JlabelReports.setEnabled(false);

                JOptionPane.showMessageDialog(null, "No tiene privilegios de administrador para acceder a esta vista");

            }

        }

    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        // Buscar Producto al presionar Enter en el campo de código
        if (e.getSource() == views.txt_sale_product_code) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                if (!"".equals(views.txt_sale_product_code.getText())) {
                    int code = Integer.parseInt(views.txt_sale_product_code.getText());
                    product = productDao.searchCode(code);

                    if (product.getName() != null) {
                        views.txt_sale_product_name.setText(product.getName());
                        views.txt_sale_product_id.setText("" + product.getId());
                        views.txt_sale_stock.setText("" + product.getProduct_quantity());
                        views.txt_sale_price.setText("" + product.getUnit_price());

                        // Determinar la cantidad para calcular SubTotal inicial
                        int qty = 1;
                        if (!views.txt_sale_quantity.getText().equals("")) {
                            qty = Integer.parseInt(views.txt_sale_quantity.getText());
                        } else {
                            views.txt_sale_quantity.setText("1");
                        }

                        // Calcular Subtotal
                        double subtotal = qty * product.getUnit_price();
                        views.txt_sale_subtotal.setText("" + subtotal);

                        views.txt_sale_quantity.requestFocus();
                    } else {
                        JOptionPane.showMessageDialog(null, "No existe ningún producto con ese código");
                        cleanFieldsSales();
                        views.txt_sale_product_code.requestFocus();
                    }
                }
            }
        }

            // Buscar Cliente al presionar Enter en el campo de Cédula/ID
            if (e.getSource() == views.txt_sale_customer_id) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (!"".equals(views.txt_sale_customer_id.getText())) {
                        int customer_id = Integer.parseInt(views.txt_sale_customer_id.getText());
                        customer = customerDao.searchCustomer(customer_id);

                        if (customer.getFull_name() != null) {
                            views.txt_sale_customer_name.setText(customer.getFull_name());
                            views.btn_add_product_sale.requestFocus();
                        } else {
                            views.txt_sale_customer_name.setText("");
                            JOptionPane.showMessageDialog(null, "No existe ningún cliente registrado con ese ID");
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Ingrese la cédula o ID del cliente");
                    }
                }
            }
        }

        @Override
        public void keyReleased
        (KeyEvent e
        
            ) {
        if (e.getSource() == views.txt_sale_quantity) {
                if (!views.txt_sale_quantity.getText().equals("") && !views.txt_sale_price.getText().equals("")) {
                    try {
                        int quantity = Integer.parseInt(views.txt_sale_quantity.getText());
                        double price = Double.parseDouble(views.txt_sale_price.getText());
                        views.txt_sale_subtotal.setText("" + (quantity * price));
                    } catch (NumberFormatException ex) {
                        views.txt_sale_subtotal.setText("0.0");
                    }
                } else {
                    views.txt_sale_subtotal.setText("0.0");
                }
            }
        }

    }
