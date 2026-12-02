/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;
import com.foodrescue.model.delivery.Delivery;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.request.WorkRequest;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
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
/** Shelter Manager screen: every food request of this shelter, with items, status history and delivery. */
public class MyRequestsPanel extends JPanel implements MenuShellPanel.Refreshable {

    private static final String ALL = "All statuses";
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private final WorkAreaContext context;
    private final List<FoodRequest> shown = new ArrayList<>();   // same order as the table rows
    private boolean loading;                                      // true while the table is rebuilt

    private final DefaultTableModel requestsModel = UiKit.readOnlyModel(
            "Created", "Request ID", "Food bank", "Requested", "Allocated", "Status");
    private final DefaultTableModel detailModel = UiKit.readOnlyModel("Food", "Requested", "Allocated");
    private final DefaultTableModel historyModel = UiKit.readOnlyModel("Status", "When", "By");

    private final JComboBox<String> cmbStatusFilter = new JComboBox<>();
    private final JButton btnRefresh = new JButton("Refresh");
    private final JTable tblMyRequests = new JTable(requestsModel);
    private final JTable tblDetailItems = new JTable(detailModel);
    private final JTable tblHistory = new JTable(historyModel);
    private final JLabel lblDeliveryInfo = new JLabel(" ");

    public MyRequestsPanel(WorkAreaContext context) {
        this.context = context;
        cmbStatusFilter.addItem(ALL);
        for (RequestStatus s : RequestStatus.values()) cmbStatusFilter.addItem(s.toString());
        buildLayout();
        wireEvents();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Title and filter bar
        JLabel title = new JLabel("My Requests · " + context.organization().getName());
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        JLabel hint = new JLabel("Track every food request sent to the food bank. Select a row to see its details.");
        hint.setFont(Theme.BODY);
        hint.setForeground(new Color(0x4A5560));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(hint);

        JLabel lblStatus = new JLabel("Status");
        lblStatus.setFont(Theme.BODY);
        cmbStatusFilter.setFont(Theme.BODY);
        btnRefresh.setFont(Theme.BODY);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(lblStatus);
        left.add(cmbStatusFilter);
        JPanel bar = new JPanel(new BorderLayout());
        bar.add(left, BorderLayout.WEST);
        bar.add(btnRefresh, BorderLayout.EAST);
        UiKit.styleCard(bar);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(titles, BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // Requests table (fixed height) and the two detail cards below it
        UiKit.styleTable(tblMyRequests);
        UiKit.setColumnWidths(tblMyRequests, 100, 90, 240, 80, 80, 110);
        tblMyRequests.getColumnModel().getColumn(5).setCellRenderer(new UiKit.StatusCellRenderer());
        JScrollPane requestsScroll = scroll(tblMyRequests);
        requestsScroll.setPreferredSize(new Dimension(0, 190));

        UiKit.styleTable(tblDetailItems);
        UiKit.setColumnWidths(tblDetailItems, 180, 80, 80);
        UiKit.styleTable(tblHistory);
        UiKit.setColumnWidths(tblHistory, 110, 100, 170);
        tblHistory.getColumnModel().getColumn(0).setCellRenderer(new UiKit.StatusCellRenderer());

        lblDeliveryInfo.setFont(Theme.BODY.deriveFont(13f));
        lblDeliveryInfo.setForeground(Theme.INK);
        JPanel itemsCard = card("Items in selected request", scroll(tblDetailItems), lblDeliveryInfo);
        JPanel historyCard = card("Status history", scroll(tblHistory), null);
        JPanel details = new JPanel(new GridLayout(1, 2, 16, 0));
        details.setOpaque(false);
        details.add(itemsCard);
        details.add(historyCard);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(requestsScroll, BorderLayout.NORTH);
        center.add(details, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        return scroll;
    }

    /** A white card with a bold title, some content and an optional line at the bottom. */
    private static JPanel card(String title, JComponent content, JComponent footer) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        UiKit.styleCard(card);
        JLabel label = new JLabel(title);
        label.setFont(Theme.BODY.deriveFont(Font.BOLD, 14f));
        label.setForeground(Theme.INK);
        card.add(label, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        if (footer != null) card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void wireEvents() {
        btnRefresh.addActionListener(e -> refresh());
        cmbStatusFilter.addActionListener(e -> refresh());
        tblMyRequests.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) showDetails();
        });
    }

    /** Reloads the requests (newest first) and keeps the selected request selected if it is still listed. */
    @Override
    public void refresh() {
        FoodRequest previous = selectedRequest();
        String filter = (String) cmbStatusFilter.getSelectedItem();

        loading = true;
        shown.clear();
        requestsModel.setRowCount(0);
        context.organization().getWorkQueue().getByType(FoodRequest.class).stream()
                .filter(r -> ALL.equals(filter) || r.getStatus().toString().equals(filter))
                .sorted(Comparator.comparing(FoodRequest::getCreatedAt).reversed())
                .forEach(r -> {
                    shown.add(r);
                    requestsModel.addRow(new Object[] {UiKit.date(r.getCreatedAt()), r.getId().substring(0, 8),
                            r.getReceiverOrg().getName(), r.getTotalQuantity(), r.getAllocatedQuantity(), r.getStatus()});
                });
        loading = false;

        if (!shown.isEmpty()) {
            int row = Math.max(0, shown.indexOf(previous));   // same request again, or the first one
            tblMyRequests.setRowSelectionInterval(row, row);
        }
        showDetails();
    }

    private FoodRequest selectedRequest() {
        int row = tblMyRequests.getSelectedRow();
        return row >= 0 && row < shown.size() ? shown.get(row) : null;
    }

    /** Fills the items table, the status history and the delivery line for the selected request. */
    private void showDetails() {
        detailModel.setRowCount(0);
        historyModel.setRowCount(0);
        FoodRequest request = selectedRequest();
        if (request == null) {
            lblDeliveryInfo.setText(" ");
            return;
        }
        for (RequestedItem item : request.getRequestedItems()) {
            int allocated = request.getAllocatedItems().stream()
                    .filter(f -> f.getName().equalsIgnoreCase(item.name()))
                    .mapToInt(FoodItem::getQuantity).sum();
            detailModel.addRow(new Object[] {item.name(), item.quantity(), allocated});
        }
        for (WorkRequest.StatusChange change : request.getHistory()) {
            historyModel.addRow(new Object[] {change.status(), WHEN.format(change.at()), change.by()});
        }
        lblDeliveryInfo.setText(deliveryText(request));
    }

    /** The delivery for this request lives in the food bank's queue, so we look through all requests. */
    private String deliveryText(FoodRequest request) {
        for (WorkRequest w : context.ecosystem().getAllRequests()) {
            if (w instanceof DeliveryAssignmentRequest assignment && assignment.getDelivery().getRequest() == request) {
                Delivery d = assignment.getDelivery();
                String text = "Delivery: volunteer " + d.getVolunteer().getName() + ", pickup " + d.getPickupDate();
                if (d.isConfirmed()) {
                    text += " · received " + d.getReceivedQuantity() + " of " + d.getExpectedQuantity();
                    if (d.hasDiscrepancy()) text += " (" + d.getDiscrepancyNote() + ")";
                }
                return wrap(text);
            }
        }
        return request.getStatus() == RequestStatus.REJECTED
                ? "The food bank rejected this request." : "No delivery assigned yet.";
    }

    /** Lets a long line wrap inside the card. Special characters are escaped so notes cannot break the label. */
    private static String wrap(String text) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><body style='width:300px'>" + safe + "</body></html>";
    }
}
