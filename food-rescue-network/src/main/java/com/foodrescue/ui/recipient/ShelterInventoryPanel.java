/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.food.Inventory;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author muykhim
 */
public class ShelterInventoryPanel extends JPanel implements MenuShellPanel.Refreshable {

    /**
     * Creates new form ShelterInventoryPanel
     */
    private static final Color SOON = new Color(0xFBE7BE);      // amber: expires within 7 days
    private static final Color EXPIRED = new Color(0xF3D6D3);   // red tint: already expired
    private static final Color GRAY = new Color(0x4A5560);
    private static final String ALL = "All items";
    private static final String EXPIRING = "Expiring within 7 days";

    private final WorkAreaContext context;
    private final List<FoodItem> shown = new ArrayList<>();   // same order as the table rows
    private final DefaultTableModel model =
            UiKit.readOnlyModel("Food", "Quantity", "Unit", "Expires", "Days left");

    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {ALL, EXPIRING});
    private final JButton btnRefresh = new JButton("Refresh");
    private final JTable tblInventory = new JTable(model);
    private final JLabel lblTotalUnits = new JLabel();
    
    public ShelterInventoryPanel(WorkAreaContext context) {
        this.context = context;
        buildLayout();
        wireEvents();
        refresh();
    }
    
    private void buildLayout() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Title and hint
        JLabel title = new JLabel("Shelter Inventory · " + context.organization().getName());
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        JLabel hint = new JLabel("Read-only view of the food on hand. Stock changes when deliveries and transfers are completed.");
        hint.setFont(Theme.BODY);
        hint.setForeground(GRAY);
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(hint);

        // Search / filter bar
        JLabel lblSearch = new JLabel("Search");
        JLabel lblShow = new JLabel("Show");
        for (JLabel l : new JLabel[] {lblSearch, lblShow}) l.setFont(Theme.BODY);
        txtSearch.setFont(Theme.BODY);
        cmbFilter.setFont(Theme.BODY);
        btnRefresh.setFont(Theme.BODY);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(lblSearch);
        left.add(txtSearch);
        left.add(lblShow);
        left.add(cmbFilter);
        JPanel bar = new JPanel(new BorderLayout());
        bar.add(left, BorderLayout.WEST);
        bar.add(btnRefresh, BorderLayout.EAST);
        UiKit.styleCard(bar);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(titles, BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // Table
        UiKit.styleTable(tblInventory);
        UiKit.setColumnWidths(tblInventory, 240, 90, 90, 120, 100);
        tblInventory.setDefaultRenderer(Object.class, new RowRenderer());
        JScrollPane scroll = new JScrollPane(tblInventory);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);

        // Legend and total
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        legend.setOpaque(false);
        legend.add(legendLabel("Expires within 7 days", SOON));
        legend.add(legendLabel("Expired", EXPIRED));
        lblTotalUnits.setFont(Theme.BODY.deriveFont(java.awt.Font.BOLD));
        lblTotalUnits.setForeground(Theme.INK);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(legend, BorderLayout.WEST);
        south.add(lblTotalUnits, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);
    }

    private static JLabel legendLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.BODY.deriveFont(12f));
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(new EmptyBorder(3, 8, 3, 8));
        return label;
    }

    private void wireEvents() {
        btnRefresh.addActionListener(e -> refresh());
        cmbFilter.addActionListener(e -> refresh());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });
    }

    /** Reloads the table from the shelter's inventory, applying the search text and filter. */
    @Override
    public void refresh() {
        Inventory inventory = context.organization().getInventory();
        String query = txtSearch.getText().trim().toLowerCase();
        boolean onlyExpiring = EXPIRING.equals(cmbFilter.getSelectedItem());

        shown.clear();
        model.setRowCount(0);
        inventory.getItems().stream()
                .filter(item -> item.getName().toLowerCase().contains(query))
                .filter(item -> !onlyExpiring || daysLeft(item) <= 7)
                .sorted(Comparator.comparing(FoodItem::getExpirationDate))   // soonest to expire first
                .forEach(item -> {
                    shown.add(item);
                    long days = daysLeft(item);
                    model.addRow(new Object[] {item.getName(), item.getQuantity(), item.getUnit(),
                            item.getExpirationDate(), days < 0 ? "Expired" : days});
                });

        int batches = inventory.getItems().size();
        lblTotalUnits.setText("Total: " + inventory.getTotalQuantity() + " units in "
                + batches + (batches == 1 ? " batch" : " batches"));
    }

    private static long daysLeft(FoodItem item) {
        return ChronoUnit.DAYS.between(LocalDate.now(), item.getExpirationDate());
    }

    /** Colors a whole row amber (expires soon) or red (expired). */
    private class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            if (!selected) {
                long days = daysLeft(shown.get(table.convertRowIndexToModel(row)));
                setBackground(days < 0 ? EXPIRED : days <= 7 ? SOON : Color.WHITE);
                setForeground(Theme.INK);
            }
            return this;
        }
    }
}

    