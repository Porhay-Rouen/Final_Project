/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.delivery.Delivery;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.WorkRequest;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.service.WorkflowService;
import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author muykhim
 */
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

/** Shelter Intake Coordinator screen: deliveries on their way, and the form to confirm what arrived. */
public class IncomingDeliveriesPanel extends JPanel implements MenuShellPanel.Refreshable {

    private final WorkAreaContext context;
    private final WorkflowService workflow = new WorkflowService();
    private final List<DeliveryAssignmentRequest> shown = new ArrayList<>();   // same order as the rows
    private boolean loading;

    private final DefaultTableModel deliveriesModel = UiKit.readOnlyModel(
            "Request ID", "Food bank", "Volunteer", "Pickup date", "Expected", "Status");
    private final DefaultTableModel itemsModel = UiKit.readOnlyModel("Food", "Qty", "Expires");

    private final JTable tblDeliveries = new JTable(deliveriesModel);
    private final JTable tblExpectedItems = new JTable(itemsModel);
    private final JLabel lblRequestId = new JLabel("-");
    private final JLabel lblFoodBank = new JLabel("-");
    private final JLabel lblVolunteer = new JLabel("-");
    private final JLabel lblPickupDate = new JLabel("-");
    private final JLabel lblExpectedQty = new JLabel("-");
    private final JSpinner spnReceivedQty = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
    private final JTextArea txtDiscrepancyNote = new JTextArea(3, 20);
    private final JLabel lblConfirmError = new JLabel(" ");
    private final JLabel lblNoteHint = new JLabel(" ");
    private final JButton btnConfirmDelivery = new JButton("Confirm Delivery");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnRefresh = new JButton("Refresh");

