package com.foodrescue.ui.admin;

import com.foodrescue.model.org.Enterprise;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.org.OrganizationType;
import com.foodrescue.model.role.OrganizationAdminRole;
import com.foodrescue.model.role.Role;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.model.user.User;
import com.foodrescue.security.AccessPolicy;
import com.foodrescue.security.AuthService;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.stream.Collectors;

public class AdminPanel extends JPanel {

    private static final Color INK = new Color(0x1B2733), PAPER = new Color(0xF5F6F1),
            GREEN = new Color(0x2F7D5B), RED = new Color(0xA8433D), MENU = new Color(0xE2E6E0);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14),
            TITLE = new Font("Segoe UI", Font.BOLD, 20);

    private final WorkAreaContext ctx;
    private final com.foodrescue.model.org.Ecosystem ecosystem;
    private final User actor;
    private final AuthService auth;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cards);
    private final List<JLabel> errorLabels = new ArrayList<>();
    private boolean refreshing = false;
    
    private final DefaultTableModel enterprisesModel = model("Enterprise", "Type", "Organizations", "Administrators");
    private final DefaultTableModel networkModel = model("Item", "Value");
    private final JTable tblEnterprises = table(enterprisesModel);
    private final JTable tblNetwork = table(networkModel);

    private final DefaultTableModel usersModel = model("Username", "Full name", "Role", "Organization");
    private final DefaultTableModel orgsModel = model("Organization", "Type", "Enterprise", "Users");
    private final JTable tblUsers = table(usersModel);
    private final JTable tblOrgs = table(orgsModel);

    private final JTextField txtUsername = new JTextField(16);
    private final JTextField txtFullName = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JComboBox<String> cmbOrg = new JComboBox<>();
    private final JComboBox<String> cmbRole = new JComboBox<>();
    private final JTextField txtOrgName = new JTextField(16);
    private final JComboBox<String> cmbEnterprise = new JComboBox<>();
    private final JComboBox<String> cmbOrgType = new JComboBox<>();

    private List<User> managedUsers = List.of();
    private List<Organization> visibleOrgs = List.of();
    private List<Role> roleChoices = List.of();
    private List<Enterprise> enterpriseChoices = List.of();
    private List<OrganizationType> typeChoices = List.of();

    public AdminPanel(WorkAreaContext ctx) {
        this.ctx = ctx;
        this.ecosystem = ctx.ecosystem();
        this.actor = ctx.user();
        this.auth = new AuthService(ecosystem);
        setLayout(new BorderLayout());
        setBackground(PAPER);
        add(buildMenu(), BorderLayout.WEST);
        cardsPanel.setBackground(PAPER);
        cardsPanel.add(buildUsers(), "users");
        cardsPanel.add(buildOrgs(), "orgs");
        
        Role.Scope scope = actor.getRole().getScope();
        if (scope != Role.Scope.ORGANIZATION) cardsPanel.add(buildEnterprises(), "enterprises");
        if (scope == Role.Scope.NETWORK || scope == Role.Scope.SYSTEM) cardsPanel.add(buildNetwork(), "network");
        cardsPanel.add(new com.foodrescue.ui.ReportsPanel(ctx.ecosystem()), "reports");
        add(cardsPanel, BorderLayout.CENTER);
        cmbOrg.addActionListener(e -> { if (!refreshing) updateRoles(); });
        cmbEnterprise.addActionListener(e -> { if (!refreshing) updateTypes(); });
        refreshAll();
        loadOverview();
    }

    // ---------- screens ----------
    private JPanel buildMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(MENU);
        menu.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        menu.setPreferredSize(new Dimension(180, 0));

        JLabel who = new JLabel("<html><body style='width:130px'>" + actor.getRole().getName() + "</body></html>");
        who.setFont(BODY.deriveFont(Font.BOLD));
        who.setForeground(INK);
        JLabel where = new JLabel("<html><body style='width:130px'>" + scopeText() + "</body></html>");
        where.setFont(BODY.deriveFont(12f));
        where.setForeground(INK);
        menu.add(who);
        menu.add(where);
        menu.add(Box.createVerticalStrut(16));

        menu.add(menuButton("Users", () -> go("users")));
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuButton("Organizations", () -> go("orgs")));
        menu.add(Box.createVerticalStrut(8));
        Role.Scope scope = actor.getRole().getScope();
        if (scope != Role.Scope.ORGANIZATION) {
            menu.add(menuButton("Enterprises", () -> go("enterprises")));
            menu.add(Box.createVerticalStrut(8));
        }
        if (scope == Role.Scope.NETWORK || scope == Role.Scope.SYSTEM) {
            menu.add(menuButton("Network", () -> go("network")));
            menu.add(Box.createVerticalStrut(8));
        }
            menu.add(menuButton("Reports", () -> go("reports")));
            return menu;
        }

    private JPanel buildEnterprises() {
    JPanel p = card("Enterprises");
    p.add(new JScrollPane(tblEnterprises), BorderLayout.CENTER);
    return p;
}

    private JPanel buildNetwork() {
        JPanel p = card("Network");
        p.add(new JScrollPane(tblNetwork), BorderLayout.CENTER);
        return p;
    }

    private void loadOverview() {
        enterprisesModel.setRowCount(0);
        for (Enterprise e : enterpriseChoices) {
            String admins = e.getAdmins().stream().map(User::getUsername)
                    .collect(Collectors.joining(", "));
            enterprisesModel.addRow(new Object[]{e.getName(), e.getType(),
                    e.getOrganizations().size(), admins.isEmpty() ? "-" : admins});
        }
        networkModel.setRowCount(0);
        networkModel.addRow(new Object[]{"Ecosystem", ecosystem.getName()});
        for (var n : ecosystem.getNetworks()) {
            networkModel.addRow(new Object[]{"Network", n.getName()});
            networkModel.addRow(new Object[]{"Enterprises in network", n.getEnterprises().size()});
        }
        networkModel.addRow(new Object[]{"Total organizations", ecosystem.getAllOrganizations().size()});
        networkModel.addRow(new Object[]{"Total users", ecosystem.getUserDirectory().getAll().size()});
    }
    private String scopeText() {
        return switch (actor.getRole().getScope()) {
            case ORGANIZATION -> actor.getOrganization() != null ? actor.getOrganization().getName() : "Organization";
            case ENTERPRISE -> actor.getEnterprise() != null ? actor.getEnterprise().getName() : "Enterprise";
            case NETWORK, SYSTEM -> "Whole network";
        };
    }

    private JPanel buildUsers() {
        JPanel p = card("Users");
        p.add(new JScrollPane(tblUsers), BorderLayout.CENTER);

        JPanel form = formPanel();
        int y = 0;
        form.add(heading("Add user"), cell(0, y++));
        row(form, y++, "Username", txtUsername);
        row(form, y++, "Full name", txtFullName);
        row(form, y++, "Password", txtPassword);
        row(form, y++, "Organization", cmbOrg);
        row(form, y++, "Role", cmbRole);
        JButton create = colorButton("Create user", GREEN);
        create.addActionListener(e -> createUser());
        form.add(create, cell(0, y++));
        p.add(form, BorderLayout.EAST);

        JPanel south = flow();
        JButton delete = colorButton("Delete selected user", RED);
        delete.addActionListener(e -> deleteUser());
        south.add(delete);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildOrgs() {
        JPanel p = card("Organizations");
        p.add(new JScrollPane(tblOrgs), BorderLayout.CENTER);
        if (actor.getRole().getScope() == Role.Scope.ORGANIZATION) {
            JLabel note = new JLabel("Organization administrators can only view their own organization.");
            note.setFont(BODY);
            p.add(note, BorderLayout.SOUTH);
            return p;
        }
        JPanel form = formPanel();
        int y = 0;
        form.add(heading("Add organization"), cell(0, y++));
        row(form, y++, "Name", txtOrgName);
        row(form, y++, "Enterprise", cmbEnterprise);
        row(form, y++, "Type", cmbOrgType);
        JButton create = colorButton("Create organization", GREEN);
        create.addActionListener(e -> createOrg());
        form.add(create, cell(0, y++));
        p.add(form, BorderLayout.EAST);
        return p;
    }

    // ---------- data ----------
    private void refreshAll() {
        refreshing = true;

        managedUsers = ecosystem.getUserDirectory().getAll().stream()
                .filter(u -> AccessPolicy.canManageUser(actor, u))
                .sorted(Comparator.comparing(User::getUsername)).toList();
        usersModel.setRowCount(0);
        for (User u : managedUsers) {
            String where = u.getOrganization() != null ? u.getOrganization().getName()
                    : u.getEnterprise() != null ? u.getEnterprise().getName() : "-";
            usersModel.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getRole().getName(), where});
        }

        visibleOrgs = ecosystem.getAllOrganizations().stream()
                .filter(o -> AccessPolicy.canAccessOrganization(actor, o)).toList();
        orgsModel.setRowCount(0);
        cmbOrg.removeAllItems();
        for (Organization o : visibleOrgs) {
            orgsModel.addRow(new Object[]{o.getName(), o.getType(), o.getEnterprise().getName(), o.getUsers().size()});
            cmbOrg.addItem(o.getName());
        }

        enterpriseChoices = ecosystem.getAllEnterprises().stream()
                .filter(e -> AccessPolicy.canAccessEnterprise(actor, e)).toList();
        cmbEnterprise.removeAllItems();
        for (Enterprise e : enterpriseChoices) cmbEnterprise.addItem(e.getName());

        refreshing = false;
        updateRoles();
        updateTypes();
    }

    private void updateRoles() {
        cmbRole.removeAllItems();
        int i = cmbOrg.getSelectedIndex();
        if (i < 0 || i >= visibleOrgs.size()) { roleChoices = List.of(); return; }
        List<Role> roles = new ArrayList<>(visibleOrgs.get(i).getEnterprise().getSupportedRoles());
        if (actor.getRole().getScope() != Role.Scope.ORGANIZATION) roles.add(new OrganizationAdminRole());
        roleChoices = roles;
        for (Role r : roles) cmbRole.addItem(r.getName());
    }

    private void updateTypes() {
        cmbOrgType.removeAllItems();
        int i = cmbEnterprise.getSelectedIndex();
        if (i < 0 || i >= enterpriseChoices.size()) { typeChoices = List.of(); return; }
        typeChoices = enterpriseChoices.get(i).getAllowedOrganizationTypes().stream()
                .sorted(Comparator.comparing(Enum::ordinal)).toList();
        for (OrganizationType t : typeChoices) cmbOrgType.addItem(t.toString());
    }

    // ---------- actions ----------
    private void createUser() {
        int o = cmbOrg.getSelectedIndex(), r = cmbRole.getSelectedIndex();
        if (o < 0 || r < 0) { msg("Choose an organization and a role.", false); return; }
        try {
            auth.registerOrgUser(txtUsername.getText().trim(), txtFullName.getText().trim(),
                    new String(txtPassword.getPassword()), roleChoices.get(r), visibleOrgs.get(o));
            txtUsername.setText("");
            txtFullName.setText("");
            txtPassword.setText("");
            msg("User created.", true);
            refreshAll();
        } catch (RuntimeException ex) {
            msg(ex.getMessage(), false);
        }
    }

    private void deleteUser() {
        int row = tblUsers.getSelectedRow();
        if (row < 0) { msg("Select a user first.", false); return; }
        User target = managedUsers.get(row);
        int ok = JOptionPane.showConfirmDialog(this, "Delete " + target.getUsername() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            auth.deleteUser(actor, target);
            msg("User deleted.", true);
            refreshAll();
        } catch (RuntimeException ex) {
            msg(ex.getMessage(), false);
        }
    }

    private void createOrg() {
        int e = cmbEnterprise.getSelectedIndex(), t = cmbOrgType.getSelectedIndex();
        if (e < 0 || t < 0) { msg("Choose an enterprise and a type.", false); return; }
        try {
            enterpriseChoices.get(e).createOrganization(txtOrgName.getText().trim(), typeChoices.get(t));
            txtOrgName.setText("");
            msg("Organization created.", true);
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
        top.add(err, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);
        return p;
    }

    private static JPanel formPanel() {
        JPanel f = new JPanel(new GridBagLayout());
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        f.setPreferredSize(new Dimension(300, 0));
        return f;
    }

    private static GridBagConstraints cell(int x, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x; c.gridy = y; c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 0, 4, 0);
        return c;
    }

    private static void row(JPanel form, int y, String label, JComponent field) {
        JLabel l = new JLabel(label);
        l.setFont(BODY);
        field.setFont(BODY);
        JPanel box = new JPanel(new BorderLayout(0, 2));
        box.setOpaque(false);
        box.add(l, BorderLayout.NORTH);
        box.add(field, BorderLayout.CENTER);
        form.add(box, cell(0, y));
    }

    private static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY.deriveFont(Font.BOLD, 16f));
        l.setForeground(INK);
        return l;
    }

    private static JPanel flow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        row.setOpaque(false);
        return row;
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