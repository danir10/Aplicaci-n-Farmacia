/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import models.Customers;
import models.CustomersDao;
import views.SystemView;

/**
 *
 * @author Dani
 */
public class CustomersController implements ActionListener, MouseListener, KeyListener {

    private Customers customer;
    private CustomersDao customer_dao;
    private SystemView views;
    DefaultTableModel model = new DefaultTableModel();

    public CustomersController(Customers customer, CustomersDao customer_dao, SystemView views) {
        this.customer = customer;
        this.customer_dao = customer_dao;
        this.views = views;
        // boton de registrar cliente
        this.views.btn_register_customer.addActionListener(this);
        this.views.customer_table.addMouseListener(this);
        //boton modificar
        this.views.btn_update_customer.addActionListener(this);
        //buscador
        this.views.txt_search_customer.addKeyListener(this);
        //boton eliminar
        this.views.btn_delete_customer.addActionListener(this);
        //boton cancelar
        this.views.btn_cancel_customer.addActionListener(this);
        //menu 
        this.views.JlabelCustomers.addMouseListener(this);

    }

    private void clearFields() {
        views.txt_customer_id.setText("");
        views.txt_customer_id.setEditable(true);
        views.txt_customer_fullname.setText("");
        views.txt_customer_address.setText("");
        views.txt_customer_telephone.setText("");
        views.txt_customer_email.setText("");

    }

    //listar clientes
    public void listAllCustomer() {
        List<Customers> list = customer_dao.listCustomerQuery(views.txt_search_customer.getText());

        model = (DefaultTableModel) views.customer_table.getModel();

        Object[] row = new Object[7];
        for (int i = 0; i < list.size(); i++) {
            row[0] = list.get(i).getId();
            row[1] = list.get(i).getFull_name();
            row[2] = list.get(i).getAddress();
            row[3] = list.get(i).getTelephone();
            row[4] = list.get(i).getEmail();

            model.addRow(row);
        }
        views.customer_table.setModel(model);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == views.btn_register_customer) {
            //verificamos si los campos estan vacios
            if (views.txt_customer_id.getText().equals("")
                    || views.txt_customer_fullname.getText().equals("")
                    || views.txt_customer_address.getText().equals("")
                    || views.txt_customer_telephone.getText().equals("")
                    || views.txt_customer_email.getText().equals("")) {

                JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
            } else {
                customer.setId(Integer.parseInt(views.txt_customer_id.getText().trim()));
                customer.setFull_name(views.txt_customer_fullname.getText().trim());
                customer.setAddress(views.txt_customer_address.getText().trim());
                customer.setTelephone(views.txt_customer_telephone.getText().trim());
                customer.setEmail(views.txt_customer_email.getText().trim());

                if (customer_dao.RegisterCustomerQuery(customer)) {
                    JOptionPane.showMessageDialog(null, "Cliente registrado correctamente");
                    clearFields();
                    CleanTable();
                    listAllCustomer();
                } else {
                    JOptionPane.showMessageDialog(null, "A ocurrido un eeror al registrar u cliente");
                }
            }
        } else if (e.getSource() == views.btn_update_customer) {
            if (views.txt_customer_id.getText().equals("")) {
                JOptionPane.showMessageDialog(null, "Selecciona una fila para continuar");
            } else {
                //verificamos si los campos estan vacios
                if (views.txt_customer_id.getText().equals("")
                        || views.txt_customer_fullname.getText().equals("")
                        || views.txt_customer_address.getText().equals("")
                        || views.txt_customer_telephone.getText().equals("")
                        || views.txt_customer_email.getText().equals("")) {
                    JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
                } else {
                    //realizamos la insercion
                    customer.setId(Integer.parseInt(views.txt_customer_id.getText().trim()));
                    customer.setFull_name(views.txt_customer_fullname.getText().trim());
                    customer.setUsername(views.txt_customer_address.getText().trim());
                    customer.setAddress(views.txt_customer_telephone.getText().trim());
                    customer.setTelephone(views.txt_customer_email.getText().trim());

                    if (customer_dao.UpdateCustomerQuery(customer)) {
                        CleanTable();
                        listAllCustomer();
                        views.btn_register_customer.setEnabled(true);
                        JOptionPane.showMessageDialog(null, "Datos del cliente modificados correctamente");
                        clearFields();
                    } else {
                        JOptionPane.showMessageDialog(null, "ha ocurrido un error al modificar el cliente");
                    }

                }

            }
        } else if (e.getSource() == views.btn_delete_customer) {
            int row = views.customer_table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "debes seleccionar un cliente para eliminar");
            } else {
                int id = Integer.parseInt(views.customer_table.getValueAt(row, 0).toString());
                int question = JOptionPane.showConfirmDialog(null, "¿Quieres eliminar este cliente?");
                if (question == 0 && customer_dao.deleteCustomerQuery(id) != false) {
                    CleanTable();
                    clearFields();
                    views.btn_register_customer.setEnabled(true);
                    listAllCustomer();
                    JOptionPane.showMessageDialog(null, "Cliente eliminado correctamente");
                }
            }
        } else if (e.getSource() == views.btn_cancel_customer) {
            clearFields();
            views.btn_register_customer.setEnabled(true);

        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {

        if (e.getSource() == views.customer_table) {
            int row = views.customer_table.rowAtPoint(e.getPoint());
            views.txt_customer_id.setText(views.customer_table.getValueAt(row, 0).toString());
            views.txt_customer_fullname.setText(views.customer_table.getValueAt(row, 1).toString());
            views.txt_customer_address.setText(views.customer_table.getValueAt(row, 2).toString());
            views.txt_customer_telephone.setText(views.customer_table.getValueAt(row, 3).toString());
            views.txt_customer_email.setText(views.customer_table.getValueAt(row, 4).toString());

            //deshabilitar
            views.btn_register_customer.setEnabled(false);
            views.txt_customer_id.setEditable(false);

        } else if (e.getSource() == views.JlabelCustomers) {
            views.jtabbedPane10.setSelectedIndex(3);
            //limpiamos la tabla
            CleanTable();
            //limpiamos campos
            clearFields();
            //listamos clientes
            listAllCustomer();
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
        if (e.getSource() == views.txt_search_customer) {
            CleanTable();
            listAllCustomer();
        }
    }

    public void CleanTable() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.removeRow(i);
            i = i - 1;
        }
    }

}
