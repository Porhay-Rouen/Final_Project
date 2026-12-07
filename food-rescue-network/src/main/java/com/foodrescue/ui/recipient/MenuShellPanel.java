/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 *
 * @author muykhim
 */
/** Left menu + card area. Both recipient roles extend this and just add their screens. */
public class MenuShellPanel extends JPanel {

    /** A screen that reloads its data every time it is shown. */
    public interface Refreshable { void refresh(); }

    private final CardLayout cards = new CardLayout();
    private final JPanel pnlCards = new JPanel(cards);
    private final JPanel pnlMenu = new JPanel();
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> screens = new LinkedHashMap<>();

    public MenuShellPanel() {
        super(new BorderLayout());
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setBackground(Color.WHITE);
        pnlMenu.setPreferredSize(new Dimension(200, 0));
        pnlMenu.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 0, 1, Theme.BORDER), new EmptyBorder(16, 8, 16, 8)));
        pnlCards.setBackground(Theme.PAPER);
        add(pnlMenu, BorderLayout.WEST);
        add(pnlCards, BorderLayout.CENTER);
    }

    /** Adds a menu button and its screen. The title is both the button text and the card name. */
    protected void addScreen(String title, JPanel screen) {
        JButton button = new JButton(title);
        button.setFont(Theme.BODY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.addActionListener(e -> showScreen(title));
        pnlMenu.add(button);
        pnlMenu.add(Box.createVerticalStrut(Theme.GAP));
        pnlCards.add(screen, title);
        menuButtons.put(title, button);
        screens.put(title, screen);
    }

    /** Shows one screen, highlights its button and refreshes it. */
    protected void showScreen(String title) {
        cards.show(pnlCards, title);
        menuButtons.forEach((name, button) -> {
            boolean selected = name.equals(title);
            button.setBackground(selected ? Theme.GREEN : Color.WHITE);
            button.setForeground(selected ? Color.WHITE : Theme.INK);
        });
        JPanel screen = screens.get(title);
        if (screen instanceof Refreshable r) r.refresh();
    }
}