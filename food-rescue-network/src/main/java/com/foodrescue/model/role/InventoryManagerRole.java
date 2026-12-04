package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import javax.swing.JPanel;

/** Inventory Manager. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class InventoryManagerRole extends Role {
    public InventoryManagerRole() {
        super("Inventory Manager", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_BANK, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new com.foodrescue.ui.bank.InventoryManagerPanel(context);
    }
}
