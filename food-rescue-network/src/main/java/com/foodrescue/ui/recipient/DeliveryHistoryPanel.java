/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.delivery.Delivery;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.WorkRequest;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author muykhim
 */
/** Shelter Intake Coordinator screen: deliveries already confirmed, with a count of discrepancies. */
public class DeliveryHistoryPanel extends JPanel implements MenuShellPanel.Refreshable {

    private final WorkAreaContext context;
    private final List<Delivery> shown = new ArrayList<>();   // same order as the table rows
    private boolean loading;

    private final DefaultTableModel model = UiKit.readOnlyModel(
            "Pickup date", "Request ID", "Food bank", "Volunteer", "Expected", "Received", "Result");
    private final JTable tblHistory = new JTable(model);
    private final JLabel lblDeliveriesValue = new JLabel("0");
    private final JLabel lblUnitsValue = new JLabel("0");
    private final JLabel lblDiscrepancyValue = new JLabel("0");
    private final JCheckBox chkDiscrepancyOnly = new JCheckBox("Show only deliveries with a discrepancy");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JTextArea txtNoteView = new JTextArea(3, 20);

    public DeliveryHistoryPanel(WorkAreaContext context) {
        this.context = context;
        buildLayout();
        btnRefresh.addActionListener(e -> refresh());
        chkDiscrepancyOnly.addActionListener(e -> refresh());
        tblHistory.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) showNote();
        });
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Delivery History · " + context.organization().getName());
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        JLabel hint = new JLabel("Confirmed deliveries and reported discrepancies.");
        hint.setFont(Theme.BODY);
        hint.setForeground(new Color(0x4A5560));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(hint);

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard(lblDeliveriesValue, "Deliveries confirmed"));
        stats.add(statCard(lblUnitsValue, "Units received"));
        stats.add(statCard(lblDiscrepancyValue, "With discrepancy"));

        chkDiscrepancyOnly.setFont(Theme.BODY);
        chkDiscrepancyOnly.setOpaque(false);
        btnRefresh.setFont(Theme.BODY);
        JPanel bar = new JPanel(new BorderLayout());
        bar.add(chkDiscrepancyOnly, BorderLayout.WEST);
        JPanel refreshBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        refreshBox.setOpaque(false);
        refreshBox.add(btnRefresh);
        bar.add(refreshBox, BorderLayout.EAST);
        UiKit.styleCard(bar);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(titles, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);
        top.add(bar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        UiKit.styleTable(tblHistory);
        UiKit.setColumnWidths(tblHistory, 100, 90, 230, 150, 80, 80, 110);
        tblHistory.getColumnModel().getColumn(6).setCellRenderer(new ResultRenderer());
        txtNoteView.setEditable(false);
        txtNoteView.setLineWrap(true);
        txtNoteView.setWrapStyleWord(true);
        txtNoteView.setFont(Theme.BODY);
        JScrollPane noteScroll = new JScrollPane(txtNoteView);
        noteScroll.setBorder(new LineBorder(Theme.BORDER));
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(UiKit.card("Confirmed deliveries", UiKit.scroll(tblHistory), null), BorderLayout.CENTER);
        center.add(UiKit.card("Note for selected delivery", noteScroll, null), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel statCard(JLabel value, String caption) {
        JPanel card = new JPanel(new BorderLayout());
        card.add(value, BorderLayout.PAGE_START);
        card.add(new JLabel(caption), BorderLayout.CENTER);
        UiKit.styleCard(card);
        value.setFont(Theme.TITLE.deriveFont(30f));
        value.setForeground(Theme.INK);
        return card;
    }

    /** Confirmed deliveries of this shelter, newest first. The totals always count all of them, even when filtered. */
    @Override
    public void refresh() {
        List<Delivery> all = new ArrayList<>();
        for (WorkRequest w : context.ecosystem().getAllRequests()) {
            if (w instanceof DeliveryAssignmentRequest a
                    && a.getDelivery().isConfirmed()
                    && a.getDelivery().getRequest().getSenderOrg() == context.organization()) {
                all.add(a.getDelivery());
            }
        }
        all.sort(Comparator.comparing(Delivery::getPickupDate).reversed());

        int units = 0, discrepancies = 0;
        for (Delivery d : all) {
            units += d.getReceivedQuantity();
            if (d.hasDiscrepancy()) discrepancies++;
        }
        lblDeliveriesValue.setText(String.valueOf(all.size()));
        lblUnitsValue.setText(String.valueOf(units));
        lblDiscrepancyValue.setText(String.valueOf(discrepancies));

        Delivery previous = selected();
        loading = true;
        shown.clear();
        model.setRowCount(0);
        for (Delivery d : all) {
            if (chkDiscrepancyOnly.isSelected() && !d.hasDiscrepancy()) continue;
            shown.add(d);
            model.addRow(new Object[] {d.getPickupDate(), d.getRequest().getId().substring(0, 8),
                    d.getRequest().getReceiverOrg().getName(), d.getVolunteer().getName(),
                    d.getExpectedQuantity(), d.getReceivedQuantity(),
                    d.hasDiscrepancy() ? "Discrepancy" : "Complete"});
        }
        loading = false;
        if (!shown.isEmpty()) {
            int row = Math.max(0, shown.indexOf(previous));
            tblHistory.setRowSelectionInterval(row, row);
        }
        showNote();
    }

    private Delivery selected() {
        int row = tblHistory.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    private void showNote() {
        Delivery d = selected();
        if (d == null) txtNoteView.setText("");
        else txtNoteView.setText(d.hasDiscrepancy() ? d.getDiscrepancyNote() : "Everything arrived. No note.");
    }

    /** Amber chip for a discrepancy, green chip for a complete delivery. */
    private static class ResultRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            setHorizontalAlignment(CENTER);
            setFont(Theme.BODY.deriveFont(Font.BOLD, 12f));
            boolean bad = "Discrepancy".equals(value);
            setBackground(bad ? new Color(0xFBE7BE) : Theme.GREEN);
            setForeground(bad ? Theme.INK : Color.WHITE);
            return this;
        }
    }
}
