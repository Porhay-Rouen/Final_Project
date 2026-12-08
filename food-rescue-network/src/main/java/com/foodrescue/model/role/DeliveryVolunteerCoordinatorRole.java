package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Delivery and Volunteer Coordinator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class DeliveryVolunteerCoordinatorRole extends Role {
    public DeliveryVolunteerCoordinatorRole() {
        super("Delivery and Volunteer Coordinator", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_BANK, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new com.foodrescue.ui.bank.DeliveryCoordinatorPanel(context);
    }
}
