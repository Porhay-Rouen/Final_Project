/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue;

import static org.junit.jupiter.api.Assertions.*;

import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.FoodRedistributionRequest;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.user.User;
import com.foodrescue.service.WorkflowService;
import com.foodrescue.util.DataSeeder;
import com.foodrescue.util.RecipientDemoData;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for the Food Recipient enterprise: shelter requests, deliveries, discrepancies and transfers. */
class RecipientWorkflowTest {
    Ecosystem eco;
    WorkflowService flow = new WorkflowService();
    Organization bank, shelterA, shelterB;
    User managerA, intakeA, managerB, intakeB, distribution, delivery;
    Volunteer volunteer;

    @BeforeEach
    void setUp() {
        eco = DataSeeder.seed();
        bank = eco.findOrganization("Central Community Food Bank").orElseThrow();
        shelterA = eco.findOrganization("Community Shelter A").orElseThrow();
        shelterB = eco.findOrganization("Community Shelter B").orElseThrow();
        managerA = u("shelter.manager.a");
        intakeA = u("shelter.intake.a");
        managerB = u("shelter.manager.b");
        intakeB = u("shelter.intake.b");
        distribution = u("distribution.coordinator");
        delivery = u("delivery.coordinator");
        volunteer = bank.getAvailableVolunteers().get(0);
    }

    User u(String name) { return eco.getUserDirectory().find(name).orElseThrow(); }

