package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Enterprise Administrator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class EnterpriseAdminRole extends Role {
    public EnterpriseAdminRole() {
        super("Enterprise Administrator", Role.Scope.ENTERPRISE, null, true);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new com.foodrescue.ui.admin.AdminPanel(context);
    }
}
