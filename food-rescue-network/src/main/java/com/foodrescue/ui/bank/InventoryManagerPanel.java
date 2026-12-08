/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.foodrescue.ui.bank;

import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.request.DonationCollectionRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.service.WorkflowService;
import java.awt.BorderLayout;

/**
 *
 * @author macbookpro
 */
public class InventoryManagerPanel extends javax.swing.JPanel {

    private final WorkAreaContext ctx;
    private final WorkflowService workflow = new WorkflowService();
    private java.util.List<DonationCollectionRequest> shown = new java.util.ArrayList<>();

    public InventoryManagerPanel(WorkAreaContext ctx) {
        initComponents();
        this.ctx = ctx;
        btnStock.addActionListener(e -> { show("card2"); loadStock(); });
        btnCollections.addActionListener(e -> { show("card3"); loadCollections(); });
        btnReports.addActionListener(e -> show("card4"));
        btnAddStock.addActionListener(e -> addStock());
        btnRemove.addActionListener(e -> removeQuantity());
        btnRemoveExpired.addActionListener(e -> removeExpired());
        btnReceive.addActionListener(e -> receiveFood());
        loadStock();
        loadCollections();
        reports.removeAll();
        reports.setLayout(new BorderLayout());
        reports.add(new com.foodrescue.ui.ReportsPanel(ctx.ecosystem()), BorderLayout.CENTER);
    }
    
    private void show(String card) {
        ((java.awt.CardLayout) cardsPanel.getLayout()).show(cardsPanel, card);
        msg(lblError, " ", true);
        msg(lblError2, " ", true);
    }

    private void msg(javax.swing.JLabel label, String text, boolean ok) {
        label.setForeground(ok ? new java.awt.Color(0x2F7D5B) : new java.awt.Color(0xA8433D));
        label.setText(text);
    }

    private void loadStock() {
        var m = (javax.swing.table.DefaultTableModel) tblStock.getModel();
        m.setRowCount(0);
        for (FoodItem i : ctx.organization().getInventory().getItems())
            m.addRow(new Object[]{i.getName(), i.getQuantity(), i.getUnit(), i.getExpirationDate()});
    }

    private void addStock() {
        try {
            String name = txtName.getText().trim();
            String unit = txtUnit.getText().trim();
            int qty;
            java.time.LocalDate exp;
            try { qty = Integer.parseInt(txtQty.getText().trim()); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Quantity must be a whole number."); }
            try { exp = java.time.LocalDate.parse(txtExpiry.getText().trim()); }
            catch (java.time.format.DateTimeParseException ex) { throw new IllegalArgumentException("Expiry must look like 2026-12-31."); }
            ctx.organization().getInventory().add(new FoodItem(name, qty, unit, exp));
            txtName.setText(""); txtQty.setText(""); txtUnit.setText(""); txtExpiry.setText("");
            msg(lblError, "Stock added.", true);
            loadStock();
        } catch (RuntimeException ex) {
            msg(lblError, ex.getMessage(), false);
        }
    }

    private void removeQuantity() {
        int row = tblStock.getSelectedRow();
        if (row < 0) { msg(lblError, "Select an item first.", false); return; }
        try {
            String name = (String) tblStock.getValueAt(row, 0);
            int qty;
            try { qty = Integer.parseInt(txtRemoveQty.getText().trim()); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a whole number to remove."); }
            ctx.organization().getInventory().remove(name, qty);
            txtRemoveQty.setText("");
            msg(lblError, "Removed " + qty + " of " + name + ".", true);
            loadStock();
        } catch (RuntimeException ex) {
            msg(lblError, ex.getMessage(), false);
        }
    }

    private void removeExpired() {
        var removed = ctx.organization().getInventory().removeExpired();
        if (removed.isEmpty()) {
            msg(lblError, "No expired food to remove.", true);
        } else {
            String names = removed.stream().map(FoodItem::getName)
                    .collect(java.util.stream.Collectors.joining(", "));
            msg(lblError, "Removed expired: " + names, true);
        }
        loadStock();
    }

    private void loadCollections() {
        var m = (javax.swing.table.DefaultTableModel) tblCollections.getModel();
        m.setRowCount(0);
        shown = ctx.organization().getWorkQueue().getByType(DonationCollectionRequest.class).stream()
                .filter(r -> r.getStatus() == RequestStatus.ASSIGNED || r.getStatus() == RequestStatus.IN_PROGRESS)
                .toList();
        for (var r : shown) {
            String items = r.getDonation().getItems().stream().map(FoodItem::getName)
                    .collect(java.util.stream.Collectors.joining(", "));
            String vol = r.getPickupVolunteer() == null ? "-" : r.getPickupVolunteer().getName();
            m.addRow(new Object[]{r.getSenderOrg().getName(), items, r.getTotalQuantity(), vol, r.getStatus()});
        }
    }

    private void receiveFood() {
        int row = tblCollections.getSelectedRow();
        if (row < 0) { msg(lblError2, "Select a collection first.", false); return; }
        try {
            workflow.completeCollection(shown.get(row), ctx.user());
            msg(lblError2, "Food received and added to inventory.", true);
            loadCollections();
            loadStock();
        } catch (RuntimeException ex) {
            msg(lblError2, ex.getMessage(), false);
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

        jPanel2 = new javax.swing.JPanel();
        btnStock = new javax.swing.JButton();
        btnCollections = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        cardsPanel = new javax.swing.JPanel();
        stock = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblStock = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        btnAddStock = new javax.swing.JButton();
        txtName = new javax.swing.JTextField();
        txtQty = new javax.swing.JTextField();
        txtUnit = new javax.swing.JTextField();
        txtExpiry = new javax.swing.JTextField();
        lblError = new javax.swing.JLabel();
        txtRemoveQty = new javax.swing.JTextField();
        btnRemove = new javax.swing.JButton();
        btnRemoveExpired = new javax.swing.JButton();
        collections = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCollections = new javax.swing.JTable();
        lblError2 = new javax.swing.JLabel();
        btnReceive = new javax.swing.JButton();
        reports = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        btnStock.setText("Stock");

        btnCollections.setText("Receive collections");

        btnReports.setText("Reports");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnReports, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnCollections, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnStock, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(31, 31, 31))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addComponent(btnStock)
                .addGap(18, 18, 18)
                .addComponent(btnCollections)
                .addGap(18, 18, 18)
                .addComponent(btnReports)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        cardsPanel.setLayout(new java.awt.CardLayout());

        stock.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        jLabel1.setText("Inventory");

        tblStock.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Item", "In Stock", "Unit", "Expires"
            }
        ));
        jScrollPane1.setViewportView(tblStock);

