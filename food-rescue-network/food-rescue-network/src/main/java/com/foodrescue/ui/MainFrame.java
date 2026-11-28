
/**
 *
 * @author porhay
 */
package com.foodrescue.ui;

import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.model.user.Session;
import com.foodrescue.model.user.User;
import com.foodrescue.security.AuthService;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {
    private final AuthService authService;
    private final Ecosystem ecosystem;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final LoginPanel loginPanel;
    private JPanel dashboard;
    private Session session;

    public MainFrame(Ecosystem ecosystem) {
        super("Food Rescue Network");
        this.ecosystem = ecosystem;
        this.authService = new AuthService(ecosystem);

        loginPanel = new LoginPanel(authService, this::showDashboard);
        root.add(loginPanel, "login");
        setContentPane(root);

        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void showDashboard(Session newSession) {
        this.session = newSession;
        User user = newSession.getUser();
        WorkAreaContext ctx = new WorkAreaContext(
                user, user.getOrganization(), user.getEnterprise(), ecosystem);

        if (dashboard != null) root.remove(dashboard);
        dashboard = new JPanel(new BorderLayout());
        dashboard.add(buildTopBar(user), BorderLayout.NORTH);
        dashboard.add(user.getRole().createWorkArea(ctx), BorderLayout.CENTER);

        root.add(dashboard, "dashboard");
        cards.show(root, "dashboard");
    }

    private JPanel buildTopBar(User user) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.INK);
        bar.setBorder(new EmptyBorder(8, 16, 8, 16));

        JLabel who = new JLabel(user.getFullName() + " · " + user.getRole().getName());
        who.setFont(Theme.BODY);
        who.setForeground(Color.WHITE);

        JButton logout = new JButton("Log out");
        logout.setFont(Theme.BODY);
        logout.addActionListener(e -> logout());

        bar.add(who, BorderLayout.WEST);
        bar.add(logout, BorderLayout.EAST);
        return bar;
    }

    private void logout() {
        authService.logout(session);
        session = null;
        loginPanel.reset();
        cards.show(root, "login");
    }
}
