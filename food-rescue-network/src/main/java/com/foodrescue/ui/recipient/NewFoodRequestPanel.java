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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

/**
 *
 * @author muykhim
 */
/** Shelter Manager screen: build a list of foods and send it to the food bank as a request. */
public class NewFoodRequestPanel extends JPanel implements MenuShellPanel.Refreshable {

    private final WorkAreaContext context;
    private final WorkflowService workflow = new WorkflowService();
    private final List<RequestedItem> items = new ArrayList<>();      // the draft request
    private final DefaultTableModel itemsModel = UiKit.readOnlyModel("Food", "Quantity");
    private boolean loading;   // true while the food-name list is rebuilt, so hints are not updated

    private final JComboBox<Organization> cmbFoodBank = new JComboBox<>();
    private final JComboBox<String> cmbFoodName = new JComboBox<>();
    private final JSpinner spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JLabel lblStockHint = new JLabel(" ");
    private final JLabel lblFormError = new JLabel(" ");
    private final JButton btnAddItem = new JButton("Add to request");
    private final JButton btnRemoveItem = new JButton("Remove selected");
    private final JButton btnClearForm = new JButton("Clear");
    private final JButton btnSubmitRequest = new JButton("Submit Request");
    private final JTable tblRequestItems = new JTable(itemsModel);
    private final JLabel lblTotalItems = new JLabel();

    public NewFoodRequestPanel(WorkAreaContext context) {
        this.context = context;
        // Only real food bank organizations can receive requests (not the distribution center)
        context.ecosystem().getAllOrganizations().stream()
                .filter(o -> o.getType() == OrganizationType.FOOD_BANK)
                .forEach(cmbFoodBank::addItem);
        buildLayout();
        wireEvents();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("New Food Request");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        JLabel hint = new JLabel("Ask the food bank for food. Add one or more items, then submit.");
        hint.setFont(Theme.BODY);
        hint.setForeground(new Color(0x4A5560));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(hint);
        add(titles, BorderLayout.NORTH);

        // Left card: the form
        cmbFoodName.setEditable(true);
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        UiKit.styleCard(form);
        addField(form, "Request from", cmbFoodBank);
        addField(form, "Food name", cmbFoodName);
        addField(form, "Quantity", spnQuantity);
        spnQuantity.setPreferredSize(new Dimension(120, spnQuantity.getPreferredSize().height));
        spnQuantity.setMaximumSize(new Dimension(120, spnQuantity.getPreferredSize().height));
        lblStockHint.setFont(Theme.BODY.deriveFont(12f));
        lblStockHint.setForeground(new Color(0x4A5560));
        lblFormError.setFont(Theme.BODY.deriveFont(13f));
        btnAddItem.setFont(Theme.BODY);
        for (JComponent c : new JComponent[] {lblStockHint, lblFormError, btnAddItem}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        form.add(lblStockHint);
        form.add(Box.createVerticalStrut(8));
        form.add(lblFormError);
        form.add(Box.createVerticalStrut(16));
        form.add(btnAddItem);
        form.add(Box.createVerticalGlue());

        // Right card: the draft request
        JPanel list = new JPanel(new BorderLayout(0, 12));
        UiKit.styleCard(list);
        JLabel listTitle = new JLabel("Items in this request");
        listTitle.setFont(Theme.BODY.deriveFont(Font.BOLD, 15f));
        listTitle.setForeground(Theme.INK);
        list.add(listTitle, BorderLayout.NORTH);
        UiKit.styleTable(tblRequestItems);
        UiKit.setColumnWidths(tblRequestItems, 260, 80);
        JScrollPane scroll = new JScrollPane(tblRequestItems);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        list.add(scroll, BorderLayout.CENTER);

        lblTotalItems.setFont(Theme.BODY);
        lblTotalItems.setForeground(Theme.INK);
        btnRemoveItem.setFont(Theme.BODY);
        btnClearForm.setFont(Theme.BODY);
        UiKit.stylePrimary(btnSubmitRequest);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnRemoveItem);
        buttons.add(btnClearForm);
        buttons.add(btnSubmitRequest);
        JPanel bottom = new JPanel(new BorderLayout(0, 8));   // total on top, buttons below
        bottom.setOpaque(false);
        bottom.add(lblTotalItems, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        list.add(bottom, BorderLayout.SOUTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 16, 0));
        columns.setOpaque(false);
        columns.add(form);
        columns.add(list);
        add(columns, BorderLayout.CENTER);
    }

