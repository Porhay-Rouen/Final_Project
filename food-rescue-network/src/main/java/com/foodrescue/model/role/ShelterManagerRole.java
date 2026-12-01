package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.recipient.ShelterManagerPanel;
import javax.swing.JPanel;

/** Shelter Manager. Its work area is built in ui.recipient. */
public class ShelterManagerRole extends Role {
    public ShelterManagerRole() {
        super("Shelter Manager", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_RECIPIENT, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new ShelterManagerPanel(context);
    }
}
