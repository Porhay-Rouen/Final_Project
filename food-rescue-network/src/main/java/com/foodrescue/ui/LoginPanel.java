
package com.foodrescue.ui;

import com.foodrescue.exception.AuthenticationException;
import com.foodrescue.model.user.Session;
import com.foodrescue.security.AuthService;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 *
 * @author porhay
 */
public class LoginPanel extends JPanel {

    private final AuthService authService;
    private final Consumer<Session> onSuccess;

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel usernameError = errorLabel();
    private final JLabel passwordError = errorLabel();
    private final JButton loginButton = new JButton("Log in");

    public LoginPanel(AuthService authService, Consumer<Session> onSuccess) {
        this.authService = authService;
        this.onSuccess = onSuccess;

        setLayout(new GridBagLayout());      // centers the card
        setBackground(Theme.PAPER);
        add(buildCard());
        wireEvents();
        
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.INK, 2, true),
                new EmptyBorder(24, 24, 24, 24)));
        card.setPreferredSize(new Dimension(380, 500));

        JLabel title = new JLabel("Food Rescue Network");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);

        styleField(usernameField);
        styleField(passwordField);
        styleButton(loginButton);

        for (JComponent c : new JComponent[]{title, usernameField, usernameError,
                passwordField, passwordError, loginButton}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        
        
        card.add(buildLogo());
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(24));
        card.add(labelFor("Username"));
        card.add(usernameField);
        card.add(usernameError);
        card.add(Box.createVerticalStrut(Theme.GAP));
        card.add(labelFor("Password"));
        card.add(passwordField);
        card.add(passwordError);
        card.add(Box.createVerticalStrut(16));
        card.add(loginButton);
        return card;
    }

    private JLabel buildLogo() {
    JLabel logo = new JLabel();
    javax.swing.ImageIcon icon = null;
    java.net.URL url = getClass().getResource("/images/login.png");
    if (url != null) {
        icon = new javax.swing.ImageIcon(url);
    } else {
        java.io.File f = new java.io.File("src/main/resources/images/login.png");
        if (f.exists()) {
            icon = new javax.swing.ImageIcon(f.getPath());
        } else {
            System.err.println("Logo not found. Looked in classpath and " + f.getAbsolutePath());
        }
    }
    if (icon != null) {
        logo.setIcon(new javax.swing.ImageIcon(
                icon.getImage().getScaledInstance(120, -1, java.awt.Image.SCALE_SMOOTH)));
    }
    logo.setAlignmentX(Component.LEFT_ALIGNMENT);
    return logo;
    
}
    private JLabel labelFor(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.BODY);
        l.setForeground(Theme.INK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel errorLabel() {
        JLabel l = new JLabel(" ");           // a space keeps the height reserved
        l.setFont(Theme.BODY.deriveFont(12f));
        l.setForeground(Theme.RED);
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(Theme.BODY);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(8, 8, 8, 8)));
    }

    private void styleButton(JButton b) {
        b.setFont(Theme.BODY);
        b.setBackground(Theme.GREEN);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    private void wireEvents() {
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());                        // Enter in password
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());  // Enter in username
    }

    private void clearErrors() {
        usernameError.setText(" ");
        passwordError.setText(" ");
    }

    private void attemptLogin() {
        clearErrors();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // 1. validate before calling the service
        boolean valid = true;
        if (username.isEmpty()) {
            usernameError.setText("Username is required.");
            valid = false;
        }
        if (password.isEmpty()) {
            passwordError.setText("Password is required.");
            valid = false;
        }
        if (!valid) {
            return;
        }

        // 2. call AuthService
        try {
            Session session = authService.login(username, password);
            passwordField.setText("");
            onSuccess.accept(session);                  // MainFrame opens the dashboard
        } catch (AuthenticationException ex) {
            passwordError.setText(ex.getMessage());     // "Invalid username or password."
            passwordField.setText("");                  // clear ONLY the password
            passwordField.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            usernameError.setText(ex.getMessage());
        }
    }

    /** Call this after logout so the next person starts with a clean form. */
    public void reset() {
        usernameField.setText("");
        passwordField.setText("");
        clearErrors();
        usernameField.requestFocusInWindow();
    }

    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblLogo = new javax.swing.JLabel();

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(217, 217, 217)
                .addComponent(lblLogo)
                .addContainerGap(311, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lblLogo)
                .addContainerGap(404, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblLogo;
    // End of variables declaration//GEN-END:variables
}
