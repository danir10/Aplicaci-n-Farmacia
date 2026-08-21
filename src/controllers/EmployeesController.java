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
import models.Employees;
import models.EmployeesDao;
import static models.EmployeesDao.id_user;
import static models.EmployeesDao.rol_user;
import views.SystemView;

public class EmployeesController implements ActionListener, MouseListener, KeyListener {

    private Employees employee;
    private EmployeesDao employee_dao;
    private SystemView views;

    //rol
    String rol = rol_user;
    DefaultTableModel model = new DefaultTableModel();

    public EmployeesController(Employees employee, EmployeesDao employee_dao, SystemView views) {
        this.employee = employee;
        this.employee_dao = employee_dao;
        this.views = views;
        //boton de registrar empleado
        this.views.btn_register_employee.addActionListener(this);
        //boton modificar
        this.views.btn_update_employee.addActionListener(this);
        //boton eliminar usuario
        this.views.btn_delete_employee.addActionListener(this);
        //boton de cancelar
        this.views.btn_cancel_employee.addActionListener(this);
        //boton modificar contraseña
        this.views.btn_modify_data.addActionListener(this);
        //colocar label de empleado en escucha
        this.views.JlabelEmployees.addMouseListener(this);
        this.views.employee_table.addMouseListener(this);
        this.views.txt_search_employee.addKeyListener(this);
    }

