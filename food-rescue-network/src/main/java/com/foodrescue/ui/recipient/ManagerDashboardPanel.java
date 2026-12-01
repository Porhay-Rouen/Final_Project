/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.FoodRedistributionRequest;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.WorkRequest;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Comparator;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author muykhim
 */
public class ManagerDashboardPanel extends JPanel implements MenuShellPanel.Refreshable {

    /**
     * Creates new form ManagerDashboardPanel
     */
    private final WorkAreaContext context;
    private final DefaultTableModel recentModel =
            UiKit.readOnlyModel("Type", "With", "Quantity", "Status", "Created");

    private final JLabel lblTitle = new JLabel();
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblStockValue = new JLabel("0");
    private final JLabel lblOpenValue = new JLabel("0");
    private final JLabel lblTransfersValue = new JLabel("0");
    private final JLabel lblCompletedValue = new JLabel("0");
    private final JTable tblRecent = new JTable(recentModel);
    
    public ManagerDashboardPanel(WorkAreaContext context) {
        this.context = context;
        buildLayout();
        btnRefresh.addActionListener(e -> refresh());
        refresh();
    }
    
    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header: title on the left, Refresh on the right
        lblTitle.setFont(Theme.TITLE);
        lblTitle.setForeground(Theme.INK);
        lblTitle.setText("Dashboard · " + context.organization().getName());
        btnRefresh.setFont(Theme.BODY);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        header.add(lblTitle, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Four stat boxes in one row, 16 px apart
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(0, 0, 16, 0));
        stats.add(statCard(lblStockValue, "Units in stock"));
        stats.add(statCard(lblOpenValue, "Open food requests"));
        stats.add(statCard(lblTransfersValue, "Transfers to approve"));
        stats.add(statCard(lblCompletedValue, "Completed requests"));

        // Recent activity table
        UiKit.styleTable(tblRecent);
        UiKit.setColumnWidths(tblRecent, 210, 250, 80, 110, 100);
        tblRecent.getColumnModel().getColumn(3).setCellRenderer(new UiKit.StatusCellRenderer());
        JScrollPane scroll = new JScrollPane(tblRecent);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new LineBorder(Theme.BORDER));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    /** One white box: a big number on top, a caption below. */
    private JPanel statCard(JLabel value, String caption) {
        JPanel card = new JPanel(new BorderLayout());
        card.add(value, BorderLayout.PAGE_START);
        card.add(new JLabel(caption), BorderLayout.CENTER);
        UiKit.styleCard(card);                       // gives the caption the normal body look
        value.setFont(Theme.TITLE.deriveFont(32f));  // then the number gets its big font
        value.setForeground(Theme.INK);
        return card;
    }

    /** Reloads the numbers and the table from the shelter's work queue. Called on every show. */
    @Override
    public void refresh() {
        Organization shelter = context.organization();
        List<WorkRequest> all = shelter.getWorkQueue().getRequests();

        int open = 0, completed = 0, awaitingMyApproval = 0;
        for (WorkRequest r : all) {
            if (r instanceof FoodRequest) {
                if (r.getStatus() == RequestStatus.COMPLETED) completed++;
                else if (!r.getStatus().isFinal()) open++;   // not completed, not rejected
            } else if (r instanceof FoodRedistributionRequest
                    && r.getReceiverOrg() == shelter && r.getStatus() == RequestStatus.SUBMITTED) {
                awaitingMyApproval++;                          // another shelter asks us for food
            }
        }
        lblStockValue.setText(String.valueOf(shelter.getInventory().getTotalQuantity()));
        lblOpenValue.setText(String.valueOf(open));
        lblTransfersValue.setText(String.valueOf(awaitingMyApproval));
        lblCompletedValue.setText(String.valueOf(completed));

        recentModel.setRowCount(0);
        all.stream()
                .sorted(Comparator.comparing(WorkRequest::getCreatedAt).reversed())
                .limit(8)
                .forEach(r -> recentModel.addRow(new Object[] {
                        r.getRequestType(), otherParty(r, shelter), r.getTotalQuantity(),
                        r.getStatus(), UiKit.date(r.getCreatedAt())}));
    }

    /** The organization on the other side of a request. Incoming means another shelter asked us. */
    private String otherParty(WorkRequest r, Organization shelter) {
        if (r.getSenderOrg() == shelter) return r.getReceiverOrg().getName();
        return r.getSenderOrg().getName() + " (incoming)";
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

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
