/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.org.OrganizationType;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.service.WorkflowService;
import com.foodrescue.ui.Theme;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;
/**
 *
 * @author muykhim
 */
/** Tab 1 of Food Transfers: ask another shelter to hand over some of its food. */
public class NewTransferPanel extends JPanel implements MenuShellPanel.Refreshable {

    private final WorkAreaContext context;
    private final WorkflowService workflow = new WorkflowService();
    private final List<RequestedItem> items = new ArrayList<>();      // the draft request
    private final DefaultTableModel itemsModel = UiKit.readOnlyModel("Food", "Quantity");
    private final DefaultTableModel stockModel = UiKit.readOnlyModel("Food", "Available", "Unit", "Expires");

    private final JComboBox<Organization> cmbDonorShelter = new JComboBox<>();
    private final JComboBox<String> cmbTransferFood = new JComboBox<>();
    private final JSpinner spnTransferQty = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JLabel lblTransferError = new JLabel(" ");
    private final JButton btnAddTransferItem = new JButton("Add to request");
    private final JButton btnRemoveTransferItem = new JButton("Remove selected");
    private final JButton btnSendTransfer = new JButton("Send Request");
    private final JTable tblDonorStock = new JTable(stockModel);
    private final JTable tblTransferItems = new JTable(itemsModel);

    public NewTransferPanel(WorkAreaContext context) {
        this.context = context;
        // Only OTHER shelters can be asked for food
        context.ecosystem().getAllOrganizations().stream()
                .filter(o -> o.getType() == OrganizationType.SHELTER && o != context.organization())
                .forEach(cmbDonorShelter::addItem);
        buildLayout();
        wireEvents();
        refresh();
    }

    private void buildLayout() {
        setLayout(new GridLayout(1, 2, 16, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(16, 0, 0, 0));

        // Left card: the form
        cmbTransferFood.setEditable(true);
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        UiKit.styleCard(form);
        UiKit.addField(form, "Request food from", cmbDonorShelter);
        UiKit.addField(form, "Food name", cmbTransferFood);
        UiKit.addField(form, "Quantity", spnTransferQty);
        spnTransferQty.setPreferredSize(new Dimension(120, spnTransferQty.getPreferredSize().height));
        spnTransferQty.setMaximumSize(new Dimension(120, spnTransferQty.getPreferredSize().height));
        lblTransferError.setFont(Theme.BODY.deriveFont(13f));
        btnAddTransferItem.setFont(Theme.BODY);
        lblTransferError.setAlignmentX(LEFT_ALIGNMENT);
        btnAddTransferItem.setAlignmentX(LEFT_ALIGNMENT);
        form.add(lblTransferError);
        form.add(Box.createVerticalStrut(16));
        form.add(btnAddTransferItem);
        form.add(Box.createVerticalGlue());

        // Right column: what the other shelter has, and the draft request
        UiKit.styleTable(tblDonorStock);
        UiKit.setColumnWidths(tblDonorStock, 150, 80, 70, 100);
        UiKit.styleTable(tblTransferItems);
        UiKit.setColumnWidths(tblTransferItems, 220, 80);
        JPanel stockCard = UiKit.card("Food available at the other shelter", UiKit.scroll(tblDonorStock), null);

        btnRemoveTransferItem.setFont(Theme.BODY);
        UiKit.stylePrimary(btnSendTransfer);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnRemoveTransferItem);
        buttons.add(btnSendTransfer);
        JPanel draftCard = UiKit.card("Items in this transfer request", UiKit.scroll(tblTransferItems), buttons);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 12));
        right.setOpaque(false);
        right.add(stockCard);
        right.add(draftCard);

        add(form);
        add(right);
    }

    private void wireEvents() {
        btnAddTransferItem.addActionListener(e -> addItem());
        btnRemoveTransferItem.addActionListener(e -> removeSelected());
        btnSendTransfer.addActionListener(e -> send());
        cmbDonorShelter.addActionListener(e -> loadDonorStock());
    }

    // ---------- actions ----------

    private void addItem() {
        try {
            spnTransferQty.commitEdit();   // accept a number typed into the spinner
            RequestedItem item = new RequestedItem(foodText(), (Integer) spnTransferQty.getValue());
            boolean merged = false;
            for (int i = 0; i < items.size(); i++) {      // same food again: add to the same line
                if (items.get(i).name().equalsIgnoreCase(item.name())) {
                    items.set(i, new RequestedItem(items.get(i).name(), items.get(i).quantity() + item.quantity()));
                    merged = true;
                    break;
                }
            }
            if (!merged) items.add(item);
            refreshItems();
            foodEditor().setText("");
            spnTransferQty.setValue(1);
            UiKit.clearMessage(lblTransferError);
        } catch (ParseException ex) {
            UiKit.showError(lblTransferError, "Quantity must be a whole number.");
        } catch (IllegalArgumentException ex) {
            UiKit.showError(lblTransferError, ex.getMessage());
        }
    }

    private void removeSelected() {
        int row = tblTransferItems.getSelectedRow();
        if (row < 0) {
            UiKit.showError(lblTransferError, "Select an item to remove.");
            return;
        }
        items.remove(row);
        refreshItems();
        UiKit.clearMessage(lblTransferError);
    }

    /** Sends the draft to the other shelter through WorkflowService (it checks role and items). */
    private void send() {
        try {
            Organization donor = (Organization) cmbDonorShelter.getSelectedItem();
            workflow.requestRedistribution(context.user(), donor, new ArrayList<>(items));
            items.clear();
            refreshItems();
            UiKit.showSuccess(lblTransferError, "Request sent to " + donor.getName() + ". See the Transfers tab.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            UiKit.showError(lblTransferError, ex.getMessage());
        }
    }

    // ---------- helpers ----------

    private void refreshItems() {
        itemsModel.setRowCount(0);
        for (RequestedItem item : items) itemsModel.addRow(new Object[] {item.name(), item.quantity()});
    }

    /** Shows what the selected shelter has, and offers those food names in the Food name box. */
    private void loadDonorStock() {
        Organization donor = (Organization) cmbDonorShelter.getSelectedItem();
        String typed = foodText();
        stockModel.setRowCount(0);
        cmbTransferFood.removeAllItems();
        if (donor != null) {
            donor.getInventory().getItems().stream()
                    .filter(i -> !i.isExpired())
                    .sorted(Comparator.comparing(FoodItem::getExpirationDate))
                    .forEach(i -> stockModel.addRow(new Object[] {
                            i.getName(), i.getQuantity(), i.getUnit(), i.getExpirationDate()}));
            donor.getInventory().getItems().stream()
                    .filter(i -> !i.isExpired()).map(FoodItem::getName).distinct().sorted()
                    .forEach(cmbTransferFood::addItem);
        }
        foodEditor().setText(typed);   // keep what the user was typing
    }

    private JTextComponent foodEditor() {
        return (JTextComponent) cmbTransferFood.getEditor().getEditorComponent();
    }

    private String foodText() { return foodEditor().getText().trim(); }

    /** Called every time the tab is shown: fresh stock of the other shelter, no old message. */
    @Override
    public void refresh() {
        loadDonorStock();
        refreshItems();
        UiKit.clearMessage(lblTransferError);
    }
}
