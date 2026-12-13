package com.foodrescue.service;

import com.foodrescue.exception.InvalidStatusTransitionException;
import com.foodrescue.exception.InventoryException;
import com.foodrescue.model.delivery.Delivery;
import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.food.Donation;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.food.Inventory;
import com.foodrescue.model.org.EnterpriseType;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.org.OrganizationType;
import com.foodrescue.model.request.DeliveryAssignmentRequest;
import com.foodrescue.model.request.DonationCollectionRequest;
import com.foodrescue.model.request.FoodRedistributionRequest;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.request.WorkRequest;
import com.foodrescue.model.role.DeliveryVolunteerCoordinatorRole;
import com.foodrescue.model.role.DistributionCoordinatorRole;
import com.foodrescue.model.role.DonationCoordinatorRole;
import com.foodrescue.model.role.InventoryManagerRole;
import com.foodrescue.model.role.Role;
import com.foodrescue.model.role.ShelterIntakeCoordinatorRole;
import com.foodrescue.model.role.ShelterManagerRole;
import com.foodrescue.model.user.User;
import com.foodrescue.util.Validator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The five workflows of the network. Each method checks the user's role, then the request status,
 * then changes inventory. A permission problem throws SecurityException, a bad status change throws
 * InvalidStatusTransitionException, and missing stock throws InventoryException.
 *
 * 1 Donation: submitDonation, acceptDonation / rejectDonation
 * 2 Collection: assignPickup, startPickup, completeCollection
 * 3 Requests: submitFoodRequest, allocate / rejectFoodRequest
 * 4 Delivery: assignDelivery, startDelivery, confirmDelivery
 * 5 Redistribution: requestRedistribution, approveRedistribution, completeRedistribution
 */
public class WorkflowService {

    // ---------- 1. Food donation ----------

    public DonationCollectionRequest submitDonation(User supplierUser, Organization foodBank, List<FoodItem> items) {
        requireEnterprise(supplierUser, EnterpriseType.FOOD_SUPPLIER);
        requireFoodBank(foodBank);

        if (items == null || items.isEmpty()) {
        throw new IllegalArgumentException("Please select food to donate.");
        }

        // Restaurants donate surplus food they type in, so they have no stock to check.
        if (supplierUser.getOrganization().getType() == OrganizationType.RESTAURANT) {
            DonationCollectionRequest direct = new DonationCollectionRequest(
                    supplierUser, foodBank, new Donation(supplierUser.getOrganization(), items));
            direct.dispatch();
            return direct;
        }

        Inventory inventory = supplierUser.getOrganization().getInventory();
        Map<String, Integer> needed = new LinkedHashMap<>();
        Map<String, String> names = new LinkedHashMap<>();

    for (FoodItem item : items) {
        if (item == null || item.getQuantity() <= 0) {
            throw new IllegalArgumentException("Invalid donation quantity.");
        }

        String key = item.getName().toLowerCase();
        needed.merge(key, item.getQuantity(), Integer::sum);
        names.put(key, item.getName());
    }

    for (Map.Entry<String, Integer> entry : needed.entrySet()) {
        if (!inventory.hasStock(names.get(entry.getKey()), entry.getValue())) {
            throw new InventoryException("Not enough " + names.get(entry.getKey()) + " in stock.");
        }
    }

    List<FoodItem> removed = new ArrayList<>();

    try {
        for (Map.Entry<String, Integer> entry : needed.entrySet()) {
            removed.addAll(inventory.remove(
                    names.get(entry.getKey()), entry.getValue()));
        }

        Donation donation = new Donation(supplierUser.getOrganization(), removed);
        DonationCollectionRequest request =
                new DonationCollectionRequest(supplierUser, foodBank, donation);

        request.dispatch();
        return request;

    } catch (RuntimeException e) {
        inventory.addAll(removed);
        throw e;
    }

        
    }

    public void acceptDonation(DonationCollectionRequest request, User coordinator) {
        require(coordinator, DonationCoordinatorRole.class, request.getReceiverOrg());
        request.updateStatus(RequestStatus.APPROVED, coordinator);
    }

    public void rejectDonation(DonationCollectionRequest request, User coordinator) {
       require(coordinator, DonationCoordinatorRole.class, request.getReceiverOrg());
       ensureCanMove(request, RequestStatus.REJECTED);
       request.updateStatus(RequestStatus.REJECTED, coordinator);
       
        // Only grocery stock was taken out on submit, so only grocery stock is returned.
        if (request.getSenderOrg().getType() == OrganizationType.GROCERY_STORE) {
            request.getSenderOrg().getInventory()
                    .addAll(copyOf(request.getDonation().getItems()));
        }
    }

    // ---------- 2. Food collection ----------

