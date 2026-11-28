package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Shelter Intake Coordinator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class ShelterIntakeCoordinatorRole extends Role {
    public ShelterIntakeCoordinatorRole() {
        super("Shelter Intake Coordinator", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_RECIPIENT, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new PlaceholderPanel(getName(), context);
    }
}
