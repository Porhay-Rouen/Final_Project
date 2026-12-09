package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.admin.AdminPanel;
import com.foodrescue.ui.admin.supplieradmin.SupplierAdminPanel;
import javax.swing.JPanel;

/** Enterprise Administrator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class EnterpriseAdminRole extends Role {
    public EnterpriseAdminRole() {
        super("Enterprise Administrator", Role.Scope.ENTERPRISE, null, true);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        if (context.enterprise().getType() == EnterpriseType.FOOD_SUPPLIER) {
        return new SupplierAdminPanel(context);
    }

    return new AdminPanel(context);
}
}
