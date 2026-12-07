/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.ui.recipient;

import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.ui.Theme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JScrollPane;

/**
 *
 * @author muykhim
 */

/** Small helpers shared by all recipient screens (tables, cards, status colors, dates). */
public final class UiKit {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private UiKit() { }

    /** A table model whose cells cannot be edited by the user. */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    /** Applies the project look (dark header, taller rows) to a table. */
    public static void styleTable(JTable table) {
        table.setFont(Theme.BODY);
        table.setRowHeight(28);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(new Color(0xDDEFE6));
        table.setSelectionForeground(Theme.INK);
        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.INK);
        header.setForeground(Color.WHITE);
        header.setFont(Theme.BODY.deriveFont(Font.BOLD));
        header.setReorderingAllowed(false);
    }

    /** Sets the preferred width of each column, left to right. Wider values get more space. */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** White card with a thin border, used for the stat boxes. Labels inside get the normal body look. */
    public static void styleCard(JPanel card) {
        for (Component c : card.getComponents()) {
            if (c instanceof JLabel label) {
                label.setFont(Theme.BODY);
                label.setForeground(new Color(0x4A5560));
            }
        }
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(12, 16, 12, 16)));
    }

    public static String date(LocalDateTime time) { return DATE.format(time); }

    /** Draws a RequestStatus cell as a colored chip. Put RequestStatus objects (not text) in the table. */
    public static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            setHorizontalAlignment(CENTER);
            setFont(Theme.BODY.deriveFont(Font.BOLD, 12f));
            if (value instanceof RequestStatus status) {
                setBackground(background(status));
                setForeground(status == RequestStatus.COMPLETED ? Color.WHITE : Theme.INK);
            }
            return this;
        }

        private static Color background(RequestStatus status) {
            return switch (status) {
                case SUBMITTED -> new Color(0xE4E6DF);
                case APPROVED -> new Color(0xD4EBDF);
                case ASSIGNED -> new Color(0xDCE6F5);
                case IN_PROGRESS -> new Color(0xFBE7BE);
                case COMPLETED -> Theme.GREEN;
                case REJECTED -> new Color(0xF3D6D3);
            };
        }
    }
    
        /** Green main-action button (Submit, Approve, Confirm). */
    public static void stylePrimary(JButton button) {
        button.setFont(Theme.BODY);
        button.setBackground(Theme.GREEN);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    /** Red button for destructive actions (Reject). */
    public static void styleDanger(JButton button) {
        button.setFont(Theme.BODY);
        button.setBackground(Theme.RED);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }
        /** Turns a button on or off. A disabled button turns light grey so it is clearly not clickable. */
    public static void enableAction(JButton button, boolean enabled, Color activeColor) {
        button.setEnabled(enabled);
        button.setBackground(enabled ? activeColor : new Color(0xE4E6DF));
        button.setForeground(enabled ? Color.WHITE : new Color(0x5A646E));
    }

    /** A table inside a scroll pane with a white background and a thin border. */
    public static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new LineBorder(Theme.BORDER));
        return scroll;
    }

    /** A white card with a bold title, some content and an optional line at the bottom. */
    public static JPanel card(String title, JComponent content, JComponent footer) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        styleCard(card);
        JLabel label = new JLabel(title);
        label.setFont(Theme.BODY.deriveFont(Font.BOLD, 14f));
        label.setForeground(Theme.INK);
        card.add(label, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        if (footer != null) card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    /** Adds a bold label and an input (full width, left aligned) to a form that uses a vertical BoxLayout. */
    public static void addField(JPanel form, String label, JComponent input) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.BODY.deriveFont(Font.BOLD, 13f));
        l.setForeground(Theme.INK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setFont(Theme.BODY);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, input.getPreferredSize().height));
        form.add(l);
        form.add(Box.createVerticalStrut(4));
        form.add(input);
        form.add(Box.createVerticalStrut(12));
    }

    /** Message line under a form. A single space keeps the line's height when there is no message. */
    public static void showError(JLabel label, String text) {
        label.setForeground(Theme.RED);
        label.setText(text);
    }

    public static void showSuccess(JLabel label, String text) {
        label.setForeground(Theme.GREEN);
        label.setText(text);
    }

    public static void clearMessage(JLabel label) { label.setText(" "); }
}


