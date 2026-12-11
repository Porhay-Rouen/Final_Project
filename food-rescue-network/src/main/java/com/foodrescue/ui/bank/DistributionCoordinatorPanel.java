package com.foodrescue.ui.bank;

import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.service.WorkflowService;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DistributionCoordinatorPanel extends JPanel {

    private static final Color INK = new Color(0x1B2733), PAPER = new Color(0xF5F6F1),
            GREEN = new Color(0x2F7D5B), RED = new Color(0xA8433D), MENU = new Color(0xE2E6E0);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14),
            TITLE = new Font("Segoe UI", Font.BOLD, 20);

    private final WorkAreaContext ctx;
    private final WorkflowService workflow = new WorkflowService();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cards);
    private final DefaultTableModel requestsModel = model("Shelter", "Items", "Qty", "Status");
    private final DefaultTableModel allocatedModel = model("Shelter", "Allocated items", "Qty", "Status");
    private final JTable tblRequests = table(requestsModel);
    private final JTable tblAllocated = table(allocatedModel);
    private final List<JLabel> errorLabels = new java.util.ArrayList<>();
    private List<FoodRequest> shown = List.of();

    public DistributionCoordinatorPanel(WorkAreaContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(PAPER);
        add(buildMenu(), BorderLayout.WEST);
        cardsPanel.setBackground(PAPER);
        cardsPanel.add(buildRequests(), "requests");
        cardsPanel.add(buildAllocated(), "allocated");
        cardsPanel.add(buildReports(), "reports");
        add(cardsPanel, BorderLayout.CENTER);
        loadRequests();
        loadAllocated();
    }

    // ---------- building the screen ----------
    private JPanel buildMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(MENU);
        menu.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        menu.setPreferredSize(new Dimension(180, 0));
        menu.add(menuButton("Shelter requests", () -> { go("requests"); loadRequests(); }));
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuButton("Allocated food", () -> { go("allocated"); loadAllocated(); }));
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuButton("Reports", () -> go("reports")));
        return menu;
    }

    private JPanel buildRequests() {
        JPanel p = card("Shelter requests");
        p.add(new JScrollPane(tblRequests), BorderLayout.CENTER);
        JPanel south = new JPanel();
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        south.setOpaque(false);
        JLabel err = new JLabel(" ");
        err.setFont(BODY);
        errorLabels.add(err);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton approve = colorButton("Approve and allocate", GREEN, Color.WHITE);
        JButton reject = colorButton("Reject", RED, Color.WHITE);
        approve.addActionListener(e -> decide(true));
        reject.addActionListener(e -> decide(false));
        row.add(approve);
        row.add(reject);
        south.add(err);
        south.add(row);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildAllocated() {
        JPanel p = card("Allocated food");
        p.add(new JScrollPane(tblAllocated), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildReports() {
    return new com.foodrescue.ui.ReportsPanel(ctx.ecosystem());
        }
    // ---------- loading data ----------
    private void loadRequests() {
        requestsModel.setRowCount(0);
        shown = ctx.organization().getWorkQueue().getByType(FoodRequest.class).stream()
                .filter(r -> r.getStatus() == RequestStatus.SUBMITTED).toList();
        for (FoodRequest r : shown) {
            String items = r.getRequestedItems().stream()
                    .map(i -> i.name() + " x" + i.quantity())
                    .collect(Collectors.joining(", "));
            requestsModel.addRow(new Object[]{r.getSenderOrg().getName(), items,
                    r.getTotalQuantity(), r.getStatus()});
        }
    }

    private void loadAllocated() {
        allocatedModel.setRowCount(0);
        var list = ctx.organization().getWorkQueue().getByType(FoodRequest.class).stream()
                .filter(r -> r.getStatus() != RequestStatus.SUBMITTED
                          && r.getStatus() != RequestStatus.REJECTED).toList();
        for (FoodRequest r : list) {
            String items = r.getAllocatedItems().stream()
                    .map(i -> i.getName() + " x" + i.getQuantity())
                    .collect(Collectors.joining(", "));
            allocatedModel.addRow(new Object[]{r.getSenderOrg().getName(), items,
                    r.getAllocatedQuantity(), r.getStatus()});
        }
    }

    // ---------- actions ----------
    private void decide(boolean approve) {
        int row = tblRequests.getSelectedRow();
        if (row < 0) { msg("Select a request first.", false); return; }
        try {
            FoodRequest r = shown.get(row);
            if (approve) workflow.allocate(r, ctx.user());
            else workflow.rejectFoodRequest(r, ctx.user());
            msg(approve ? "Request approved and food allocated." : "Request rejected.", true);
            loadRequests();
            loadAllocated();
        } catch (RuntimeException ex) {
            msg(ex.getMessage(), false);
        }
    }

    private void go(String name) {
        cards.show(cardsPanel, name);
        msg(" ", true);
    }

    private void msg(String text, boolean ok) {
        for (JLabel l : errorLabels) {
        l.setForeground(ok ? GREEN : RED);
        l.setText(text);
    }
    }

    // ---------- small helpers ----------
    private static JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(PAPER);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel t = new JLabel(title);
        t.setFont(TITLE);
        t.setForeground(INK);
        p.add(t, BorderLayout.NORTH);
        return p;
    }

    private static JButton menuButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setForeground(INK);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JButton colorButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        return b;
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
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setBackground(INK);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(BODY.deriveFont(Font.BOLD));
        return t;
    }
}