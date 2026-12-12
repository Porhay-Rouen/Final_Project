package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.recipient.ShelterIntakePanel;
import javax.swing.JPanel;

/** Shelter Intake Coordinator. Its work area is built in ui.recipient. */
public class ShelterIntakeCoordinatorRole extends Role {
    public ShelterIntakeCoordinatorRole() {
        super("Shelter Intake Coordinator", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_RECIPIENT, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new ShelterIntakePanel(context);
    }
}
