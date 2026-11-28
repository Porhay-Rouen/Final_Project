package com.foodrescue.model.org;

import com.foodrescue.model.role.Role;
import com.foodrescue.model.role.ShelterIntakeCoordinatorRole;
import com.foodrescue.model.role.ShelterManagerRole;
import java.util.List;
import java.util.Set;

/** Shelters that request and receive food. */
public class FoodRecipientEnterprise extends Enterprise {
    public FoodRecipientEnterprise(String name) { super(name, EnterpriseType.FOOD_RECIPIENT); }

    @Override
    public Set<OrganizationType> getAllowedOrganizationTypes() {
        return Set.of(OrganizationType.SHELTER);
    }

    @Override
    public List<Role> getSupportedRoles() {
        return List.of(new ShelterManagerRole(), new ShelterIntakeCoordinatorRole());
    }
}
