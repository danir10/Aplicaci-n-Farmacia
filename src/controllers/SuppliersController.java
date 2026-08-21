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
import models.Categories;
import models.DynamicCombobox;
import static models.EmployeesDao.rol_user;
import models.Suppliers;
import models.SuppliersDao;
import views.SystemView;

public class SuppliersController implements ActionListener, MouseListener, KeyListener {

    private Suppliers supplier;
    private SuppliersDao supplier_dao;
    private SystemView views;
    String rol = rol_user;
    DefaultTableModel model = new DefaultTableModel();

    public SuppliersController(Suppliers supplier, SuppliersDao supplier_dao, SystemView views) {
        this.supplier = supplier;
        this.supplier_dao = supplier_dao;
        this.views = views;
        //boton de registrar proveedor
        this.views.btn_register_supplier.addActionListener(this);
        //boton update proveedor
        this.views.btn_update_supplier.addActionListener(this);
        //boton eliminar
        this.views.btn_delete_supplier.addActionListener(this);
        //boton cancelar
        this.views.btn_cancel_supplier.addActionListener(this);

        this.views.supplier_table.addMouseListener(this);
        this.views.txt_search_supplier.addKeyListener(this);

        this.views.JlabelSuppliers.addMouseListener(this);
        
        getSupplierName();
    }