    private void clearFields() {
        views.txt_employee_id.setText("");
        views.txt_employee_id.setEditable(true);
        views.txt_employee_fullname.setText("");
        views.txt_employee_username.setText("");
        views.txt_employee_address.setText("");
        views.txt_employee_telephone.setText("");
        views.txt_employee_email.setText("");
        views.txt_employee_password.setText("");
        views.txt_employee_password.setEditable(true);
        views.cmb_rol.setSelectedIndex(0);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == views.btn_register_employee) {
            //verificamos si los campos estan vacios
            if (views.txt_employee_id.getText().equals("")
                    || views.txt_employee_fullname.getText().equals("")
                    || views.txt_employee_username.getText().equals("")
                    || views.txt_employee_address.getText().equals("")
                    || views.txt_employee_telephone.getText().equals("")
                    || views.txt_employee_email.getText().equals("")
                    || views.cmb_rol.getSelectedItem().toString().equals("")
                    || String.valueOf(views.txt_employee_password.getPassword()).equals("")) {

                JOptionPane.showMessageDialog(null, "todos los campos son obligatorios");
            } else {
                //realizamos la insercion
                employee.setId(Integer.parseInt(views.txt_employee_id.getText().trim()));
                employee.setFull_name(views.txt_employee_fullname.getText().trim());
                employee.setUsername(views.txt_employee_username.getText().trim());
                employee.setAddress(views.txt_employee_address.getText().trim());
                employee.setTelephone(views.txt_employee_telephone.getText().trim());
                employee.setEmail(views.txt_employee_email.getText().trim());
                employee.setPassword(String.valueOf(views.txt_employee_password.getPassword()));
                employee.setRol(views.cmb_rol.getSelectedItem().toString());

                if (employee_dao.RegisterEmployeeQuery(employee)) {
                    JOptionPane.showMessageDialog(null, "Empleado registrado correctamente");
                    clearFields();
                    CleanTable();
                    listAllEmployee();
                } else {
                    JOptionPane.showMessageDialog(null, "ha ocurrido un error al registrar el empleado");
                }

            }

        } else if (e.getSource() == views.btn_update_employee) {
            if (views.txt_employee_id.getText().equals("")) {
                JOptionPane.showMessageDialog(null, "Selecciona una fila para continuar");
            } else {
                //verificamos si los campos estan vacios
                if (views.txt_employee_id.getText().equals("")
                        || views.txt_employee_fullname.getText().equals("")
                        || views.cmb_rol.getSelectedItem().toString().equals("")) {
                    JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
                } else {
                    //realizamos la insercion
                    employee.setId(Integer.parseInt(views.txt_employee_id.getText().trim()));
                    employee.setFull_name(views.txt_employee_fullname.getText().trim());
                    employee.setUsername(views.txt_employee_username.getText().trim());
                    employee.setAddress(views.txt_employee_address.getText().trim());
                    employee.setTelephone(views.txt_employee_telephone.getText().trim());
                    employee.setEmail(views.txt_employee_email.getText().trim());
                    employee.setPassword(String.valueOf(views.txt_employee_password.getPassword()));
                    employee.setRol(views.cmb_rol.getSelectedItem().toString());

                    if (employee_dao.updateEmployeeQuery(employee)) {
                        CleanTable();
                        listAllEmployee();
                        views.btn_register_employee.setEnabled(true);
                        JOptionPane.showMessageDialog(null, "Datos del empleado modificados correctamente");
                        clearFields();
                    }else{
                        JOptionPane.showMessageDialog(null, "ha ocurrido un error al modificar el empleado");
                    }

                }

            }
        } else if (e.getSource() == views.btn_delete_employee){
            int row = views.employee_table.getSelectedRow();
            if(row == -1){
                JOptionPane.showMessageDialog(null, "debes seleccionar un empleado para eliminar");
            }else if (views.employee_table.getValueAt(row, 0).equals(id_user)){
                JOptionPane.showMessageDialog(null, "No puede eliminar al user autenticado");
            }else {
                int id = Integer.parseInt(views.employee_table.getValueAt(row, 0).toString());
                int question = JOptionPane.showConfirmDialog(null, "¿Quieres eliminar este empleado?");
                if (question == 0 && employee_dao.deleteEmployeeQuery(id)!= false){
                    CleanTable();
                    clearFields();
                    views.btn_register_employee.setEnabled(true);
                    views.txt_employee_password.setEnabled(true);
                    listAllEmployee();
                    JOptionPane.showMessageDialog(null, "Empleado eliminado correctamente");
                }
            }
            
        }else if (e.getSource() == views.btn_cancel_employee){
            clearFields();
            views.btn_register_employee.setEnabled(true);
            views.txt_employee_password.setEnabled(true);
            views.txt_employee_id.setEnabled(true);
        }else if (e.getSource() == views.btn_modify_data){
            // recogemos la informacion de las cajas password
            String password = String.valueOf(views.txt_password_modify.getPassword());
            String confirm_password = String.valueOf(views.txt_password_modify_confirm.getPassword());
            //verificamos si la contraseñas estan vacias
            if(!password.equals("") && !confirm_password.equals("")){
                //verificamos si la contraseñas sean iguales
                if(password.equals(confirm_password)){
                    employee.setPassword(String.valueOf(views.txt_password_modify.getPassword()));
                    //validamos que todo salio bien
                    if (employee_dao.updateEmployeePassword(employee)!= false){
                        
                        JOptionPane.showMessageDialog(null, "Contraseña modificada correctamente");
                        views.txt_password_modify.setText("");
                        views.txt_password_modify_confirm.setText("");
                        
                    }else{
                        JOptionPane.showMessageDialog(null, "Ha ocurrido un error al modifcar la contraseña");
                    }
                }else{
                    JOptionPane.showMessageDialog(null, "Las contraseñas no coinciden");
                }
            }else{
                JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
            }
        }

    }

    //listar empleados
    public void listAllEmployee() {

        if (rol.equals("Administrador")) {

            List<Employees> list = employee_dao.listEmployeesQuery(views.txt_search_employee.getText());

            model = (DefaultTableModel) views.employee_table.getModel();

            Object[] row = new Object[7];
            for (int i = 0; i < list.size(); i++) {
                row[0] = list.get(i).getId();
                row[1] = list.get(i).getFull_name();
                row[2] = list.get(i).getUsername();
                row[3] = list.get(i).getAddress();
                row[4] = list.get(i).getTelephone();
                row[5] = list.get(i).getEmail();
                row[6] = list.get(i).getRol();
                model.addRow(row);
            }

        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == views.employee_table) {
            int row = views.employee_table.rowAtPoint(e.getPoint());
            views.txt_employee_id.setText(views.employee_table.getValueAt(row, 0).toString());
            views.txt_employee_fullname.setText(views.employee_table.getValueAt(row, 1).toString());
            views.txt_employee_username.setText(views.employee_table.getValueAt(row, 2).toString());
            views.txt_employee_address.setText(views.employee_table.getValueAt(row, 3).toString());
            views.txt_employee_telephone.setText(views.employee_table.getValueAt(row, 4).toString());
            views.txt_employee_email.setText(views.employee_table.getValueAt(row, 5).toString());
            views.cmb_rol.setSelectedItem(views.employee_table.getValueAt(row, 6).toString());

            //deshabilitar
            views.txt_employee_id.setEditable(false);
            views.txt_employee_password.setEnabled(false);
            views.btn_register_employee.setEnabled(false);

        }else if (e.getSource()== views.JlabelEmployees){
            if(rol.equals("Administrador")){
                views.jtabbedPane10.setSelectedIndex(4);
                //limpiamos la tabla
                CleanTable();
                //limpiamos campos
                clearFields();
                //listamos empleados
                listAllEmployee();
            }else{
                views.jtabbedPane10.setEnabledAt(4, false);
                views.JlabelEmployees.setEnabled(false);
                JOptionPane.showMessageDialog(null, "No tienes permisos de administrador");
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
        if (e.getSource() == views.txt_search_employee) {
            CleanTable();
            listAllEmployee();
        }
    }

    public void CleanTable() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.removeRow(i);
            i = i - 1;
        }
    }

}