    public void assignPickup(DonationCollectionRequest request, Volunteer volunteer, User coordinator) {
        require(coordinator, DeliveryVolunteerCoordinatorRole.class, request.getReceiverOrg());
        requireVolunteer(request.getReceiverOrg(), volunteer);
        request.updateStatus(RequestStatus.ASSIGNED, coordinator);
        request.setPickupVolunteer(volunteer);
        volunteer.setAvailable(false);
    }

    public void startPickup(DonationCollectionRequest request, User coordinator) {
        require(coordinator, DeliveryVolunteerCoordinatorRole.class, request.getReceiverOrg());
        request.updateStatus(RequestStatus.IN_PROGRESS, coordinator);
    }

    /** The food arrived: the donation goes into the food bank inventory. */
    public void completeCollection(DonationCollectionRequest request, User inventoryManager) {
        require(inventoryManager, InventoryManagerRole.class, request.getReceiverOrg());
        ensureCanMove(request, RequestStatus.COMPLETED);
        request.updateStatus(RequestStatus.COMPLETED, inventoryManager);
        request.getReceiverOrg().getInventory().addAll(copyOf(request.getDonation().getItems()));
        if (request.getPickupVolunteer() != null) request.getPickupVolunteer().setAvailable(true);
    }

    // ---------- 3. Shelter requests and allocation ----------

    public FoodRequest submitFoodRequest(User shelterManager, Organization foodBank, List<RequestedItem> items) {
        require(shelterManager, ShelterManagerRole.class, shelterManager == null ? null : shelterManager.getOrganization());
        requireFoodBank(foodBank);
        FoodRequest request = new FoodRequest(shelterManager, foodBank, items);
        request.dispatch();
        return request;
    }

    /** Approves the request and takes the food out of the food bank inventory (earliest expiration first). */
    public void allocate(FoodRequest request, User distributionCoordinator) {
        require(distributionCoordinator, DistributionCoordinatorRole.class, request.getReceiverOrg());
        ensureCanMove(request, RequestStatus.APPROVED);
        request.setAllocatedItems(takeFromInventory(request.getRequestedItems(), request.getReceiverOrg().getInventory()));
        request.updateStatus(RequestStatus.APPROVED, distributionCoordinator);
    }

    public void rejectFoodRequest(FoodRequest request, User distributionCoordinator) {
        require(distributionCoordinator, DistributionCoordinatorRole.class, request.getReceiverOrg());
        request.updateStatus(RequestStatus.REJECTED, distributionCoordinator);
    }

    // ---------- 4. Delivery and confirmation ----------

    public DeliveryAssignmentRequest assignDelivery(FoodRequest request, Volunteer volunteer,
                                                    LocalDate pickupDate, User coordinator) {
        require(coordinator, DeliveryVolunteerCoordinatorRole.class, request.getReceiverOrg());
        requireVolunteer(request.getReceiverOrg(), volunteer);
        ensureCanMove(request, RequestStatus.ASSIGNED);
        Delivery delivery = new Delivery(request, volunteer, pickupDate);
        request.updateStatus(RequestStatus.ASSIGNED, coordinator);
        DeliveryAssignmentRequest assignment = new DeliveryAssignmentRequest(coordinator, delivery);
        assignment.dispatch();
        assignment.updateStatus(RequestStatus.APPROVED, coordinator);
        assignment.updateStatus(RequestStatus.ASSIGNED, coordinator);
        volunteer.setAvailable(false);
        return assignment;
    }

    public void startDelivery(DeliveryAssignmentRequest assignment, User coordinator) {
        FoodRequest request = assignment.getDelivery().getRequest();
        require(coordinator, DeliveryVolunteerCoordinatorRole.class, request.getReceiverOrg());
        ensureCanMove(assignment, RequestStatus.IN_PROGRESS);
        assignment.updateStatus(RequestStatus.IN_PROGRESS, coordinator);
        request.updateStatus(RequestStatus.IN_PROGRESS, coordinator);
    }

    /** The shelter confirms what arrived. Less than expected is saved as a discrepancy with the note. */
    public void confirmDelivery(DeliveryAssignmentRequest assignment, User intakeCoordinator,
                                int receivedQuantity, String note) {
        Delivery delivery = assignment.getDelivery();
        FoodRequest request = delivery.getRequest();
        require(intakeCoordinator, ShelterIntakeCoordinatorRole.class, request.getSenderOrg());
        if (assignment.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException("The delivery has not started yet.");
        }
        delivery.confirm(receivedQuantity, note);
        int remaining = receivedQuantity;
        for (FoodItem item : request.getAllocatedItems()) {
            if (remaining == 0) break;
            int take = Math.min(remaining, item.getQuantity());
            request.getSenderOrg().getInventory().add(item.copyWithQuantity(take));
            remaining -= take;
        }
        assignment.updateStatus(RequestStatus.COMPLETED, intakeCoordinator);
        request.updateStatus(RequestStatus.COMPLETED, intakeCoordinator);
        delivery.getVolunteer().setAvailable(true);
    }

