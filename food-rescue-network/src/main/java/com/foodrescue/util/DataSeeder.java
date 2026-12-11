package com.foodrescue.util;

import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.FoodBankEnterprise;
import com.foodrescue.model.org.FoodRecipientEnterprise;
import com.foodrescue.model.org.FoodSupplierEnterprise;
import com.foodrescue.model.org.Network;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.org.OrganizationType;
import com.foodrescue.model.role.*;
import com.foodrescue.security.AuthService;
import com.github.javafaker.Faker;
import java.time.LocalDate;

/**
 * Builds the starting system from the proposal: 1 ecosystem, 1 network, 3 enterprises, 6 organizations,
 * users for all 12 roles, volunteers and sample food. Java Faker makes the names and food.
 * Every demo account uses the password {@link #DEMO_PASSWORD}.
 */
public final class DataSeeder {
    public static final String DEMO_PASSWORD = "Password123";

    private static final Faker FAKER = new Faker();

    private DataSeeder() { }

    public static Ecosystem seed() {
        Ecosystem eco = new Ecosystem("Community Food Rescue Ecosystem");
        AuthService auth = new AuthService(eco);
        Network network = eco.addNetwork(new Network("City Food Sharing Network"));

        FoodSupplierEnterprise suppliers = (FoodSupplierEnterprise) network.addEnterprise(
                new FoodSupplierEnterprise("Food Supplier Enterprise"));
        FoodBankEnterprise banks = (FoodBankEnterprise) network.addEnterprise(
                new FoodBankEnterprise("Food Bank Enterprise"));
        FoodRecipientEnterprise recipients = (FoodRecipientEnterprise) network.addEnterprise(
                new FoodRecipientEnterprise("Food Recipient Enterprise"));

        Organization restaurant = suppliers.createOrganization("Restaurant Partner A", OrganizationType.RESTAURANT);
        Organization grocery = suppliers.createOrganization("Grocery Partner A", OrganizationType.GROCERY_STORE);
        Organization bank = banks.createOrganization("Central Community Food Bank", OrganizationType.FOOD_BANK);
        Organization center = banks.createOrganization("Community Food Distribution Center", OrganizationType.DISTRIBUTION_CENTER);
        Organization shelterA = recipients.createOrganization("Community Shelter A", OrganizationType.SHELTER);
        Organization shelterB = recipients.createOrganization("Community Shelter B", OrganizationType.SHELTER);

        // Administrators
        auth.registerGlobalAdmin("sysadmin", name(), DEMO_PASSWORD, new SystemAdminRole());
        auth.registerGlobalAdmin("netadmin", name(), DEMO_PASSWORD, new NetworkAdminRole());
        auth.registerEnterpriseAdmin("supplieradmin", name(), DEMO_PASSWORD, new EnterpriseAdminRole(), suppliers);
        auth.registerEnterpriseAdmin("bankadmin", name(), DEMO_PASSWORD, new EnterpriseAdminRole(), banks);
        auth.registerEnterpriseAdmin("recipientadmin", name(), DEMO_PASSWORD, new EnterpriseAdminRole(), recipients);
        auth.registerOrgUser("orgadmin.restaurant", name(), DEMO_PASSWORD, new OrganizationAdminRole(), restaurant);
        auth.registerOrgUser("orgadmin.grocery", name(), DEMO_PASSWORD, new OrganizationAdminRole(), grocery);
        auth.registerOrgUser("orgadmin.bank", name(), DEMO_PASSWORD, new OrganizationAdminRole(), bank);
        auth.registerOrgUser("orgadmin.center", name(), DEMO_PASSWORD, new OrganizationAdminRole(), center);
        auth.registerOrgUser("orgadmin.shelter_a", name(), DEMO_PASSWORD, new OrganizationAdminRole(), shelterA);
        auth.registerOrgUser("orgadmin.shelter_b", name(), DEMO_PASSWORD, new OrganizationAdminRole(), shelterB);

        // Operational roles
        auth.registerOrgUser("restaurant.manager", name(), DEMO_PASSWORD, new RestaurantManagerRole(), restaurant);
        auth.registerOrgUser("grocery.clerk", name(), DEMO_PASSWORD, new GroceryInventoryClerkRole(), grocery);
        auth.registerOrgUser("donation.coordinator", name(), DEMO_PASSWORD, new DonationCoordinatorRole(), bank);
        auth.registerOrgUser("inventory.manager", name(), DEMO_PASSWORD, new InventoryManagerRole(), bank);
        auth.registerOrgUser("distribution.coordinator", name(), DEMO_PASSWORD, new DistributionCoordinatorRole(), bank);
        auth.registerOrgUser("delivery.coordinator", name(), DEMO_PASSWORD, new DeliveryVolunteerCoordinatorRole(), bank);
        auth.registerOrgUser("shelter.manager.a", name(), DEMO_PASSWORD, new ShelterManagerRole(), shelterA);
        auth.registerOrgUser("shelter.intake.a", name(), DEMO_PASSWORD, new ShelterIntakeCoordinatorRole(), shelterA);
        auth.registerOrgUser("shelter.manager.b", name(), DEMO_PASSWORD, new ShelterManagerRole(), shelterB);
        auth.registerOrgUser("shelter.intake.b", name(), DEMO_PASSWORD, new ShelterIntakeCoordinatorRole(), shelterB);

        // Volunteers of the food bank
        for (int i = 0; i < 3; i++) {
            bank.addVolunteer(new Volunteer(name(), FAKER.phoneNumber().cellPhone()));
        }

        // Sample food (fixed names for a predictable demo, Faker names for variety)
        bank.getInventory().add(new FoodItem("Rice", 120, "kg", days(90)));
        bank.getInventory().add(new FoodItem("Bread", 60, "loaves", days(4)));
        bank.getInventory().add(new FoodItem("Canned beans", 200, "cans", days(300)));
        shelterB.getInventory().add(new FoodItem("Rice", 30, "kg", days(60)));
        for (Organization supplier : new Organization[] {restaurant, grocery}) {
            for (int i = 0; i < 3; i++) {
                supplier.getInventory().add(new FoodItem(FAKER.food().ingredient(),
                        FAKER.number().numberBetween(5, 60), "kg", days(FAKER.number().numberBetween(3, 30))));
            }
        }
        
        
        
        // TEMP TEST - delete before committing
        var flow = new com.foodrescue.service.WorkflowService();
        var users = eco.getUserDirectory();
        var req = flow.submitDonation(users.find("restaurant.manager").get(), bank,
                java.util.List.of(new FoodItem("Soup", 30, "cans", days(10))));
        flow.acceptDonation(req, users.find("donation.coordinator").get());
        flow.assignPickup(req, bank.getAvailableVolunteers().get(0), users.find("delivery.coordinator").get());
        flow.startPickup(req, users.find("delivery.coordinator").get());
        
                // TEMP TEST - delete before committing
        flow.submitFoodRequest(users.find("shelter.manager.a").get(), bank,
                java.util.List.of(new com.foodrescue.model.request.RequestedItem("Rice", 40)));
        flow.submitFoodRequest(users.find("shelter.manager.b").get(), bank,
                java.util.List.of(new com.foodrescue.model.request.RequestedItem("Bread", 25)));
        
        // TEMP TEST - delete before committing
        var d2 = flow.submitDonation(users.find("restaurant.manager").get(), bank,
                java.util.List.of(new FoodItem("Salad", 8, "kg", days(5))));
        flow.acceptDonation(d2, users.find("donation.coordinator").get());
        var fr = flow.submitFoodRequest(users.find("shelter.manager.a").get(), bank,
                java.util.List.of(new com.foodrescue.model.request.RequestedItem("Rice", 20)));
        flow.allocate(fr, users.find("distribution.coordinator").get());
        return eco;
    }

    private static String name() { return FAKER.name().fullName(); }

    private static LocalDate days(int n) { return LocalDate.now().plusDays(n); }
}