    /** A bold label above an input, full width, left aligned. */
    private static void addField(JPanel form, String label, JComponent input) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.BODY.deriveFont(Font.BOLD, 13f));
        l.setForeground(Theme.INK);
        l.setAlignmentX(LEFT_ALIGNMENT);
        input.setFont(Theme.BODY);
        input.setAlignmentX(LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, input.getPreferredSize().height));
        form.add(l);
        form.add(Box.createVerticalStrut(4));
        form.add(input);
        form.add(Box.createVerticalStrut(12));
    }

    private void wireEvents() {
        btnAddItem.addActionListener(e -> addItem());
        btnRemoveItem.addActionListener(e -> removeSelected());
        btnClearForm.addActionListener(e -> clearAll());
        btnSubmitRequest.addActionListener(e -> submit());
        cmbFoodBank.addActionListener(e -> { loadFoodNames(); updateStockHint(); });
        foodNameEditor().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateStockHint(); }
            @Override public void removeUpdate(DocumentEvent e) { updateStockHint(); }
            @Override public void changedUpdate(DocumentEvent e) { updateStockHint(); }
        });
    }

    // ---------- actions ----------

    private void addItem() {
        try {
            spnQuantity.commitEdit();   // accept a number the user typed into the spinner
            // RequestedItem checks the name and the quantity and throws IllegalArgumentException
            RequestedItem item = new RequestedItem(foodNameText(), (Integer) spnQuantity.getValue());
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
            foodNameEditor().setText("");
            spnQuantity.setValue(1);
            UiKit.clearMessage(lblFormError);
        } catch (ParseException ex) {
            UiKit.showError(lblFormError, "Quantity must be a whole number.");
        } catch (IllegalArgumentException ex) {
            UiKit.showError(lblFormError, ex.getMessage());
        }
    }

    private void removeSelected() {
        int row = tblRequestItems.getSelectedRow();
        if (row < 0) {
            UiKit.showError(lblFormError, "Select an item to remove.");
            return;
        }
        items.remove(row);
        refreshItems();
        UiKit.clearMessage(lblFormError);
    }

    private void clearAll() {
        items.clear();
        refreshItems();
        foodNameEditor().setText("");
        spnQuantity.setValue(1);
        UiKit.clearMessage(lblFormError);
    }

    /** Sends the draft to the food bank through WorkflowService (it checks the role and the items). */
    private void submit() {
        try {
            Organization bank = (Organization) cmbFoodBank.getSelectedItem();
            workflow.submitFoodRequest(context.user(), bank, new ArrayList<>(items));
            items.clear();
            refreshItems();
            UiKit.showSuccess(lblFormError, "Request sent to " + bank.getName() + ".");
        } catch (IllegalArgumentException | SecurityException ex) {
            UiKit.showError(lblFormError, ex.getMessage());
        }
    }

    // ---------- helpers ----------

    private void refreshItems() {
        itemsModel.setRowCount(0);
        int units = 0;
        for (RequestedItem item : items) {
            itemsModel.addRow(new Object[] {item.name(), item.quantity()});
            units += item.quantity();
        }
        lblTotalItems.setText(items.size() + (items.size() == 1 ? " item" : " items") + " · " + units + " units");
    }

    /** Fills the food-name list with what the selected food bank has in stock. */
    private void loadFoodNames() {
        Organization bank = (Organization) cmbFoodBank.getSelectedItem();
        String typed = foodNameText();
        loading = true;
        cmbFoodName.removeAllItems();
        if (bank != null) {
            bank.getInventory().getItems().stream()
                    .filter(i -> !i.isExpired())
                    .map(FoodItem::getName)
                    .distinct().sorted()
                    .forEach(cmbFoodName::addItem);
        }
        foodNameEditor().setText(typed);   // keep what the user was typing
        loading = false;
    }

    private void updateStockHint() {
        if (loading) return;
        Organization bank = (Organization) cmbFoodBank.getSelectedItem();
        String name = foodNameText();
        if (bank == null || name.isEmpty()) {
            lblStockHint.setText("Pick or type a food name to see the food bank's stock.");
        } else {
            lblStockHint.setText("Food bank stock for " + name + ": "
                    + bank.getInventory().getQuantity(name) + " available");
        }
    }

    private JTextComponent foodNameEditor() {
        return (JTextComponent) cmbFoodName.getEditor().getEditorComponent();
    }

    private String foodNameText() { return foodNameEditor().getText().trim(); }

    /** Called every time the screen is shown: new stock at the food bank, no old message. */
    @Override
    public void refresh() {
        loadFoodNames();
        updateStockHint();
        refreshItems();
        UiKit.clearMessage(lblFormError);
    }
}