    private void clearFields() {
        views.txt_supplier_name.setText("");
        views.txt_supplier_description.setText("");
        views.txt_supplier_address.setText("");
        views.txt_supplier_telephone.setText("");
        views.txt_supplier_email.setText("");
        views.cmb_supplier_city.setSelectedItem(0);
        views.txt_supplier_id.setText("");

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == this.views.btn_register_supplier) {
            //verificamos si los campos estan vacios
            if (views.txt_supplier_name.getText().equals("")
                    || views.txt_supplier_description.getText().equals("")
                    || views.txt_supplier_address.getText().equals("")
                    || views.txt_supplier_telephone.getText().equals("")
                    || views.txt_supplier_email.getText().equals("")
                    || views.cmb_supplier_city.getSelectedItem().toString().equals("")) {

                JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
            } else {
                supplier.setName(views.txt_supplier_name.getText().trim());
                supplier.setDescription(views.txt_supplier_description.getText().trim());
                supplier.setAddress(views.txt_supplier_address.getText().trim());
                supplier.setTelephone(views.txt_supplier_telephone.getText().trim());
                supplier.setEmail(views.txt_supplier_email.getText().trim());
                supplier.setCity(views.cmb_supplier_city.getSelectedItem().toString());

                if (supplier_dao.RegisterSupplierQuery(supplier)) {
                    JOptionPane.showMessageDialog(null, "Proveedor registrado correctamente");
                    clearFields();
                    CleanTable();
                    listAllSupplier();

                } else {
                    JOptionPane.showMessageDialog(null, "Ha ocurido un error al registrar el proveedor");
                }
            }

        } else if (e.getSource() == views.btn_update_supplier) {
            if (views.txt_supplier_id.getText().equals("")) {
                JOptionPane.showMessageDialog(null, "Selecciona una fila para continuar");
            } else {

                if (views.txt_supplier_name.getText().equals("")
                        || views.txt_supplier_description.getText().equals("")
                        || views.txt_supplier_address.getText().equals("")
                        || views.txt_supplier_telephone.getText().equals("")) {

                    JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
                } else {
                    supplier.setName(views.txt_supplier_name.getText().trim());
                    supplier.setDescription(views.txt_supplier_description.getText().trim());
                    supplier.setAddress(views.txt_supplier_address.getText().trim());
                    supplier.setTelephone(views.txt_supplier_telephone.getText().trim());
                    supplier.setEmail(views.txt_supplier_email.getText().trim());
                    supplier.setCity(views.cmb_supplier_city.getSelectedItem().toString());
                    supplier.setId(Integer.parseInt(views.txt_supplier_id.getText()));

                    if (supplier_dao.updateSupplierQuery(supplier)) {

                        clearFields();
                        CleanTable();
                        listAllSupplier();
                        JOptionPane.showMessageDialog(null, "Proveedor modificado correctamente");
                        views.btn_register_supplier.setEnabled(true);

                    } else {
                        JOptionPane.showMessageDialog(null, "Ha ocurido un error al modificar los datos del proveedor");
                    }
                }
            }
        } else if (e.getSource() == views.btn_delete_supplier) {
            int row = views.supplier_table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "debes seleccionar un proveedor para eliminar");
            } else {
                int id = Integer.parseInt(views.supplier_table.getValueAt(row, 0).toString());
                int question = JOptionPane.showConfirmDialog(null, "¿Quieres eliminar este proveedor?");
                if (question == 0 && supplier_dao.deleteSupplierQuery(id) != false) {
                    CleanTable();
                    clearFields();
                    views.btn_register_supplier.setEnabled(true);
                    listAllSupplier();
                    JOptionPane.showMessageDialog(null, "proveedor eliminado correctamente");
                }
            }
        } else if (e.getSource() == views.btn_cancel_supplier) {
            clearFields();
            views.btn_register_supplier.setEnabled(true);

        }

    }

    //liistar proveedores
    public void listAllSupplier() {
        if (rol.equals("Administrador")) {
            List<Suppliers> list = supplier_dao.listSuppliersQuery(views.txt_search_supplier.getText());

            model = (DefaultTableModel) views.supplier_table.getModel();

            Object[] row = new Object[7];
            for (int i = 0; i < list.size(); i++) {
                row[0] = list.get(i).getId();
                row[1] = list.get(i).getName();
                row[2] = list.get(i).getDescription();
                row[3] = list.get(i).getAddress();
                row[4] = list.get(i).getTelephone();
                row[5] = list.get(i).getEmail();
                row[6] = list.get(i).getCity();

                model.addRow(row);
            }
            views.supplier_table.setModel(model);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == views.supplier_table) {
            int row = views.supplier_table.rowAtPoint(e.getPoint());
            views.txt_supplier_id.setText(views.supplier_table.getValueAt(row, 0).toString());
            views.txt_supplier_name.setText(views.supplier_table.getValueAt(row, 1).toString());
            views.txt_supplier_description.setText(views.supplier_table.getValueAt(row, 2).toString());
            views.txt_supplier_address.setText(views.supplier_table.getValueAt(row, 3).toString());
            views.txt_supplier_telephone.setText(views.supplier_table.getValueAt(row, 4).toString());
            views.txt_supplier_email.setText(views.supplier_table.getValueAt(row, 5).toString());
            views.cmb_supplier_city.setSelectedItem(views.supplier_table.getValueAt(row, 6).toString());

            //deshabilitar
            views.btn_register_supplier.setEnabled(false);
            views.txt_supplier_id.setEditable(false);

        } else if (e.getSource() == views.JlabelSuppliers) {
            if (rol.equals("Administrador")) {
                views.jtabbedPane10.setSelectedIndex(5);
                //limpiamos la tabla
                CleanTable();
                //limpiamos campos
                clearFields();
                //listamos clientes
                listAllSupplier();
            } else {
                views.jtabbedPane10.setEnabledAt(5, false);
                views.JlabelSuppliers.setEnabled(false);
                JOptionPane.showMessageDialog(null, "No tienes permisos para ver esta pestaña");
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

    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == views.txt_search_supplier) {
            CleanTable();
            listAllSupplier();
        }
    }

    public void CleanTable() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.removeRow(i);
            i = i - 1;
        }
    }

    //metodo para el nombre del proveedor
    public void getSupplierName() {
        List<Suppliers> list = supplier_dao.listSuppliersQuery(views.txt_search_supplier.getText());

        for (int i = 0; i < list.size(); i++) {
            int id = list.get(i).getId();
            String name = list.get(i).getName();

            views.cmb_purchase_supplier.addItem(new DynamicCombobox(id, name));
        }

    }
}
