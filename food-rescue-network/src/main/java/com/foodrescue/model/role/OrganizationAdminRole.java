package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Organization Administrator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class OrganizationAdminRole extends Role {
    public OrganizationAdminRole() {
        super("Organization Administrator", Role.Scope.ORGANIZATION, null, true);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new com.foodrescue.ui.admin.AdminPanel(context);
    }
}
