package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Network Administrator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class NetworkAdminRole extends Role {
    public NetworkAdminRole() {
        super("Network Administrator", Role.Scope.NETWORK, null, true);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new com.foodrescue.ui.admin.AdminPanel(context);
    }
}
