package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.ui.PlaceholderPanel;
import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.model.org.OrganizationType;
import com.foodrescue.ui.admin.AdminPanel;
import com.foodrescue.ui.admin.orgadmin.restaurant.RestaurantOrgAdminPanel;
import com.foodrescue.ui.admin.orgadmin.grocery.GroceryOrgAdminPanel;
import javax.swing.JPanel;


/** Organization Administrator. TODO(owner): replace PlaceholderPanel with the real work area panel. */
public class OrganizationAdminRole extends Role {
    public OrganizationAdminRole() {
        super("Organization Administrator", Role.Scope.ORGANIZATION, null, true);
    }

    @Override
    public JPanel createWorkArea(WorkAreaContext context) {
    if (context.enterprise().getType() == EnterpriseType.FOOD_SUPPLIER) {
        if (context.organization().getType() == OrganizationType.RESTAURANT) {
            return new RestaurantOrgAdminPanel(context);
        }

        if (context.organization().getType() == OrganizationType.GROCERY_STORE) {
            return new GroceryOrgAdminPanel(context);
        }
    }

    return new AdminPanel(context);
    }
}
