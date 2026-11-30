package com.foodrescue.model.org;

import com.foodrescue.model.role.GroceryInventoryClerkRole;
import com.foodrescue.model.role.RestaurantManagerRole;
import com.foodrescue.model.role.Role;
import java.util.List;
import java.util.Set;

/** Restaurants and grocery stores that donate surplus food. */
public class FoodSupplierEnterprise extends Enterprise {
    public FoodSupplierEnterprise(String name) { super(name, EnterpriseType.FOOD_SUPPLIER); }

    @Override
    public Set<OrganizationType> getAllowedOrganizationTypes() {
        return Set.of(OrganizationType.RESTAURANT, OrganizationType.GROCERY_STORE);
    }

    @Override
    public List<Role> getSupportedRoles() {
        return List.of(new RestaurantManagerRole(), new GroceryInventoryClerkRole());
    }
}
