/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.foodrescue.ui.admin.orgadmin.grocery;

import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.model.role.Role;
import com.foodrescue.model.user.User;
import com.foodrescue.security.AuthService;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author lucas
 */
public class ManageGroceryStaffPanel extends javax.swing.JPanel {
    
    private final WorkAreaContext context;
    private final AuthService authService;
    private final List<User> staffUsers = new ArrayList<>();

    /**
     * Creates new form ManageGroceryStaffPanel
     */
    public ManageGroceryStaffPanel(WorkAreaContext context) {
        initComponents();
        
        this.context = context;
        authService = new AuthService(context.ecosystem());
        
        tblStaff.setRowHeight(32);
        
        loadStaff();
        
        
    }

    ManageGroceryStaffPanel() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

 
    
    private void loadStaff() {
        DefaultTableModel model = (DefaultTableModel) tblStaff.getModel();
        model.setRowCount(0);
        staffUsers.clear();
        
        for (User user : context.organization().getUsers()) {
            if (!user.getRole().isAdmin()) {
                staffUsers.add(user);
                model.addRow(new Object[]{
                user.getUsername(),
                user.getFullName(),
                user.getRole(),getName()
                });
                               
            }
        }
    }
    
    private User getSelectedStaff() {
        int row = tblStaff.getSelectedRow();
        
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a staff member. ");
            return null;
        }
        
        return staffUsers.get(row);
    }
    
    private void createStaff() {
        List<Role> roles = new ArrayList<>();

        for (Role role : context.enterprise().getSupportedRoles()) {
            if (role.getScope() == Role.Scope.ORGANIZATION
                && !role.isAdmin()
                && role.getEnterpriseType() == context.enterprise().getType()) {
            roles.add(role);
            }
        }

        if (roles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available staff roles.");
            return;
        }

        JTextField username = new JTextField();
        JTextField fullName = new JTextField();
        JPasswordField password = new JPasswordField();
        JComboBox<Role> roleBox = new JComboBox<>(roles.toArray(new Role[0]));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Username:"));
        form.add(username);
        form.add(new JLabel("Full Name:"));
        form.add(fullName);
        form.add(new JLabel("Password:"));
        form.add(password);
        form.add(new JLabel("Role:"));
        form.add(roleBox);

        if (JOptionPane.showConfirmDialog(this, form, "Create Staff",
            JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
             authService.registerOrgUser(
            username.getText().trim(),
            fullName.getText().trim(),
            new String(password.getPassword()),
            (Role) roleBox.getSelectedItem(),
            context.organization()
        );

        loadStaff();
        JOptionPane.showMessageDialog(this, "Staff created successfully.");

        } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void editStaff() {
        User user = getSelectedStaff();
        if (user == null) return;
        
        JTextField fullName = new JTextField(user.getFullName());
        
        if (JOptionPane.showConfirmDialog(this, fullName, "Edit Full Name",
            JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
        return;
        }
        
        try {
        user.setFullName(fullName.getText());
        loadStaff();
        JOptionPane.showMessageDialog(this, "Staff updated successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
    }

    private void deleteStaff() {
        User user = getSelectedStaff();
        if (user == null) return;
        
        int choice = JOptionPane.showConfirmDialog(
        this,
        "Delete " + user.getUsername() + "?",
        "Confirm Delete",
        JOptionPane.YES_NO_OPTION
        );
        
        if (choice != JOptionPane.YES_OPTION) return;
        
        try {
        authService.deleteUser(context.user(), user);
        loadStaff();

        JOptionPane.showMessageDialog(this, "Staff deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
    }
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollStaff = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();
        btnCreateStaff = new javax.swing.JButton();
        btnEditStaff = new javax.swing.JButton();
        btnDeleteStaff = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        setBackground(new java.awt.Color(245, 246, 241));

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Username", "Full Name", "Role"
            }
        ));
        scrollStaff.setViewportView(tblStaff);

        btnCreateStaff.setBackground(new java.awt.Color(47, 125, 91));
        btnCreateStaff.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnCreateStaff.setForeground(new java.awt.Color(255, 255, 255));
        btnCreateStaff.setText("Create Staff");
        btnCreateStaff.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateStaffActionPerformed(evt);
            }
        });

        btnEditStaff.setBackground(new java.awt.Color(27, 39, 51));
        btnEditStaff.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnEditStaff.setForeground(new java.awt.Color(255, 255, 255));
        btnEditStaff.setText("Edit Staff");
        btnEditStaff.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditStaffActionPerformed(evt);
            }
        });

        btnDeleteStaff.setBackground(new java.awt.Color(27, 39, 51));
        btnDeleteStaff.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnDeleteStaff.setForeground(new java.awt.Color(255, 255, 255));
        btnDeleteStaff.setText("Delete Staff");
        btnDeleteStaff.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteStaffActionPerformed(evt);
            }
        });

        btnBack.setBackground(new java.awt.Color(27, 39, 51));
        btnBack.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(290, 290, 290)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCreateStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEditStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(scrollStaff, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnDeleteStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(290, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(66, 66, 66)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCreateStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 62, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDeleteStaff, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(142, 142, 142))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCreateStaffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateStaffActionPerformed
        // TODO add your handling code here:
        createStaff();

    }//GEN-LAST:event_btnCreateStaffActionPerformed

    private void btnEditStaffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditStaffActionPerformed
        // TODO add your handling code here:
        editStaff();

    }//GEN-LAST:event_btnEditStaffActionPerformed

    private void btnDeleteStaffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteStaffActionPerformed
        // TODO add your handling code here:
        deleteStaff();

    }//GEN-LAST:event_btnDeleteStaffActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        ((GroceryOrgAdminPanel) getParent().getParent()).showDashboard();

    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCreateStaff;
    private javax.swing.JButton btnDeleteStaff;
    private javax.swing.JButton btnEditStaff;
    private javax.swing.JScrollPane scrollStaff;
    private javax.swing.JTable tblStaff;
    // End of variables declaration//GEN-END:variables

 
}
