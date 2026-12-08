package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import com.foodrescue.ui.supplier.grocery.GroceryInventoryClerkPanel;
import javax.swing.JPanel;

/** Grocery Inventory Clerk. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class GroceryInventoryClerkRole extends Role {
    public GroceryInventoryClerkRole() {
        super("Grocery Inventory Clerk", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_SUPPLIER, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new GroceryInventoryClerkPanel(context);
    }
}
