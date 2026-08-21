package controllers;

import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.JOptionPane;
import static models.EmployeesDao.*;
import static models.EmployeesDao.full_name_user;
import static models.EmployeesDao.id_user;
import views.SystemView;

public class SettingsController implements MouseListener {

    private SystemView views;

    public SettingsController(SystemView views) {
        this.views = views;
        this.views.JlabelProdructs.addMouseListener(this);
        this.views.JlabelPurchases.addMouseListener(this);
        this.views.JlabelCustomers.addMouseListener(this);
        this.views.JlabelEmployees.addMouseListener(this);
        this.views.JlabelSuppliers.addMouseListener(this);
        this.views.JlabelCategories.addMouseListener(this);
        this.views.JlabelReports.addMouseListener(this);
        this.views.JlabelSettings.addMouseListener(this);
        this.views.jLabelSales.addMouseListener(this);
        Profile();
    }

    //Asignamos el perfil del usuario 
    public void Profile() {
        this.views.txt_id_profile.setText("" + id_user);
        this.views.txt_name_profile.setText(full_name_user);
        this.views.txt_address_profile.setText(address_user);
        this.views.txt_phone_profile.setText(telephone_user);
        this.views.txt_email_profile.setText(email_user);

    }

    @Override
     public void mouseClicked(MouseEvent e) {
        if (e.getSource() == views.JlabelSettings) {
            
            views.jtabbedPane10.setSelectedIndex(8);
                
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
        if (e.getSource() == views.JlabelProdructs) {
            views.jPanelProducts.setBackground(new Color(152, 202, 63));
        } else if (e.getSource() == views.JlabelPurchases) {
            views.jPanelPurchases.setBackground(new Color(152, 202, 63));
        } else if (e.getSource() == views.JlabelCustomers) {
            views.jPanelCustomers.setBackground(new Color(152, 202, 63));
        } else if (e.getSource() == views.JlabelEmployees) {
            views.jPanelEmployees.setBackground(new Color(152, 202, 63));
        } else if (e.getSource() == views.JlabelSuppliers) {
            views.jPanelSuppliers.setBackground(new Color(152, 202, 63));
        } else if (e.getSource() == views.JlabelCategories) {
            views.jPanelCategories.setBackground(new Color(152, 202, 63));
        } else if (e.getSource() == views.JlabelReports) {
            views.jPanelReports.setBackground(new Color(152, 202, 63));
        } else if (e.getSource() == views.JlabelSettings) {
            views.jPanelSettings.setBackground(new Color(152, 202, 63));
        }else if (e.getSource() == views.jLabelSales) {
            views.jPanelSales.setBackground(new Color(152, 202, 63));
        }

    }

    @Override
    public void mouseExited(MouseEvent e) {

        if (e.getSource() == views.JlabelProdructs) {
            views.jPanelProducts.setBackground(new Color(12, 45, 61));
        } else if (e.getSource() == views.JlabelPurchases) {
            views.jPanelPurchases.setBackground(new Color(12, 45, 61));
        } else if (e.getSource() == views.JlabelCustomers) {
            views.jPanelCustomers.setBackground(new Color(12, 45, 61));
        } else if (e.getSource() == views.JlabelEmployees) {
            views.jPanelEmployees.setBackground(new Color(12, 45, 61));
        } else if (e.getSource() == views.JlabelSuppliers) {
            views.jPanelSuppliers.setBackground(new Color(12, 45, 61));
        } else if (e.getSource() == views.JlabelCategories) {
            views.jPanelCategories.setBackground(new Color(12, 45, 61));
        } else if (e.getSource() == views.JlabelReports) {
            views.jPanelReports.setBackground(new Color(12, 45, 61));
        } else if (e.getSource() == views.JlabelSettings) {
            views.jPanelSettings.setBackground(new Color(12, 45, 61));
        }else if (e.getSource() == views.jLabelSales) {
            views.jPanelSales.setBackground(new Color(12, 45, 61));
        }

    }

}