    /** A request for 20 Rice that is allocated and on its way to Shelter A (status In Progress). */
    DeliveryAssignmentRequest deliveryOnItsWay() {
        FoodRequest request = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 20)));
        flow.allocate(request, distribution);
        DeliveryAssignmentRequest assignment = flow.assignDelivery(request, volunteer, LocalDate.now(), delivery);
        flow.startDelivery(assignment, delivery);
        return assignment;
    }

    // ---------- food requests ----------

    @Test
    void newFoodRequestReachesBothQueuesAsSubmitted() {
        FoodRequest r = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 10)));
        assertEquals(RequestStatus.SUBMITTED, r.getStatus());
        assertTrue(shelterA.getWorkQueue().getRequests().contains(r));
        assertTrue(bank.getWorkQueue().getRequests().contains(r));
        assertEquals(10, r.getTotalQuantity());
    }

    @Test
    void foodRequestNeedsItemsAndPositiveQuantities() {
        assertThrows(IllegalArgumentException.class, () -> new RequestedItem("  ", 5));
        assertThrows(IllegalArgumentException.class, () -> new RequestedItem("Rice", 0));
        assertThrows(IllegalArgumentException.class, () -> new RequestedItem("Rice", -3));
        assertThrows(IllegalArgumentException.class, () -> flow.submitFoodRequest(managerA, bank, List.of()));
    }

    @Test
    void onlyAShelterManagerCanAskTheFoodBank() {
        List<RequestedItem> items = List.of(new RequestedItem("Rice", 5));
        assertThrows(SecurityException.class, () -> flow.submitFoodRequest(intakeA, bank, items));
        assertThrows(SecurityException.class, () -> flow.submitFoodRequest(distribution, bank, items));
    }

    @Test
    void aFoodRequestCannotBeSentToAShelter() {
        List<RequestedItem> items = List.of(new RequestedItem("Rice", 5));
        assertThrows(RuntimeException.class, () -> flow.submitFoodRequest(managerA, shelterB, items));
    }

    // ---------- deliveries ----------

    @Test
    void fullDeliveryAddsEverythingToTheShelterInventory() {
        DeliveryAssignmentRequest d = deliveryOnItsWay();
        int before = shelterA.getInventory().getTotalQuantity();
        flow.confirmDelivery(d, intakeA, 20, null);
        assertEquals(before + 20, shelterA.getInventory().getTotalQuantity());
        assertFalse(d.getDelivery().hasDiscrepancy());
        assertEquals(RequestStatus.COMPLETED, d.getStatus());
        assertEquals(RequestStatus.COMPLETED, d.getDelivery().getRequest().getStatus());
    }

    @Test
    void missingFoodNeedsANoteAndNothingChangesWithoutIt() {
        DeliveryAssignmentRequest d = deliveryOnItsWay();
        int before = shelterA.getInventory().getTotalQuantity();
        assertThrows(IllegalArgumentException.class, () -> flow.confirmDelivery(d, intakeA, 15, null));
        assertThrows(IllegalArgumentException.class, () -> flow.confirmDelivery(d, intakeA, 15, "   "));
        assertEquals(before, shelterA.getInventory().getTotalQuantity());
        assertFalse(d.getDelivery().isConfirmed());
        assertEquals(RequestStatus.IN_PROGRESS, d.getStatus());
    }

    @Test
    void discrepancyIsRecordedWithItsNote() {
        DeliveryAssignmentRequest d = deliveryOnItsWay();
        int before = shelterA.getInventory().getTotalQuantity();
        flow.confirmDelivery(d, intakeA, 15, "Bag was torn");
        assertTrue(d.getDelivery().hasDiscrepancy());
        assertEquals("Bag was torn", d.getDelivery().getDiscrepancyNote());
        assertEquals(15, d.getDelivery().getReceivedQuantity());
        assertEquals(before + 15, shelterA.getInventory().getTotalQuantity());   // only what arrived is added
    }

    @Test
    void receivedQuantityMustStayBetweenZeroAndExpected() {
        DeliveryAssignmentRequest d = deliveryOnItsWay();
        assertThrows(IllegalArgumentException.class, () -> flow.confirmDelivery(d, intakeA, 21, null));
        assertThrows(IllegalArgumentException.class, () -> flow.confirmDelivery(d, intakeA, -1, "x"));
        assertFalse(d.getDelivery().isConfirmed());
    }

    @Test
    void deliveryCannotBeConfirmedBeforeItStartsOrTwice() {
        FoodRequest request = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 10)));
        flow.allocate(request, distribution);
        DeliveryAssignmentRequest notStarted = flow.assignDelivery(request, volunteer, LocalDate.now(), delivery);
        assertThrows(IllegalStateException.class, () -> flow.confirmDelivery(notStarted, intakeA, 10, null));

        flow.startDelivery(notStarted, delivery);
        flow.confirmDelivery(notStarted, intakeA, 10, null);
        assertThrows(IllegalStateException.class, () -> flow.confirmDelivery(notStarted, intakeA, 10, null));
    }

    @Test
    void onlyTheIntakeCoordinatorOfTheSameShelterCanConfirm() {
        DeliveryAssignmentRequest d = deliveryOnItsWay();
        assertThrows(SecurityException.class, () -> flow.confirmDelivery(d, intakeB, 20, null));   // other shelter
        assertThrows(SecurityException.class, () -> flow.confirmDelivery(d, managerA, 20, null));  // wrong role
        assertFalse(d.getDelivery().isConfirmed());
    }

    // ---------- transfers between shelters ----------

    @Test
    void approvedTransferMovesFoodFromDonorToRequester() {
        int donorBefore = shelterB.getInventory().getQuantity("Rice");
        int requesterBefore = shelterA.getInventory().getQuantity("Rice");
        FoodRedistributionRequest t = flow.requestRedistribution(managerA, shelterB, List.of(new RequestedItem("Rice", 10)));
        assertEquals(RequestStatus.SUBMITTED, t.getStatus());
        flow.approveRedistribution(t, managerB);
        assertEquals(donorBefore - 10, shelterB.getInventory().getQuantity("Rice"));   // leaves the donor now
        assertEquals(requesterBefore, shelterA.getInventory().getQuantity("Rice"));    // not yet received
        flow.completeRedistribution(t, managerA);
        assertEquals(requesterBefore + 10, shelterA.getInventory().getQuantity("Rice"));
        assertEquals(RequestStatus.COMPLETED, t.getStatus());
    }

    @Test
    void rejectedTransferLeavesBothInventoriesUntouched() {
        int donorBefore = shelterB.getInventory().getTotalQuantity();
        int requesterBefore = shelterA.getInventory().getTotalQuantity();
        FoodRedistributionRequest t = flow.requestRedistribution(managerA, shelterB, List.of(new RequestedItem("Rice", 10)));
        flow.rejectRedistribution(t, managerB);
        assertEquals(RequestStatus.REJECTED, t.getStatus());
        assertEquals(donorBefore, shelterB.getInventory().getTotalQuantity());
        assertEquals(requesterBefore, shelterA.getInventory().getTotalQuantity());
        assertThrows(IllegalStateException.class, () -> flow.approveRedistribution(t, managerB));   // rejected is final
    }

    @Test
    void transferNeedsEnoughStockAndStaysSubmittedWhenItFails() {
        int donorBefore = shelterB.getInventory().getTotalQuantity();
        FoodRedistributionRequest t = flow.requestRedistribution(managerA, shelterB, List.of(new RequestedItem("Rice", 1000)));
        assertThrows(RuntimeException.class, () -> flow.approveRedistribution(t, managerB));
        assertEquals(RequestStatus.SUBMITTED, t.getStatus());
        assertEquals(donorBefore, shelterB.getInventory().getTotalQuantity());
    }

    @Test
    void transferRulesAboutWhoMayDoWhat() {
        List<RequestedItem> items = List.of(new RequestedItem("Rice", 5));
        assertThrows(IllegalArgumentException.class, () -> flow.requestRedistribution(managerA, shelterA, items));  // itself
        assertThrows(IllegalArgumentException.class, () -> flow.requestRedistribution(managerA, bank, items));      // not a shelter
        assertThrows(SecurityException.class, () -> flow.requestRedistribution(intakeA, shelterB, items));          // wrong role
        FoodRedistributionRequest t = flow.requestRedistribution(managerA, shelterB, items);
        assertThrows(SecurityException.class, () -> flow.approveRedistribution(t, managerA));   // the requester cannot approve
        assertThrows(IllegalStateException.class, () -> flow.completeRedistribution(t, managerA));   // not approved yet
    }

    // ---------- sample data ----------

    @Test
    void recipientSampleDataAddsRequestsDeliveriesAndTransfers() {
        // Count what is there before, so the test still works if the seeder adds its own requests
        int requestsBefore = shelterA.getWorkQueue().getByType(FoodRequest.class).size();
        int completedBefore = completedFoodRequests();
        int transfersBefore = shelterA.getWorkQueue().getByType(FoodRedistributionRequest.class).size();
        int deliveriesBefore = deliveries().size();

        RecipientDemoData.addSamples(eco);

        assertEquals(requestsBefore + 4, shelterA.getWorkQueue().getByType(FoodRequest.class).size());
        assertEquals(completedBefore + 2, completedFoodRequests());
        assertEquals(transfersBefore + 3, shelterA.getWorkQueue().getByType(FoodRedistributionRequest.class).size());
        List<DeliveryAssignmentRequest> added = deliveries();
        assertEquals(deliveriesBefore + 3, added.size());
        assertEquals(2, (int) added.stream().filter(d -> d.getDelivery().isConfirmed()).count());
        assertEquals(1, (int) added.stream().filter(d -> d.getDelivery().hasDiscrepancy()).count());
    }

    int completedFoodRequests() {
        return (int) shelterA.getWorkQueue().getByType(FoodRequest.class).stream()
                .filter(r -> r.getStatus() == RequestStatus.COMPLETED).count();
    }

    List<DeliveryAssignmentRequest> deliveries() {
        return eco.getAllRequests().stream()
                .filter(w -> w instanceof DeliveryAssignmentRequest)
                .map(w -> (DeliveryAssignmentRequest) w).toList();
    }
}

