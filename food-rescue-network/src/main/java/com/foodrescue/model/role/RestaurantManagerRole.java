package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.supplier.restaurant.RestaurantManagerPanel;
import javax.swing.JPanel;

/** Restaurant Manager. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class RestaurantManagerRole extends Role {
    public RestaurantManagerRole() {
        super("Restaurant Manager", Role.Scope.ORGANIZATION, EnterpriseType.FOOD_SUPPLIER, false);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
        return new RestaurantManagerPanel(context);
    }
}
