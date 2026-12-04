package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Donation Coordinator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class DonationCoordinatorRole extends Role {
    public DonationCoordinatorRole() {
        super("Donation Coordinator", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_BANK, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new com.foodrescue.ui.bank.DonationCoordinatorPanel(context);
    }
}