    // ---------- 5. Food redistribution between shelters ----------

    public FoodRedistributionRequest requestRedistribution(User shelterManager, Organization donorShelter,
                                                           List<RequestedItem> items) {
        require(shelterManager, ShelterManagerRole.class, shelterManager == null ? null : shelterManager.getOrganization());
        Validator.requireNonNull(donorShelter, "Donor shelter");
        if (donorShelter.getType() != OrganizationType.SHELTER || donorShelter == shelterManager.getOrganization()) {
            throw new IllegalArgumentException("Choose a different shelter to request food from.");
        }
        FoodRedistributionRequest request = new FoodRedistributionRequest(shelterManager, donorShelter, items);
        request.dispatch();
        return request;
    }

    public void approveRedistribution(FoodRedistributionRequest request, User donorManager) {
        require(donorManager, ShelterManagerRole.class, request.getReceiverOrg());
        ensureCanMove(request, RequestStatus.APPROVED);
        request.setTransferredItems(takeFromInventory(request.getRequestedItems(), request.getReceiverOrg().getInventory()));
        request.updateStatus(RequestStatus.APPROVED, donorManager);
    }

    public void rejectRedistribution(FoodRedistributionRequest request, User donorManager) {
        require(donorManager, ShelterManagerRole.class, request.getReceiverOrg());
        request.updateStatus(RequestStatus.REJECTED, donorManager);
    }

    /** The requesting shelter has received the food: it goes into that shelter's inventory. */
    public void completeRedistribution(FoodRedistributionRequest request, User requesterManager) {
        require(requesterManager, ShelterManagerRole.class, request.getSenderOrg());
        ensureCanMove(request, RequestStatus.IN_PROGRESS);
        request.updateStatus(RequestStatus.IN_PROGRESS, requesterManager);
        request.updateStatus(RequestStatus.COMPLETED, requesterManager);
        request.getSenderOrg().getInventory().addAll(copyOf(request.getTransferredItems()));
    }

    // ---------- helpers ----------

    private static void require(User actor, Class<? extends Role> role, Organization org) {
        Validator.requireNonNull(actor, "User");
        if (!role.isInstance(actor.getRole())) {
            throw new SecurityException(actor.getRole().getName() + " is not allowed to do this.");
        }
        if (org != null && actor.getOrganization() != org) {
            throw new SecurityException(actor.getUsername() + " does not belong to " + org.getName() + ".");
        }
    }

    private static void requireEnterprise(User actor, EnterpriseType type) {
        Validator.requireNonNull(actor, "User");
        if (actor.getRole().getEnterpriseType() != type || actor.getOrganization() == null) {
            throw new SecurityException(actor.getRole().getName() + " is not allowed to do this.");
        }
    }

    private static void requireFoodBank(Organization org) {
        Validator.requireNonNull(org, "Food bank");
        if (org.getEnterprise() == null || org.getEnterprise().getType() != EnterpriseType.FOOD_BANK) {
            throw new IllegalArgumentException(org.getName() + " is not a food bank organization.");
        }
    }

    private static void requireVolunteer(Organization bank, Volunteer volunteer) {
        Validator.requireNonNull(volunteer, "Volunteer");
        if (!bank.getVolunteers().contains(volunteer)) {
            throw new IllegalArgumentException(volunteer.getName() + " does not volunteer for " + bank.getName() + ".");
        }
        if (!volunteer.isAvailable()) {
            throw new IllegalStateException(volunteer.getName() + " is not available.");
        }
    }

    /** Checks the status change is allowed BEFORE anything else is changed (inventory, volunteers). */
    private static void ensureCanMove(WorkRequest request, RequestStatus next) {
        if (!request.getStatus().canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(
                    "A " + request.getStatus() + " request cannot be changed to " + next + ".");
        }
    }

    //
    /** Takes all requested food out of the inventory, or nothing at all when any line is short. */
    private static List<FoodItem> takeFromInventory(List<RequestedItem> requested, Inventory inventory) {
        Map<String, Integer> needed = new LinkedHashMap<>();
        for (RequestedItem item : requested) needed.merge(item.name().toLowerCase(), item.quantity(), Integer::sum);
        for (Map.Entry<String, Integer> line : needed.entrySet()) {
            if (!inventory.hasStock(line.getKey(), line.getValue())) {
                throw new InventoryException("Not enough " + line.getKey() + " in stock (requested "
                        + line.getValue() + ", available " + inventory.getQuantity(line.getKey()) + ").");
            }
        }
        List<FoodItem> taken = new ArrayList<>();
        for (Map.Entry<String, Integer> line : needed.entrySet()) {
            taken.addAll(inventory.remove(line.getKey(), line.getValue()));
        }
        return taken;
    }

    private static List<FoodItem> copyOf(List<FoodItem> items) {
        return items.stream().map(i -> i.copyWithQuantity(i.getQuantity())).toList();
    }
}