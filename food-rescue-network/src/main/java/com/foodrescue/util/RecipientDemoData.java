/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.foodrescue.util;

import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.FoodRedistributionRequest;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.user.User;
import com.foodrescue.service.WorkflowService;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author muykhim
 */
/** Sample requests for the two shelters, so the recipient screens and reports have data to show. */
public final class RecipientDemoData {
    private RecipientDemoData() { }

    public static Ecosystem addSamples(Ecosystem eco) {
        WorkflowService flow = new WorkflowService();
        Organization bank = eco.findOrganization("Central Community Food Bank").orElseThrow();
        Organization shelterA = eco.findOrganization("Community Shelter A").orElseThrow();
        Organization shelterB = eco.findOrganization("Community Shelter B").orElseThrow();
        User managerA = user(eco, "shelter.manager.a");
        User managerB = user(eco, "shelter.manager.b");
        User intakeA = user(eco, "shelter.intake.a");
        User distribution = user(eco, "distribution.coordinator");
        User delivery = user(eco, "delivery.coordinator");
        Volunteer volunteer = bank.getAvailableVolunteers().get(0);
        LocalDate today = LocalDate.now();

        // 1. Completed delivery, everything arrived
        FoodRequest rice = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 20)));
        flow.allocate(rice, distribution);
        DeliveryAssignmentRequest d1 = flow.assignDelivery(rice, volunteer, today, delivery);
        flow.startDelivery(d1, delivery);
        flow.confirmDelivery(d1, intakeA, 20, null);

        // 2. Completed delivery with a discrepancy (9 of 10 arrived)
        FoodRequest bread = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Bread", 10)));
        flow.allocate(bread, distribution);
        DeliveryAssignmentRequest d2 = flow.assignDelivery(bread, volunteer, today, delivery);
        flow.startDelivery(d2, delivery);
        flow.confirmDelivery(d2, intakeA, 9, "1 loaf was crushed");

        // 3. Delivery on its way (the intake coordinator can confirm it)
        FoodRequest beans = flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Canned beans", 30)));
        flow.allocate(beans, distribution);
        DeliveryAssignmentRequest d3 = flow.assignDelivery(beans, volunteer, today, delivery);
        flow.startDelivery(d3, delivery);

        // 4. Waiting for the food bank
        flow.submitFoodRequest(managerA, bank, List.of(new RequestedItem("Rice", 15)));

        // 5. Shelter transfers: one completed, one waiting for Shelter B, one waiting for Shelter A
        FoodRedistributionRequest done = flow.requestRedistribution(managerA, shelterB, List.of(new RequestedItem("Rice", 5)));
        flow.approveRedistribution(done, managerB);
        flow.completeRedistribution(done, managerA);
        flow.requestRedistribution(managerA, shelterB, List.of(new RequestedItem("Rice", 10)));
        flow.requestRedistribution(managerB, shelterA, List.of(new RequestedItem("Rice", 5)));
        return eco;
    }

    private static User user(Ecosystem eco, String username) {
        return eco.getUserDirectory().find(username).orElseThrow();
    }
}