        jLabel12.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        jLabel12.setText("Add Stock");

        jLabel13.setText("Food name");

        jLabel14.setText("Quantity");

        jLabel15.setText("Unit");

        jLabel16.setText("Expiry (yyyy-mm-dd)");

        btnAddStock.setText("Add Stock");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel16)
                        .addGap(18, 18, 18)
                        .addComponent(txtExpiry, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel12)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel13)
                                .addComponent(jLabel14)
                                .addComponent(jLabel15))
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addGap(76, 76, 76)
                                    .addComponent(txtUnit, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(114, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAddStock)
                .addGap(185, 185, 185))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel12)
                .addGap(40, 40, 40)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(txtUnit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(txtExpiry, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(90, 90, 90)
                .addComponent(btnAddStock)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblError.setForeground(new java.awt.Color(255, 51, 51));
        lblError.setText("Error:");

        btnRemove.setText("Remove quantity");

        btnRemoveExpired.setText("Remove expired");

        javax.swing.GroupLayout stockLayout = new javax.swing.GroupLayout(stock);
        stock.setLayout(stockLayout);
        stockLayout.setHorizontalGroup(
            stockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(stockLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(stockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblError)
                    .addGroup(stockLayout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel1)
                    .addGroup(stockLayout.createSequentialGroup()
                        .addComponent(txtRemoveQty, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(btnRemove, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnRemoveExpired, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        stockLayout.setVerticalGroup(
            stockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(stockLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel1)
                .addGap(35, 35, 35)
                .addGroup(stockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 442, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(lblError)
                .addGap(18, 18, 18)
                .addGroup(stockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtRemoveQty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRemove)
                    .addComponent(btnRemoveExpired))
                .addContainerGap(101, Short.MAX_VALUE))
        );

        cardsPanel.add(stock, "card2");

        jLabel17.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        jLabel17.setText("Collections on the way");

        tblCollections.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Supplier", "Item", "Qty", "Volunteer", "Status"
            }
        ));
        jScrollPane2.setViewportView(tblCollections);

        lblError2.setForeground(new java.awt.Color(255, 0, 0));
        lblError2.setText("Error:");

        btnReceive.setBackground(new java.awt.Color(0, 204, 102));
        btnReceive.setText("Mark food received");

        javax.swing.GroupLayout collectionsLayout = new javax.swing.GroupLayout(collections);
        collections.setLayout(collectionsLayout);
        collectionsLayout.setHorizontalGroup(
            collectionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(collectionsLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(collectionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblError2)
                    .addComponent(jLabel17)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 853, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReceive, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(59, Short.MAX_VALUE))
        );
        collectionsLayout.setVerticalGroup(
            collectionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(collectionsLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel17)
                .addGap(30, 30, 30)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblError2)
                .addGap(26, 26, 26)
                .addComponent(btnReceive, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(90, Short.MAX_VALUE))
        );

        cardsPanel.add(collections, "card3");

        jLabel18.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        jLabel18.setText("Reports");

        javax.swing.GroupLayout reportsLayout = new javax.swing.GroupLayout(reports);
        reports.setLayout(reportsLayout);
        reportsLayout.setHorizontalGroup(
            reportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(reportsLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jLabel18)
                .addContainerGap(835, Short.MAX_VALUE))
        );
        reportsLayout.setVerticalGroup(
            reportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(reportsLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(jLabel18)
                .addContainerGap(639, Short.MAX_VALUE))
        );

        cardsPanel.add(reports, "card4");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cardsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(cardsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddStock;
    private javax.swing.JButton btnCollections;
    private javax.swing.JButton btnReceive;
    private javax.swing.JButton btnRemove;
    private javax.swing.JButton btnRemoveExpired;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnStock;
    private javax.swing.JPanel cardsPanel;
    private javax.swing.JPanel collections;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JLabel lblError;
    private javax.swing.JLabel lblError2;
    private javax.swing.JPanel reports;
    private javax.swing.JPanel stock;
    private javax.swing.JTable tblCollections;
    private javax.swing.JTable tblStock;
    private javax.swing.JTextField txtExpiry;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtQty;
    private javax.swing.JTextField txtRemoveQty;
    private javax.swing.JTextField txtUnit;
    // End of variables declaration//GEN-END:variables
}
