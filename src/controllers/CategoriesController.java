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
import models.CategoriesDao;
import models.DynamicCombobox;
import static models.EmployeesDao.rol_user;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import views.SystemView;

public class CategoriesController implements ActionListener, MouseListener, KeyListener {

    private Categories category;
    private CategoriesDao category_dao;
    private SystemView views;
    String rol = rol_user;
    DefaultTableModel model = new DefaultTableModel();

    public CategoriesController(Categories category, CategoriesDao category_dao, SystemView views) {
        this.category = category;
        this.category_dao = category_dao;
        this.views = views;
        //boton registrar
        this.views.btn_register_category.addActionListener(this);
        //boton modificar
        this.views.btn_update_category.addActionListener(this);
        //boton eliminar
        this.views.btn_delete_category.addActionListener(this);
        //boton cancelar
        this.views.btn_cancel_category.addActionListener(this);
        //buscar
        this.views.txt_search_category.addKeyListener(this);
        this.views.categoty_table.addMouseListener(this);
        this.views.JlabelCategories.addMouseListener(this);
        getCategoryName();
        AutoCompleteDecorator.decorate(views.cmb_product_category);
    }

    private void clearFields() {
        views.txt_category_name.setText("");
        views.txt_category_id.setText("");
    }

    public void CleanTable() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.removeRow(i);
            i = i - 1;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == views.btn_register_category) {
            if (views.txt_category_name.getText().equals("")) {
                JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
            } else {
                category.setName(views.txt_category_name.getText().trim());

                if (category_dao.RegisterCategoryQuery(category)) {
                    JOptionPane.showMessageDialog(null, "categoria registrada correctamente");
                    clearFields();
                    CleanTable();
                    listAllCategory();

                } else {
                    JOptionPane.showMessageDialog(null, "Ha ocurido un error al registrar una categoria");
                }
            }
        } else if (e.getSource() == views.btn_update_category) {
            if (views.txt_category_id.getText().equals("")) {
                JOptionPane.showMessageDialog(null, "Selecciona una fila para continuar");
            } else {
                if (views.txt_category_id.getText().equals("")
                        ||views.txt_category_name.getText().equals("")){

                    JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
                } else {
                    category.setId(Integer.parseInt(views.txt_category_id.getText()));
                    category.setName(views.txt_category_name.getText().trim());

                    if (category_dao.updateCategoryrQuery(category)) {


                        JOptionPane.showMessageDialog(null, "categoria modificada correctamente");
                        clearFields();
                        CleanTable();
                        listAllCategory();
                        views.btn_register_category.setEnabled(true);

                    } else {
                        JOptionPane.showMessageDialog(null, "Ha ocurido un error al modificar los datos de la categoria");
                    }
                }
            }
        }else if (e.getSource() == views.btn_delete_category){
            int row = views.categoty_table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "debes seleccionar una categoria para eliminar");
            } else {
                int id = Integer.parseInt(views.categoty_table.getValueAt(row, 0).toString());
                int question = JOptionPane.showConfirmDialog(null, "¿Quieres eliminar esta categoria?");
                if (question == 0 && category_dao.deleteCategoryQuery(id) != false) {
                    CleanTable();
                    clearFields();
                    views.btn_register_category.setEnabled(true);
                    listAllCategory();
                    JOptionPane.showMessageDialog(null, "categoria eliminada correctamente");
                }
            }
        } else if (e.getSource() == views.btn_cancel_category) {
            clearFields();
            views.btn_register_category.setEnabled(true);

        }
        
    }

    //liistar categorias
    public void listAllCategory() {
        if (rol.equals("Administrador")) {
            List<Categories> list = category_dao.listCategoriesQuery(views.txt_search_category.getText());

            model = (DefaultTableModel) views.categoty_table.getModel();

            Object[] row = new Object[2];
            for (int i = 0; i < list.size(); i++) {
                row[0] = list.get(i).getId();
                row[1] = list.get(i).getName();

                model.addRow(row);
            }
            views.categoty_table.setModel(model);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == views.categoty_table) {
            int row = views.categoty_table.rowAtPoint(e.getPoint());
            views.txt_category_id.setText(views.categoty_table.getValueAt(row, 0).toString());
            views.txt_category_name.setText(views.categoty_table.getValueAt(row, 1).toString());

            //deshabilitar
            views.btn_register_category.setEnabled(false);
            views.txt_category_id.setEditable(false);

        } else if (e.getSource() == views.JlabelCategories) {
            if (rol.equals("Administrador")) {
                views.jtabbedPane10.setSelectedIndex(6);
                //limpiamos la tabla
                CleanTable();
                //limpiamos campos
                clearFields();
                //listamos categorias
                listAllCategory();
            } else {
                views.jtabbedPane10.setEnabledAt(6, false);
                views.JlabelCategories.setEnabled(false);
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
        if (e.getSource() == views.txt_search_category) {
            CleanTable();
            listAllCategory();
        }
    }
    
    //metodo para el nombre de las categorias
    public void getCategoryName(){
        List <Categories> list = category_dao.listCategoriesQuery(views.txt_search_category.getText());
        
         for (int i = 0; i < list.size(); i++) {
               int id = list.get(i).getId();
               String name  = list.get(i).getName();

               views.cmb_product_category.addItem(new DynamicCombobox(id, name));
            }
        
    }

}
