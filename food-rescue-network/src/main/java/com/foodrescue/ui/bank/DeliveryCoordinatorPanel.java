package com.foodrescue.ui.bank;

import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.DonationCollectionRequest;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.service.WorkflowService;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DeliveryCoordinatorPanel extends JPanel {

    private static final Color INK = new Color(0x1B2733), PAPER = new Color(0xF5F6F1),
            GREEN = new Color(0x2F7D5B), RED = new Color(0xA8433D), MENU = new Color(0xE2E6E0);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14),
            TITLE = new Font("Segoe UI", Font.BOLD, 20);

    private final WorkAreaContext ctx;
    private final WorkflowService workflow = new WorkflowService();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cards);

    private final DefaultTableModel pickupModel = model("Supplier", "Items", "Qty", "Volunteer", "Status");
    private final DefaultTableModel toDeliverModel = model("Shelter", "Allocated items", "Qty", "Status");
    private final DefaultTableModel deliveryModel = model("Shelter", "Volunteer", "Pickup date", "Status");
    private final DefaultTableModel volunteerModel = model("Name", "Phone", "Available");
    private final JTable tblPickups = table(pickupModel);
    private final JTable tblToDeliver = table(toDeliverModel);
    private final JTable tblDeliveries = table(deliveryModel);
    private final JTable tblVolunteers = table(volunteerModel);

    private final JComboBox<String> cmbPickupVolunteer = new JComboBox<>();
    private final JComboBox<String> cmbDeliveryVolunteer = new JComboBox<>();
    private final JTextField txtPickupDate = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
    private final List<JLabel> errorLabels = new java.util.ArrayList<>();

    private List<DonationCollectionRequest> pickups = List.of();
    private List<FoodRequest> toDeliver = List.of();
    private List<DeliveryAssignmentRequest> deliveries = List.of();
    private List<Volunteer> available = List.of();

    public DeliveryCoordinatorPanel(WorkAreaContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(PAPER);
        add(buildMenu(), BorderLayout.WEST);
        cardsPanel.setBackground(PAPER);
        cardsPanel.add(buildPickups(), "pickups");
        cardsPanel.add(buildDeliveries(), "deliveries");
        cardsPanel.add(buildVolunteers(), "volunteers");
        cardsPanel.add(new com.foodrescue.ui.ReportsPanel(ctx.ecosystem()), "reports");
        add(cardsPanel, BorderLayout.CENTER);
        refreshAll();
    }

    // ---------- screens ----------
    private JPanel buildMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(MENU);
        menu.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        menu.setPreferredSize(new Dimension(180, 0));
        menu.add(menuButton("Pickups", () -> go("pickups")));
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuButton("Deliveries", () -> go("deliveries")));
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuButton("Volunteers", () -> go("volunteers")));
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuButton("Reports", () -> go("reports")));
        return menu;
    }

    private JPanel buildPickups() {
        JPanel p = card("Pickups from suppliers");
        p.add(new JScrollPane(tblPickups), BorderLayout.CENTER);
        JPanel row = flow();
        row.add(label("Volunteer:"));
        row.add(cmbPickupVolunteer);
        JButton assign = colorButton("Assign pickup", GREEN);
        JButton start = colorButton("Start pickup", GREEN);
        assign.addActionListener(e -> assignPickup());
        start.addActionListener(e -> startPickup());
        row.add(assign);
        row.add(start);
        p.add(row, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildDeliveries() {
        JPanel p = card("Deliveries to shelters");
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 16));
        center.setOpaque(false);
        center.add(titled("Approved requests waiting for a volunteer", tblToDeliver));
        center.add(titled("Deliveries", tblDeliveries));
        p.add(center, BorderLayout.CENTER);
        JPanel row = flow();
        row.add(label("Volunteer:"));
        row.add(cmbDeliveryVolunteer);
        row.add(label("Pickup date:"));
        txtPickupDate.setFont(BODY);
        row.add(txtPickupDate);
        JButton assign = colorButton("Assign delivery", GREEN);
        JButton start = colorButton("Start delivery", GREEN);
        assign.addActionListener(e -> assignDelivery());
        start.addActionListener(e -> startDelivery());
        row.add(assign);
        row.add(start);
        p.add(row, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildVolunteers() {
        JPanel p = card("Volunteers");
        p.add(new JScrollPane(tblVolunteers), BorderLayout.CENTER);
        return p;
    }

    // ---------- data ----------
    private void refreshAll() {
        var queue = ctx.organization().getWorkQueue();

        available = ctx.organization().getAvailableVolunteers();
        for (JComboBox<String> c : List.of(cmbPickupVolunteer, cmbDeliveryVolunteer)) {
            c.removeAllItems();
            for (Volunteer v : available) c.addItem(v.getName());
        }

        pickupModel.setRowCount(0);
        pickups = queue.getByType(DonationCollectionRequest.class).stream()
                .filter(r -> r.getStatus() == RequestStatus.APPROVED
                          || r.getStatus() == RequestStatus.ASSIGNED).toList();
        for (var r : pickups) {
            String items = r.getDonation().getItems().stream().map(FoodItem::getName)
                    .collect(Collectors.joining(", "));
            String vol = r.getPickupVolunteer() == null ? "-" : r.getPickupVolunteer().getName();
            pickupModel.addRow(new Object[]{r.getSenderOrg().getName(), items,
                    r.getTotalQuantity(), vol, r.getStatus()});
        }

        toDeliverModel.setRowCount(0);
        toDeliver = queue.getByType(FoodRequest.class).stream()
                .filter(r -> r.getStatus() == RequestStatus.APPROVED).toList();
        for (var r : toDeliver) {
            String items = r.getAllocatedItems().stream()
                    .map(i -> i.getName() + " x" + i.getQuantity()).collect(Collectors.joining(", "));
            toDeliverModel.addRow(new Object[]{r.getSenderOrg().getName(), items,
                    r.getAllocatedQuantity(), r.getStatus()});
        }

        deliveryModel.setRowCount(0);
        deliveries = queue.getByType(DeliveryAssignmentRequest.class);
        for (var d : deliveries) {
            var del = d.getDelivery();
            deliveryModel.addRow(new Object[]{del.getRequest().getSenderOrg().getName(),
                    del.getVolunteer().getName(), del.getPickupDate(), d.getStatus()});
        }

        volunteerModel.setRowCount(0);
        for (Volunteer v : ctx.organization().getVolunteers())
            volunteerModel.addRow(new Object[]{v.getName(), v.getPhone(), v.isAvailable() ? "Yes" : "No"});
    }

    // ---------- actions ----------
    private void assignPickup() {
        int row = tblPickups.getSelectedRow();
        int vol = cmbPickupVolunteer.getSelectedIndex();
        if (row < 0) { msg("Select a pickup first.", false); return; }
        if (vol < 0) { msg("No volunteer is available.", false); return; }
        run(() -> workflow.assignPickup(pickups.get(row), available.get(vol), ctx.user()),
                "Volunteer assigned to pickup.");
    }

    private void startPickup() {
        int row = tblPickups.getSelectedRow();
        if (row < 0) { msg("Select a pickup first.", false); return; }
        run(() -> workflow.startPickup(pickups.get(row), ctx.user()), "Pickup started.");
    }

    private void assignDelivery() {
        int row = tblToDeliver.getSelectedRow();
        int vol = cmbDeliveryVolunteer.getSelectedIndex();
        if (row < 0) { msg("Select an approved request first.", false); return; }
        if (vol < 0) { msg("No volunteer is available.", false); return; }
        LocalDate date;
        try { date = LocalDate.parse(txtPickupDate.getText().trim()); }
        catch (DateTimeParseException ex) { msg("Pickup date must look like 2026-12-31.", false); return; }
        run(() -> workflow.assignDelivery(toDeliver.get(row), available.get(vol), date, ctx.user()),
                "Delivery assigned.");
    }

    private void startDelivery() {
        int row = tblDeliveries.getSelectedRow();
        if (row < 0) { msg("Select a delivery first.", false); return; }
        run(() -> workflow.startDelivery(deliveries.get(row), ctx.user()), "Delivery started.");
    }

    private void run(Runnable action, String okMessage) {
        try {
            action.run();
            msg(okMessage, true);
            refreshAll();
        } catch (RuntimeException ex) {
            msg(ex.getMessage(), false);
        }
    }

    private void go(String name) {
        cards.show(cardsPanel, name);
        msg(" ", true);
        refreshAll();
    }

    private void msg(String text, boolean ok) {
        for (JLabel l : errorLabels) {
        l.setForeground(ok ? GREEN : RED);
        l.setText(text);
        }

    }

    // ---------- helpers ----------
    private JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(PAPER);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel t = new JLabel(title);
        t.setFont(TITLE);
        t.setForeground(INK);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(t, BorderLayout.WEST);
        JLabel err = new JLabel(" ");
        err.setFont(BODY);
        errorLabels.add(err);
        top.add(err, BorderLayout.SOUTH);;
        p.add(top, BorderLayout.NORTH);
        return p;
    }

    private static JPanel titled(String title, JTable t) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(title);
        l.setFont(BODY.deriveFont(Font.BOLD));
        p.add(l, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private static JPanel flow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        row.setOpaque(false);
        return row;
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY);
        return l;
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

    private static JButton colorButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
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