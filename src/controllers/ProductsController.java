package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import models.DynamicCombobox;
import static models.EmployeesDao.rol_user;
import models.Products;
import models.ProductsDao;
import views.SystemView;

public class ProductsController implements ActionListener, MouseListener, KeyListener {

    private Products product;
    private ProductsDao product_dao;
    private SystemView views;
    String rol = rol_user;
    DefaultTableModel model = new DefaultTableModel();

    public ProductsController(Products product, ProductsDao product_dao, SystemView views) {
        this.product = product;
        this.product_dao = product_dao;
        this.views = views;
        //boton registrar
        this.views.btn_register_product.addActionListener(this);
        //boton modificar
        this.views.btn_update_product.addActionListener(this);
        //boton eliminar
        this.views.btn_delete_product.addActionListener(this);
        //boton cancelar
        this.views.btn_cancel_product.addActionListener(this);
        //tabla
        this.views.product_table.addMouseListener(this);
        //buscar
        this.views.txt_search_product.addKeyListener(this);
        
        this.views.JlabelProdructs.addMouseListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == views.btn_register_product) {
            if (views.txt_product_code.getText().equals("")
                    || views.txt_product_name.getText().equals("")
                    || views.txt_product_description.getText().equals("")
                    || views.txt_product_unit_price.getText().equals("")
                    || views.cmb_product_category.getSelectedItem().toString().equals("")) {
                JOptionPane.showMessageDialog(null, "todos los campos son obligatorios");
            } else {
                product.setCode(Integer.parseInt(views.txt_product_code.getText()));
                product.setName(views.txt_product_name.getText().trim());
                product.setDescription(views.txt_product_description.getText().trim());
                product.setUnit_price(Double.parseDouble(views.txt_product_unit_price.getText().trim()));
                DynamicCombobox category_id = (DynamicCombobox) views.cmb_product_category.getSelectedItem();
                product.setCategory_id(category_id.getId());

                if (product_dao.RegisterProductQuery(product)) {
                    JOptionPane.showMessageDialog(null, "producto registrado correctamente");
                    clearFields();
                    CleanTable();
                    listAllProducts();

                } else {
                    JOptionPane.showMessageDialog(null, "Ha ocurido un error al registrar el producto");
                }
            }
        } else if (e.getSource() == views.btn_update_product) {
            if (views.txt_product_code.getText().equals("")
                    || views.txt_product_name.getText().equals("")
                    || views.txt_product_description.getText().equals("")
                    || views.txt_product_unit_price.getText().equals("")
                    || views.cmb_product_category.getSelectedItem().toString().equals("")) {
                JOptionPane.showMessageDialog(null, "todos los campos son obligatorios");
            } else {
                product.setCode(Integer.parseInt(views.txt_product_code.getText()));
                product.setName(views.txt_product_name.getText().trim());
                product.setDescription(views.txt_product_description.getText().trim());
                product.setUnit_price(Double.parseDouble(views.txt_product_unit_price.getText().trim()));
                //obtenemos el id de la categoria
                DynamicCombobox category_id = (DynamicCombobox) views.cmb_product_category.getSelectedItem();
                product.setCategory_id(category_id.getId());
                //pasar id al metodo
                product.setId(Integer.parseInt(views.txt_product_id.getText()));

                if (product_dao.updateProductQuery(product)) {
                    JOptionPane.showMessageDialog(null, "producto Modificado correctamente");
                    clearFields();
                    CleanTable();
                    listAllProducts();

                } else {
                    JOptionPane.showMessageDialog(null, "Ha ocurido un error al modificar el producto");
                }

            }
        }else if (e.getSource()== views.btn_delete_product){
             int row = views.product_table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "debes seleccionar un producto para eliminar");
            } else {
                int id = Integer.parseInt(views.product_table.getValueAt(row, 0).toString());
                int question = JOptionPane.showConfirmDialog(null, "¿Quieres eliminar este producto?");
                if (question == 0 && product_dao.deleteProductQuery(id)!= false) {
                    CleanTable();
                    clearFields();
                    views.btn_register_product.setEnabled(true);
                    listAllProducts();
                    JOptionPane.showMessageDialog(null, "producto eliminado correctamente");
                }
            }
        } else if (e.getSource() == views.btn_cancel_product) {
            clearFields();
            views.btn_register_product.setEnabled(true);

        
        }

    }

    private void clearFields() {
        views.txt_product_code.setText("");
        views.txt_product_name.setText("");
        views.txt_product_id.setText("");
        views.txt_product_description.setText("");
        views.txt_product_unit_price.setText("");
        views.cmb_product_category.setSelectedIndex(0);
    }

    public void CleanTable() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.removeRow(i);
            i = i - 1;
        }
    }

    //listar productos
    public void listAllProducts() {

        if (rol.equals("Administrador") || rol.equals("Auxiliar")) {

            List<Products> list
                    = product_dao.listProdructsQuery(
                            views.txt_search_product.getText()
                    );

            model = (DefaultTableModel) views.product_table.getModel();

            // Limpiar tabla
            model.setRowCount(0);

            for (int i = 0; i < list.size(); i++) {

                Object[] row = new Object[7];

                row[0] = list.get(i).getId();
                row[1] = list.get(i).getCode();
                row[2] = list.get(i).getName();
                row[3] = list.get(i).getDescription();
                row[4] = list.get(i).getUnit_price();
                row[5] = list.get(i).getProduct_quantity();
                row[6] = list.get(i).getCategory_name();

                model.addRow(row);
            }

            views.product_table.setModel(model);

            if (rol.equals("Auxiliar")) {

                views.btn_register_product.setEnabled(false);
                views.btn_update_product.setEnabled(false);
                views.btn_delete_product.setEnabled(false);
                views.btn_cancel_product.setEnabled(false);

                views.txt_product_code.setEnabled(false);
                views.txt_product_description.setEnabled(false);
                views.txt_product_id.setEditable(false);
                views.txt_product_name.setEditable(false);
                views.txt_product_unit_price.setEditable(false);
            }
        }
    }
    @Override
    public void mouseClicked(MouseEvent e) {

    if (e.getSource() == views.product_table) {

        int row = views.product_table.rowAtPoint(e.getPoint());

        if (row >= 0) {

            Object idValue = views.product_table.getValueAt(row, 0);
            int id = Integer.parseInt(idValue.toString());
            product = product_dao.searchProduct(id);

            views.txt_product_id.setText(String.valueOf(product.getId()));
            views.txt_product_code.setText(String.valueOf(product.getCode()));
            views.txt_product_name.setText(product.getName());
            views.txt_product_description.setText(product.getDescription());
            views.txt_product_unit_price.setText(String.valueOf(product.getUnit_price()));

            views.cmb_product_category.setSelectedItem(new DynamicCombobox(product.getCategory_id(),product.getCategory_name()));

            views.btn_register_product.setEnabled(false);
        }
    }else if (e.getSource() == views.JlabelProdructs) {
            
                views.jtabbedPane10.setSelectedIndex(0);
                //limpiamos la tabla
                CleanTable();
                //limpiamos campos
                clearFields();
                //listamos productos
                listAllProducts();
            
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

    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == views.txt_search_product) {
            CleanTable();
            listAllProducts();
        }
    }

}
