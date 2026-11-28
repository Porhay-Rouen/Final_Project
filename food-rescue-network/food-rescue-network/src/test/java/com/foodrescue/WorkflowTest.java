package com.foodrescue;

import static org.junit.jupiter.api.Assertions.*;

import com.foodrescue.exception.InvalidStatusTransitionException;
import com.foodrescue.exception.InventoryException;
import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.*;
import com.foodrescue.model.user.User;
import com.foodrescue.service.ReportService;
import com.foodrescue.service.WorkflowService;
import com.foodrescue.util.DataSeeder;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WorkflowTest {
    Ecosystem eco;
    WorkflowService flow = new WorkflowService();
    Organization bank, shelterA, shelterB;
    User restaurant, donationCoord, inventoryMgr, distribution, delivery, managerA, intakeA, managerB, intakeB;
    Volunteer volunteer;

    @BeforeEach
    void setUp() {
        eco = DataSeeder.seed();
        bank = eco.findOrganization("Central Community Food Bank").orElseThrow();
        shelterA = eco.findOrganization("Community Shelter A").orElseThrow();
        shelterB = eco.findOrganization("Community Shelter B").orElseThrow();
        restaurant = u("restaurant.manager");
        donationCoord = u("donation.coordinator");
        inventoryMgr = u("inventory.manager");
        distribution = u("distribution.coordinator");
        delivery = u("delivery.coordinator");
        managerA = u("shelter.manager.a");
        intakeA = u("shelter.intake.a");
        managerB = u("shelter.manager.b");
        intakeB = u("shelter.intake.b");
        volunteer = bank.getAvailableVolunteers().get(0);
    }

    User u(String name) { return eco.getUserDirectory().find(name).orElseThrow(); }
    List<FoodItem> soup(int qty) { return List.of(new FoodItem("Soup", qty, "cans", LocalDate.now().plusDays(10))); }

    @Test
    void donationFlowFillsTheFoodBankInventory() {
        int before = bank.getInventory().getTotalQuantity();
        DonationCollectionRequest d = flow.submitDonation(restaurant, bank, soup(30));
        assertTrue(bank.getWorkQueue().getRequests().contains(d));
        assertTrue(restaurant.getOrganization().getWorkQueue().getRequests().contains(d));
        flow.acceptDonation(d, donationCoord);
        flow.assignPickup(d, volunteer, delivery);
        assertFalse(volunteer.isAvailable());
        flow.startPickup(d, delivery);
        flow.completeCollection(d, inventoryMgr);
        assertTrue(volunteer.isAvailable());
        assertEquals(before + 30, bank.getInventory().getTotalQuantity());
        assertEquals(30, bank.getInventory().getQuantity("Soup"));
    }

    @Test
    void inventoryDoesNotChangeBeforeTheFoodArrives() {
        int before = bank.getInventory().getTotalQuantity();
        DonationCollectionRequest d = flow.submitDonation(restaurant, bank, soup(30));
        flow.acceptDonation(d, donationCoord);
        assertEquals(before, bank.getInventory().getTotalQuantity());
        assertThrows(InvalidStatusTransitionException.class, () -> flow.completeCollection(d, inventoryMgr));
        assertEquals(before, bank.getInventory().getTotalQuantity());
    }

    @Test
    void wrongRoleOrWrongOrganizationIsBlocked() {
        DonationCollectionRequest d = flow.submitDonation(restaurant, bank, soup(5));
        assertThrows(SecurityException.class, () -> flow.acceptDonation(d, managerA));
        assertThrows(SecurityException.class, () -> flow.acceptDonation(d, inventoryMgr));
        assertThrows(SecurityException.class, () -> flow.submitDonation(managerA, bank, soup(5)));
        assertThrows(SecurityException.class,
                () -> flow.submitFoodRequest(restaurant, bank, List.of(new RequestedItem("Rice", 1))));
        FoodRequest r = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 1)));
        assertThrows(SecurityException.class, () -> flow.allocate(r, donationCoord));
        assertEquals(RequestStatus.SUBMITTED, r.getStatus());
    }

    @Test
    void cannotAllocateMoreThanTheFoodBankHasAndNothingIsTaken() {
        int before = bank.getInventory().getTotalQuantity();
        FoodRequest r = flow.submitFoodRequest(managerA, bank,
                List.of(new RequestedItem("Bread", 10), new RequestedItem("Rice", 9999)));
        assertThrows(InventoryException.class, () -> flow.allocate(r, distribution));
        assertEquals(RequestStatus.SUBMITTED, r.getStatus());
        assertEquals(before, bank.getInventory().getTotalQuantity());
        assertEquals(60, bank.getInventory().getQuantity("Bread"));
    }

    @Test
    void cannotAllocateTwice() {
        FoodRequest r = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 10)));
        flow.allocate(r, distribution);
        assertThrows(InvalidStatusTransitionException.class, () -> flow.allocate(r, distribution));
        assertEquals(110, bank.getInventory().getQuantity("Rice"));
    }

    @Test
    void deliveryWithDiscrepancyNeedsANoteAndOnlyReceivedFoodIsAdded() {
        FoodRequest r = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 40)));
        flow.allocate(r, distribution);
        DeliveryAssignmentRequest a = flow.assignDelivery(r, volunteer, LocalDate.now(), delivery);
        assertThrows(InvalidStatusTransitionException.class, () -> flow.confirmDelivery(a, intakeA, 40, null));
        flow.startDelivery(a, delivery);
        assertThrows(SecurityException.class, () -> flow.confirmDelivery(a, intakeB, 40, null));
        assertThrows(IllegalArgumentException.class, () -> flow.confirmDelivery(a, intakeA, 35, " "));
        assertThrows(IllegalArgumentException.class, () -> flow.confirmDelivery(a, intakeA, 41, "x"));
        assertEquals(0, shelterA.getInventory().getTotalQuantity());
        flow.confirmDelivery(a, intakeA, 38, "Torn bag");
        assertTrue(a.getDelivery().hasDiscrepancy());
        assertEquals(38, shelterA.getInventory().getQuantity("Rice"));
        assertEquals(RequestStatus.COMPLETED, r.getStatus());
        assertEquals(RequestStatus.COMPLETED, a.getStatus());
        assertTrue(volunteer.isAvailable());
    }

    @Test
    void busyVolunteerCannotBeAssignedTwice() {
        FoodRequest r1 = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 5)));
        FoodRequest r2 = flow.submitFoodRequest(managerB, bank, List.of(new RequestedItem("Rice", 5)));
        flow.allocate(r1, distribution);
        flow.allocate(r2, distribution);
        flow.assignDelivery(r1, volunteer, LocalDate.now(), delivery);
        assertThrows(IllegalStateException.class, () -> flow.assignDelivery(r2, volunteer, LocalDate.now(), delivery));
        assertEquals(RequestStatus.APPROVED, r2.getStatus());
    }

    @Test
    void redistributionMovesFoodBetweenShelters() {
        FoodRedistributionRequest t = flow.requestRedistribution(managerA, shelterB, List.of(new RequestedItem("Rice", 10)));
        assertThrows(SecurityException.class, () -> flow.approveRedistribution(t, managerA));
        flow.approveRedistribution(t, managerB);
        assertEquals(20, shelterB.getInventory().getQuantity("Rice"));
        flow.completeRedistribution(t, managerA);
        assertEquals(10, shelterA.getInventory().getQuantity("Rice"));
        assertEquals(RequestStatus.COMPLETED, t.getStatus());
    }

    @Test
    void redistributionNeedsEnoughStockAndADifferentShelter() {
        FoodRedistributionRequest t = flow.requestRedistribution(managerA, shelterB, List.of(new RequestedItem("Rice", 500)));
        assertThrows(InventoryException.class, () -> flow.approveRedistribution(t, managerB));
        assertEquals(30, shelterB.getInventory().getQuantity("Rice"));
        assertThrows(IllegalArgumentException.class,
                () -> flow.requestRedistribution(managerA, shelterA, List.of(new RequestedItem("Rice", 1))));
        assertThrows(IllegalArgumentException.class,
                () -> flow.requestRedistribution(managerA, bank, List.of(new RequestedItem("Rice", 1))));
    }

    @Test
    void reportsCountTheWork() {
        DonationCollectionRequest d = flow.submitDonation(restaurant, bank, soup(30));
        flow.acceptDonation(d, donationCoord);
        flow.assignPickup(d, volunteer, delivery);
        flow.startPickup(d, delivery);
        flow.completeCollection(d, inventoryMgr);
        flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 5)));
        ReportService.SummaryReport report = new ReportService().summary(eco);
        assertEquals(6, report.organizations());
        assertEquals(1, report.donationsReceived());
        assertEquals(30, report.donatedQuantityReceived());
        assertEquals(1, report.pendingRequests());
        assertEquals(1, report.completedRequests());
        assertEquals(410, report.foodBankStock());
    }

    @Test
    void rolesBuildTheirWorkArea() {
        for (User user : eco.getUserDirectory().getAll()) {
            var ctx = new com.foodrescue.model.role.WorkAreaContext(user, user.getOrganization(), user.getEnterprise(), eco);
            assertNotNull(user.getRole().createWorkArea(ctx), user.getRole().getName());
        }
    }
}
