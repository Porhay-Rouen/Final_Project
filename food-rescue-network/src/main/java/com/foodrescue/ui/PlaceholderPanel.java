/**
 *
 * @author porhay
 */
package com.foodrescue.ui;

import com.foodrescue.model.role.WorkAreaContext;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Temporary screen shown for a role until its real work area panel is built. */
public class PlaceholderPanel extends JPanel {
    public PlaceholderPanel(String roleName, WorkAreaContext context) {
        super(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));
        String who = context == null || context.user() == null ? "" : " - " + context.user().getFullName();
        JLabel label = new JLabel(roleName + " work area" + who, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(20f));
        add(label, BorderLayout.CENTER);
    }
}
