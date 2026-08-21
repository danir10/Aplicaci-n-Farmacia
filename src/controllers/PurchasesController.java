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
import models.DynamicCombobox;
import static models.EmployeesDao.id_user;
import static models.EmployeesDao.rol_user;
import models.Products;
import models.ProductsDao;
import models.Purchases;
import models.PurchasesDao;
import views.Print;
import views.SystemView;

public class PurchasesController implements KeyListener, ActionListener, MouseListener {

    private Purchases purchase;
    private PurchasesDao purchase_dao;
    private SystemView views;
    private int getIdSupplier = 0;
    private int item = 0;
    Products product = new Products();
    ProductsDao product_dao = new ProductsDao();
    String rol = rol_user;
    DefaultTableModel model = new DefaultTableModel();
    DefaultTableModel temp;

    public PurchasesController(Purchases purchase, PurchasesDao purchase_dao, SystemView views) {
        this.purchase = purchase;
        this.purchase_dao = purchase_dao;
        this.views = views;
        this.views.txt_purchase_product_code.addKeyListener(this);
        this.views.txt_purchase_prise.addKeyListener(this);
        this.views.txt_purchases_amount.addKeyListener(this);
        //boton registrar
        this.views.btn_add_product_to_buy.addActionListener(this);
        //boton comprar
        this.views.btn_confirm_purchase.addActionListener(this);
        //boton eliminar compra
        this.views.btn_remove_purchase.addActionListener(this);
        //boton nuevo
        this.views.btn_new_purchase.addActionListener(this);
        //label del menu
        this.views.JlabelPurchases.addMouseListener(this);
        this.views.JlabelReports.addMouseListener(this);
        listallPurchases();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == views.btn_add_product_to_buy) {

            DynamicCombobox supplier_cmb
                    = (DynamicCombobox) views.cmb_purchase_supplier.getSelectedItem();

            int supplier_id = supplier_cmb.getId();

            // Si es el primer producto, guardamos el proveedor
            if (getIdSupplier == 0) {
                getIdSupplier = supplier_id;
            }

            // Si ya había un proveedor y es diferente, no permitimos agregarlo
            if (getIdSupplier != supplier_id) {
                JOptionPane.showMessageDialog(
                        null,
                        "No puedes realizar una misma compra a varios proveedores"
                );
                return;
            }

            int amount = Integer.parseInt(
                    views.txt_purchases_amount.getText()
            );

            String product_name
                    = views.txt_purchase_product_name.getText();

            double price = Double.parseDouble(
                    views.txt_purchase_prise.getText()
            );

            int purchase_id = Integer.parseInt(
                    views.txt_purchase_id.getText()
            );

            String supplier_name
                    = views.cmb_purchase_supplier.getSelectedItem().toString();

            if (amount > 0) {

                temp = (DefaultTableModel) views.purchase_table.getModel();

                // Comprobar si el producto ya está en la tabla
                for (int i = 0; i < views.purchase_table.getRowCount(); i++) {

                    if (views.purchase_table
                            .getValueAt(i, 1)
                            .equals(product_name)) {

                        JOptionPane.showMessageDialog(
                                null,
                                "El producto ya está registrado en la tabla compras"
                        );

                        return;
                    }
                }

                ArrayList list = new ArrayList();

                item = 1;

                list.add(item);
                list.add(purchase_id);
                list.add(product_name);
                list.add(amount);
                list.add(price);
                list.add(amount * price);
                list.add(supplier_name);

                Object[] obj = new Object[6];

                obj[0] = list.get(1);
                obj[1] = list.get(2);
                obj[2] = list.get(3);
                obj[3] = list.get(4);
                obj[4] = list.get(5);
                obj[5] = list.get(6);

                temp.addRow(obj);

                views.purchase_table.setModel(temp);

                clearFields();

                views.cmb_purchase_supplier.setEditable(false);

                views.txt_purchase_product_code.requestFocus();

                calcularPurchase();
            }
        } else if (e.getSource() == views.btn_confirm_purchase) {
            insertPurchase();
        } else if (e.getSource() == views.btn_remove_purchase) {
            model = (DefaultTableModel) views.purchase_table.getModel();
            model.removeRow(views.purchase_table.getSelectedRow());
            calcularPurchase();
            views.txt_purchase_product_code.requestFocus();
        } else if (e.getSource() == views.btn_new_purchase) {
            cleanTableTemp();
            clearFields();
        }
    }

    private void insertPurchase() {
        double total = Double.parseDouble(views.txt_purchase_total_to_pay.getText());
        int employee_id = id_user;
        if (purchase_dao.RegisterPurchaseQuery(getIdSupplier, employee_id, total)) {
            int purchase_id = purchase_dao.purchaseId();
            for (int i = 0; i < views.purchase_table.getRowCount(); i++) {
                int product_id = Integer.parseInt(views.purchase_table.getValueAt(i, 0).toString());
                int purchase_amount = Integer.parseInt(views.purchase_table.getValueAt(i, 2).toString());
                double purchase_price = Double.parseDouble(views.purchase_table.getValueAt(i, 3).toString());
                double purchase_subtotal = purchase_price * purchase_amount;

                //registar los detalles de la compra
                purchase_dao.RegisterPurchaseDetailtQuery(purchase_id, purchase_price, purchase_amount, purchase_subtotal, product_id);
                //traer la cantidad de produc tos
                product = product_dao.searchId(product_id);
                int amount = product.getProduct_quantity() + purchase_amount;
                product_dao.UpdateStockQuery(amount, product_id);
            }
            cleanTableTemp();

            JOptionPane.showMessageDialog(null, "Compra realizada con exito");
            clearFields();
            Print print = new Print(purchase_id);
            print.setVisible(true);
        }
    }

    //metodo para listar las compras realizadas
    public void listallPurchases() {
        if (rol.equals("Administrador") || rol.equals("Auxliar")) {
            List<Purchases> list = purchase_dao.listAllPurchasesQuery();
            model = (DefaultTableModel) views.table_all_purchases.getModel();
            Object[] row = new Object[4];
            //recorremos
            for (int i = 0; i < list.size(); i++) {
                row[0] = list.get(i).getId();
                row[1] = list.get(i).getSupplier_name_product();
                row[2] = list.get(i).getTotal();
                row[3] = list.get(i).getCreated();

                model.addRow(row);

            }
            views.table_all_purchases.setModel(model);
        }
    }

    //limpiamos la tabla temp
    public void cleanTableTemp() {
        for (int i = 0; i < temp.getRowCount(); i++) {
            temp.removeRow(i);
            i = i - 1;
        }
    }

    //limpiamos la tabla 
    public void cleanTable() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.removeRow(i);
            i = i - 1;
        }
    }

    private void clearFields() {
        views.txt_purchase_product_name.setText("");
        views.txt_purchase_prise.setText("");
        views.txt_purchases_amount.setText("");
        views.txt_purchase_product_code.setText("");
        views.txt_purchase_subtotal.setText("");
        views.txt_purchase_id.setText("");
        views.txt_purchase_total_to_pay.setText("");
    }

    public void calcularPurchase() {
        double total = 0.00;
        int numRow = views.purchase_table.getRowCount();
        for (int i = 0; i < numRow; i++) {
            total = total + Double.parseDouble(String.valueOf(views.purchase_table.getValueAt(i, 4)));

        }
        views.txt_purchase_total_to_pay.setText("" + total);
    }

    @Override
    public void keyTyped(KeyEvent e
    ) {

    }

    @Override
    public void keyPressed(KeyEvent e
    ) {

        if (e.getSource() == views.txt_purchase_product_code) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                if (views.txt_purchase_product_code.getText().equals("")) {
                    JOptionPane.showMessageDialog(null, "Ingrese el codigo para comprar");
                } else {
                    int id = Integer.parseInt(views.txt_purchase_product_code.getText());
                    product = product_dao.searchCode(id);
                    views.txt_purchase_product_name.setText(product.getName());
                    views.txt_purchase_id.setText("" + product.getId());
                    views.txt_purchases_amount.requestFocus();
                }
            }
        }

    }

    private void calcularSubtotal() {

        try {

            if (views.txt_purchases_amount.getText().trim().isEmpty()
                    || views.txt_purchase_prise.getText().trim().isEmpty()) {

                views.txt_purchase_subtotal.setText("0.0");
                return;
            }

            int quantity = Integer.parseInt(
                    views.txt_purchases_amount.getText().trim()
            );

            double price = Double.parseDouble(
                    views.txt_purchase_prise.getText().trim()
            );

            double subtotal = quantity * price;

            views.txt_purchase_subtotal.setText(
                    String.valueOf(subtotal)
            );

        } catch (NumberFormatException ex) {

            views.txt_purchase_subtotal.setText("0.0");
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getSource() == views.txt_purchase_prise
                || e.getSource() == views.txt_purchases_amount) {

            calcularSubtotal();
        }

    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == views.JlabelPurchases) {
            if (rol.equals("Administrador")) {

                views.jtabbedPane10.setSelectedIndex(1);
                cleanTable();
            } else {
                views.jtabbedPane10.setEnabledAt(1, false);
                views.JlabelPurchases.setEnabled(false);
                JOptionPane.showMessageDialog(null, "no tienes permisos");
            }
        } else if (e.getSource() == views.JlabelReports) {
            views.jtabbedPane10.setSelectedIndex(7);
            cleanTable();
            listallPurchases();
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

}
