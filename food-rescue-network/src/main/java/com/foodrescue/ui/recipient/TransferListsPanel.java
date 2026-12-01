/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.exception.InventoryException;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.FoodRedistributionRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.service.WorkflowService;
import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author muykhim
 */
/**
 * Tab 2 of Food Transfers. Top: requests other shelters sent to us (we approve or reject).
 * Bottom: requests we sent (we mark them received once the food arrived).
 */
public class TransferListsPanel extends JPanel implements MenuShellPanel.Refreshable {

    private final WorkAreaContext context;
    private final WorkflowService workflow = new WorkflowService();
    private final List<FoodRedistributionRequest> incoming = new ArrayList<>();   // same order as the rows
    private final List<FoodRedistributionRequest> outgoing = new ArrayList<>();

    private final DefaultTableModel incomingModel = UiKit.readOnlyModel("Created", "Requested by", "Items", "Quantity", "Status");
    private final DefaultTableModel outgoingModel = UiKit.readOnlyModel("Created", "Requested from", "Items", "Quantity", "Status");
    private final JTable tblIncomingTransfers = new JTable(incomingModel);
    private final JTable tblOutgoingTransfers = new JTable(outgoingModel);
    private final JButton btnApproveTransfer = new JButton("Approve");
    private final JButton btnRejectTransfer = new JButton("Reject");
    private final JButton btnMarkReceived = new JButton("Mark as Received");
    private final JLabel lblTransferMsg = new JLabel(" ");

    public TransferListsPanel(WorkAreaContext context) {
        this.context = context;
        buildLayout();
        wireEvents();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 8));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 0, 0, 0));

        for (JTable t : new JTable[] {tblIncomingTransfers, tblOutgoingTransfers}) {
            UiKit.styleTable(t);
            UiKit.setColumnWidths(t, 100, 190, 230, 70, 100);
            t.getColumnModel().getColumn(4).setCellRenderer(new UiKit.StatusCellRenderer());
        }

        JPanel incomingButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        incomingButtons.setOpaque(false);
        incomingButtons.add(btnApproveTransfer);
        incomingButtons.add(btnRejectTransfer);
        JPanel outgoingButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        outgoingButtons.setOpaque(false);
        outgoingButtons.add(btnMarkReceived);

        JPanel lists = new JPanel(new GridLayout(2, 1, 0, 12));
        lists.setOpaque(false);
        lists.add(UiKit.card("Incoming requests (another shelter asks us for food)",
                UiKit.scroll(tblIncomingTransfers), incomingButtons));
        lists.add(UiKit.card("My transfer requests (we asked another shelter)",
                UiKit.scroll(tblOutgoingTransfers), outgoingButtons));
        add(lists, BorderLayout.CENTER);

        lblTransferMsg.setFont(Theme.BODY.deriveFont(13f));
        add(lblTransferMsg, BorderLayout.SOUTH);
    }

    private void wireEvents() {
        btnApproveTransfer.addActionListener(e -> run(
                () -> workflow.approveRedistribution(selected(tblIncomingTransfers, incoming), context.user()),
                "Approved. The food left your inventory and is on its way."));
        btnRejectTransfer.addActionListener(e -> run(
                () -> workflow.rejectRedistribution(selected(tblIncomingTransfers, incoming), context.user()),
                "Request rejected."));
        btnMarkReceived.addActionListener(e -> run(
                () -> workflow.completeRedistribution(selected(tblOutgoingTransfers, outgoing), context.user()),
                "Marked as received. The food is now in your inventory."));
        tblIncomingTransfers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateButtons();
        });
        tblOutgoingTransfers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateButtons();
        });
    }

    /** Runs one workflow step and shows its result. Backend rule errors become a red message. */
    private void run(Runnable action, String success) {
        try {
            action.run();
            reload();
            UiKit.showSuccess(lblTransferMsg, success);
        } catch (IllegalArgumentException | IllegalStateException | SecurityException | InventoryException ex) {
            reload();
            UiKit.showError(lblTransferMsg, ex.getMessage());
        }
    }

    /** The request on the selected row, or an error message when nothing is selected. */
    private static FoodRedistributionRequest selected(JTable table, List<FoodRedistributionRequest> rows) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= rows.size()) throw new IllegalArgumentException("Select a request first.");
        return rows.get(row);
    }

    /** Reloads both tables and keeps the selected requests selected. */
    private void reload() {
        FoodRedistributionRequest inSel = selectedOrNull(tblIncomingTransfers, incoming);
        FoodRedistributionRequest outSel = selectedOrNull(tblOutgoingTransfers, outgoing);
        Organization shelter = context.organization();

        incoming.clear();
        outgoing.clear();
        incomingModel.setRowCount(0);
        outgoingModel.setRowCount(0);
        List<FoodRedistributionRequest> all = new ArrayList<>(
                shelter.getWorkQueue().getByType(FoodRedistributionRequest.class));
        all.sort(Comparator.comparing(FoodRedistributionRequest::getCreatedAt).reversed());
        for (FoodRedistributionRequest r : all) {
            if (r.getReceiverOrg() == shelter) {
                incoming.add(r);
                incomingModel.addRow(row(r, r.getSenderOrg()));
            } else {
                outgoing.add(r);
                outgoingModel.addRow(row(r, r.getReceiverOrg()));
            }
        }
        reselect(tblIncomingTransfers, incoming, inSel);
        reselect(tblOutgoingTransfers, outgoing, outSel);
        updateButtons();
    }

    private static Object[] row(FoodRedistributionRequest r, Organization otherShelter) {
        String items = r.getRequestedItems().stream()
                .map((RequestedItem i) -> i.name() + " x" + i.quantity())
                .collect(Collectors.joining(", "));
        return new Object[] {UiKit.date(r.getCreatedAt()), otherShelter.getName(), items,
                r.getTotalQuantity(), r.getStatus()};
    }

    private static FoodRedistributionRequest selectedOrNull(JTable table, List<FoodRedistributionRequest> rows) {
        int row = table.getSelectedRow();
        return row >= 0 && row < rows.size() ? rows.get(row) : null;
    }

    private static void reselect(JTable table, List<FoodRedistributionRequest> rows, FoodRedistributionRequest previous) {
        int index = previous == null ? -1 : rows.indexOf(previous);
        if (index >= 0) table.setRowSelectionInterval(index, index);
    }

    /** Approve and Reject only for a Submitted incoming request; Mark as Received only for an Approved one. */
    private void updateButtons() {
        FoodRedistributionRequest in = selectedOrNull(tblIncomingTransfers, incoming);
        FoodRedistributionRequest out = selectedOrNull(tblOutgoingTransfers, outgoing);
        boolean canAnswer = in != null && in.getStatus() == RequestStatus.SUBMITTED;
        boolean canReceive = out != null && out.getStatus() == RequestStatus.APPROVED;
        UiKit.enableAction(btnApproveTransfer, canAnswer, Theme.GREEN);
        UiKit.enableAction(btnRejectTransfer, canAnswer, Theme.RED);
        UiKit.enableAction(btnMarkReceived, canReceive, Theme.GREEN);
    }

    /** Called every time the tab is shown. */
    @Override
    public void refresh() {
        reload();
        UiKit.clearMessage(lblTransferMsg);
    }
}