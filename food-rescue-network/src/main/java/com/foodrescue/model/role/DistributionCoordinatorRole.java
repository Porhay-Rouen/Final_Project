package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Distribution Coordinator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class DistributionCoordinatorRole extends Role {
    public DistributionCoordinatorRole() {
        super("Distribution Coordinator", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_BANK, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new com.foodrescue.ui.bank.DistributionCoordinatorPanel(context);
    }
}
