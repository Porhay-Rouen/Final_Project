package com.foodrescue;

import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.DonationCollectionRequest;
import com.foodrescue.model.request.FoodRedistributionRequest;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.user.Session;
import com.foodrescue.model.user.User;
import com.foodrescue.security.AuthService;
import com.foodrescue.service.ReportService;
import com.foodrescue.service.WorkflowService;
import com.foodrescue.util.DataSeeder;
import java.time.LocalDate;
import java.util.List;

/**
 * Console demo of the whole model: seeds the system, logs in, and runs all five workflows.
 * Run it to check the model works. The Swing app will replace this with a login screen.
 */
public class Main {
    public static void main(String[] args) {
        Ecosystem eco = DataSeeder.seed();
        AuthService auth = new AuthService(eco);
        WorkflowService flow = new WorkflowService();
        String pw = DataSeeder.DEMO_PASSWORD;

        System.out.println("== Login ==");
        Session session = auth.login("shelter.manager.a", pw);
        System.out.println("Logged in: " + session.getUser());
        System.out.println("Work area: " + session.getUser().getRole().getName());
        auth.logout(session);

        User restaurantMgr = user(eco, "restaurant.manager");
        User donationCoord = user(eco, "donation.coordinator");
        User inventoryMgr = user(eco, "inventory.manager");
        User distribution = user(eco, "distribution.coordinator");
        User delivery = user(eco, "delivery.coordinator");
        User shelterMgrA = user(eco, "shelter.manager.a");
        User intakeA = user(eco, "shelter.intake.a");
        User shelterMgrB = user(eco, "shelter.manager.b");
        Organization bank = eco.findOrganization("Central Community Food Bank").orElseThrow();
        Organization shelterB = eco.findOrganization("Community Shelter B").orElseThrow();
        Volunteer volunteer = bank.getAvailableVolunteers().get(0);

        System.out.println("\n== 1-2. Donation and collection ==");
        DonationCollectionRequest donation = flow.submitDonation(restaurantMgr, bank,
                List.of(new FoodItem("Soup", 30, "cans", LocalDate.now().plusDays(10))));
        flow.acceptDonation(donation, donationCoord);
        flow.assignPickup(donation, volunteer, delivery);
        flow.startPickup(donation, delivery);
        flow.completeCollection(donation, inventoryMgr);
        System.out.println(donation + " -> bank now holds " + bank.getInventory().getTotalQuantity() + " units");

        System.out.println("\n== 3-4. Shelter request, allocation, delivery ==");
        FoodRequest request = flow.submitFoodRequest(shelterMgrA, bank, List.of(new RequestedItem("Rice", 40)));
        flow.allocate(request, distribution);
        DeliveryAssignmentRequest assignment = flow.assignDelivery(request, volunteer, LocalDate.now(), delivery);
        flow.startDelivery(assignment, delivery);
        flow.confirmDelivery(assignment, intakeA, 38, "2 kg bag was torn");
        System.out.println(request + " | discrepancy: " + assignment.getDelivery().getDiscrepancyNote());

        System.out.println("\n== 5. Redistribution between shelters ==");
        FoodRedistributionRequest transfer = flow.requestRedistribution(shelterMgrA, shelterB,
                List.of(new RequestedItem("Rice", 10)));
        flow.approveRedistribution(transfer, shelterMgrB);
        flow.completeRedistribution(transfer, shelterMgrA);
        System.out.println(transfer);

        System.out.println("\n== Report ==");
        ReportService reports = new ReportService();
        System.out.println(reports.summary(eco));
        reports.inventoryByOrganization(eco).forEach((org, qty) -> System.out.println("  " + org + ": " + qty));
    }

    private static User user(Ecosystem eco, String username) {
        return eco.getUserDirectory().find(username).orElseThrow();
    }
}
