package com.foodrescue.model.org;

import com.foodrescue.model.role.DeliveryVolunteerCoordinatorRole;
import com.foodrescue.model.role.DistributionCoordinatorRole;
import com.foodrescue.model.role.DonationCoordinatorRole;
import com.foodrescue.model.role.InventoryManagerRole;
import com.foodrescue.model.role.Role;
import java.util.List;
import java.util.Set;

/** The central coordinator: accepts donations, keeps inventory, allocates food, organizes deliveries. */
public class FoodBankEnterprise extends Enterprise {
    public FoodBankEnterprise(String name) { super(name, EnterpriseType.FOOD_BANK); }

    @Override
    public Set<OrganizationType> getAllowedOrganizationTypes() {
        return Set.of(OrganizationType.FOOD_BANK, OrganizationType.DISTRIBUTION_CENTER);
    }

    @Override
    public List<Role> getSupportedRoles() {
        return List.of(new DonationCoordinatorRole(), new InventoryManagerRole(),
                new DistributionCoordinatorRole(), new DeliveryVolunteerCoordinatorRole());
    }
}