    public IncomingDeliveriesPanel(WorkAreaContext context) {
        this.context = context;
        buildLayout();
        wireEvents();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header
        JLabel title = new JLabel("Incoming Deliveries · " + context.organization().getName());
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        JLabel hint = new JLabel("Deliveries from the food bank waiting to be confirmed.");
        hint.setFont(Theme.BODY);
        hint.setForeground(new Color(0x4A5560));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(hint);
        btnRefresh.setFont(Theme.BODY);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        JPanel refreshBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));   // keeps the button normal height
        refreshBox.setOpaque(false);
        refreshBox.add(btnRefresh);
        header.add(refreshBox, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Deliveries table (fixed height)
        UiKit.styleTable(tblDeliveries);
        UiKit.setColumnWidths(tblDeliveries, 90, 230, 160, 100, 80, 100);
        tblDeliveries.getColumnModel().getColumn(5).setCellRenderer(new UiKit.StatusCellRenderer());
        JScrollPane tableScroll = UiKit.scroll(tblDeliveries);
        tableScroll.setPreferredSize(new Dimension(0, 150));
        JPanel tableCard = UiKit.card("Deliveries not yet confirmed", tableScroll, null);

        // Left card: selected delivery
        JPanel info = new JPanel(new GridLayout(5, 2, 8, 6));
        info.setOpaque(false);
        addInfo(info, "Request", lblRequestId);
        addInfo(info, "Food bank", lblFoodBank);
        addInfo(info, "Volunteer", lblVolunteer);
        addInfo(info, "Pickup date", lblPickupDate);
        addInfo(info, "Expected total", lblExpectedQty);
        UiKit.styleTable(tblExpectedItems);
        UiKit.setColumnWidths(tblExpectedItems, 160, 50, 100);
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setOpaque(false);
        left.add(info, BorderLayout.NORTH);
        left.add(UiKit.scroll(tblExpectedItems), BorderLayout.CENTER);
        JPanel infoCard = UiKit.card("Selected delivery", left, null);

        // Right card: confirm form
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        UiKit.addField(form, "Quantity received", spnReceivedQty);
        spnReceivedQty.setMaximumSize(new Dimension(120, spnReceivedQty.getPreferredSize().height));
        txtDiscrepancyNote.setFont(Theme.BODY);
        txtDiscrepancyNote.setLineWrap(true);
        txtDiscrepancyNote.setWrapStyleWord(true);
        JScrollPane noteScroll = new JScrollPane(txtDiscrepancyNote);
        noteScroll.setBorder(new LineBorder(Theme.BORDER));
        UiKit.addField(form, "Note about missing food", noteScroll);
        noteScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        lblNoteHint.setFont(Theme.BODY.deriveFont(12f));
        lblNoteHint.setForeground(new Color(0x4A5560));
        lblConfirmError.setFont(Theme.BODY.deriveFont(13f));
        lblNoteHint.setAlignmentX(LEFT_ALIGNMENT);
        lblConfirmError.setAlignmentX(LEFT_ALIGNMENT);
        form.add(lblNoteHint);
        form.add(Box.createVerticalStrut(6));
        form.add(lblConfirmError);
        form.add(Box.createVerticalGlue());
        btnClear.setFont(Theme.BODY);
        UiKit.stylePrimary(btnConfirmDelivery);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnClear);
        buttons.add(btnConfirmDelivery);
        JPanel confirmCard = UiKit.card("Confirm receipt", form, buttons);

        JPanel details = new JPanel(new GridLayout(1, 2, 16, 0));
        details.setOpaque(false);
        details.add(infoCard);
        details.add(confirmCard);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(tableCard, BorderLayout.NORTH);
        center.add(details, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private static void addInfo(JPanel grid, String caption, JLabel value) {
        JLabel c = new JLabel(caption);
        c.setFont(Theme.BODY);
        c.setForeground(new Color(0x4A5560));
        value.setFont(Theme.BODY.deriveFont(java.awt.Font.BOLD, 14f));
        value.setForeground(Theme.INK);
        grid.add(c);
        grid.add(value);
    }

    private void wireEvents() {
        btnRefresh.addActionListener(e -> refresh());
        btnClear.addActionListener(e -> { showDetails(); UiKit.clearMessage(lblConfirmError); });
        btnConfirmDelivery.addActionListener(e -> confirm());
        tblDeliveries.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) { showDetails(); UiKit.clearMessage(lblConfirmError); }
        });
        spnReceivedQty.addChangeListener(e -> updateForm());
    }

    // ---------- loading ----------

    /** Deliveries for this shelter that are not confirmed yet. They live in the food bank's queue, so we search all requests. */
    @Override
    public void refresh() {
        DeliveryAssignmentRequest previous = selected();
        loading = true;
        shown.clear();
        deliveriesModel.setRowCount(0);
        List<DeliveryAssignmentRequest> list = new ArrayList<>();
        for (WorkRequest w : context.ecosystem().getAllRequests()) {
            if (w instanceof DeliveryAssignmentRequest a
                    && a.getDelivery().getRequest().getSenderOrg() == context.organization()
                    && !a.getDelivery().isConfirmed()
                    && (a.getStatus() == RequestStatus.ASSIGNED || a.getStatus() == RequestStatus.IN_PROGRESS)) {
                list.add(a);
            }
        }
        list.sort(Comparator.comparing((DeliveryAssignmentRequest a) -> a.getDelivery().getPickupDate()));
        for (DeliveryAssignmentRequest a : list) {
            Delivery d = a.getDelivery();
            shown.add(a);
            deliveriesModel.addRow(new Object[] {d.getRequest().getId().substring(0, 8),
                    d.getRequest().getReceiverOrg().getName(), d.getVolunteer().getName(),
                    d.getPickupDate(), d.getExpectedQuantity(), a.getStatus()});
        }
        loading = false;
        if (!shown.isEmpty()) {
            int row = Math.max(0, shown.indexOf(previous));
            tblDeliveries.setRowSelectionInterval(row, row);
        }
        showDetails();
        if (previous == null) UiKit.clearMessage(lblConfirmError);
    }

    private DeliveryAssignmentRequest selected() {
        int row = tblDeliveries.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    /** Fills the info card and resets the form for the selected delivery. */
    private void showDetails() {
        itemsModel.setRowCount(0);
        DeliveryAssignmentRequest a = selected();
        if (a == null) {
            for (JLabel l : new JLabel[] {lblRequestId, lblFoodBank, lblVolunteer, lblPickupDate, lblExpectedQty}) l.setText("-");
            spnReceivedQty.setModel(new SpinnerNumberModel(0, 0, 0, 1));
            txtDiscrepancyNote.setText("");
            updateForm();
            return;
        }
        Delivery d = a.getDelivery();
        lblRequestId.setText(d.getRequest().getId().substring(0, 8));
        lblFoodBank.setText(d.getRequest().getReceiverOrg().getName());
        lblVolunteer.setText(d.getVolunteer().getName());
        lblPickupDate.setText(String.valueOf(d.getPickupDate()));
        lblExpectedQty.setText(d.getExpectedQuantity() + " units");
        for (FoodItem item : d.getRequest().getAllocatedItems()) {
            itemsModel.addRow(new Object[] {item.getName(), item.getQuantity(), item.getExpirationDate()});
        }
        // The received quantity can only be between 0 and what was expected; it starts at "everything arrived"
        spnReceivedQty.setModel(new SpinnerNumberModel(d.getExpectedQuantity(), 0, d.getExpectedQuantity(), 1));
        txtDiscrepancyNote.setText("");
        updateForm();
    }

    /** The note is only needed when less food arrived than expected. Confirm needs an In Progress delivery. */
    private void updateForm() {
        DeliveryAssignmentRequest a = selected();
        boolean has = a != null;
        boolean inProgress = has && a.getStatus() == RequestStatus.IN_PROGRESS;
        int expected = has ? a.getDelivery().getExpectedQuantity() : 0;
        int received = (Integer) spnReceivedQty.getValue();
        boolean missing = has && received < expected;
        txtDiscrepancyNote.setEnabled(missing);
        txtDiscrepancyNote.setBackground(missing ? Color.WHITE : new Color(0xEEF0EA));
        if (!has) lblNoteHint.setText("Select a delivery.");
        else if (!inProgress) lblNoteHint.setText("The volunteer has not started this delivery yet.");
        else lblNoteHint.setText(missing ? "Required: " + (expected - received) + " unit(s) missing. Explain why."
                : "Everything arrived. No note needed.");
        spnReceivedQty.setEnabled(inProgress);
        btnClear.setEnabled(has);
        UiKit.enableAction(btnConfirmDelivery, inProgress, Theme.GREEN);
    }

    // ---------- action ----------

    private void confirm() {
        DeliveryAssignmentRequest a = selected();
        if (a == null) {
            UiKit.showError(lblConfirmError, "Select a delivery first.");
            return;
        }
        try {
            spnReceivedQty.commitEdit();
            int received = (Integer) spnReceivedQty.getValue();
            // WorkflowService checks the role, the status, the quantity range and the note
            workflow.confirmDelivery(a, context.user(), received, txtDiscrepancyNote.getText().trim());
            refresh();
            UiKit.showSuccess(lblConfirmError, "Delivery confirmed. " + received + " units added to your inventory.");
        } catch (ParseException ex) {
            UiKit.showError(lblConfirmError, "Quantity must be a whole number from 0 to "
                    + a.getDelivery().getExpectedQuantity() + ".");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            UiKit.showError(lblConfirmError, ex.getMessage());
        }
    }
}