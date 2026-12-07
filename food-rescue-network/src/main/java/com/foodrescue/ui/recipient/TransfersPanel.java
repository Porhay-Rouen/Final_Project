/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.role.WorkAreaContext;
import com.foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 *
 * @author muykhim
 */
/** Shelter Manager screen "Food Transfers": two tabs, one to ask for food and one to answer and receive. */
public class TransfersPanel extends JPanel implements MenuShellPanel.Refreshable {

    // Use the app's paper color instead of Metal's light blue for the tab area (set before the tabs are created)
    static {
        UIManager.put("TabbedPane.selected", Theme.PAPER);
        UIManager.put("TabbedPane.contentAreaColor", Theme.PAPER);
    }

    private final JTabbedPane tabTransfers = new JTabbedPane();
    private final NewTransferPanel newTransfer;
    private final TransferListsPanel lists;

    public TransfersPanel(WorkAreaContext context) {
        newTransfer = new NewTransferPanel(context);
        lists = new TransferListsPanel(context);

        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Food Transfers · " + context.organization().getName());
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        JLabel hint = new JLabel("Ask another shelter for surplus food, or answer requests sent to you.");
        hint.setFont(Theme.BODY);
        hint.setForeground(new Color(0x4A5560));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(hint);
        add(titles, BorderLayout.NORTH);

        tabTransfers.setFont(Theme.BODY);
        tabTransfers.addTab("New Transfer Request", newTransfer);
        tabTransfers.addTab("Transfers", lists);
        // Each tab reloads its data when it is selected
        tabTransfers.addChangeListener(e -> {
            if (tabTransfers.getSelectedComponent() instanceof MenuShellPanel.Refreshable r) r.refresh();
        });
        add(tabTransfers, BorderLayout.CENTER);
    }

    /** Called when the menu item is clicked: reload both tabs. */
    @Override
    public void refresh() {
        newTransfer.refresh();
        lists.refresh();
    }
}
