package com.foodrescue.ui;

import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.service.ReportService;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReportsPanel extends JPanel {

    private static final Color INK = new Color(0x1B2733), PAPER = new Color(0xF5F6F1),
            GREEN = new Color(0x2F7D5B);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14),
            TITLE = new Font("Segoe UI", Font.BOLD, 20);

    private final Ecosystem ecosystem;
    private final ReportService reports = new ReportService();
    private final DefaultTableModel summaryModel = model("Measure", "Value");
    private final DefaultTableModel stockModel = model("Organization", "Total stock");

    public ReportsPanel(Ecosystem ecosystem) {
        this.ecosystem = ecosystem;
        setLayout(new BorderLayout(0, 16));
        setBackground(PAPER);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Reports");
        title.setFont(TITLE);
        title.setForeground(INK);
        top.add(title, BorderLayout.WEST);
        JButton refresh = new JButton("Refresh");
        refresh.setFont(BODY);
        refresh.setBackground(GREEN);
        refresh.setForeground(Color.WHITE);
        refresh.setOpaque(true);
        refresh.setBorderPainted(false);
        refresh.setFocusPainted(false);
        refresh.addActionListener(e -> refresh());
        top.add(refresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.add(titled("Summary", table(summaryModel)));
        center.add(titled("Stock by organization", table(stockModel)));
        add(center, BorderLayout.CENTER);

        // reload every time the screen becomes visible
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) refresh();
        });
        refresh();
    }

    public final void refresh() {
        var s = reports.summary(ecosystem);
        summaryModel.setRowCount(0);
        summaryModel.addRow(new Object[]{"Participating organizations", s.organizations()});
        summaryModel.addRow(new Object[]{"Donations received", s.donationsReceived()});
        summaryModel.addRow(new Object[]{"Food received from donations", s.donatedQuantityReceived()});
        summaryModel.addRow(new Object[]{"Deliveries in progress", s.deliveriesInProgress()});
        summaryModel.addRow(new Object[]{"Food delivered to shelters", s.quantityDistributedToShelters()});
        summaryModel.addRow(new Object[]{"Pending requests", s.pendingRequests()});
        summaryModel.addRow(new Object[]{"Completed requests", s.completedRequests()});
        summaryModel.addRow(new Object[]{"Food bank stock", s.foodBankStock()});

        stockModel.setRowCount(0);
        for (Map.Entry<String, Integer> e : reports.inventoryByOrganization(ecosystem).entrySet())
            stockModel.addRow(new Object[]{e.getKey(), e.getValue()});
    }

    private static JPanel titled(String text, JTable t) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(text);
        l.setFont(BODY.deriveFont(Font.BOLD));
        l.setForeground(INK);
        p.add(l, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setFont(BODY);
        t.setRowHeight(28);
        t.getTableHeader().setBackground(INK);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(BODY.deriveFont(Font.BOLD));
        return t;
    }
}