package com.foodrescue.model.delivery;

import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.util.Validator;
import java.time.LocalDate;
import java.util.UUID;

/** One delivery of allocated food to a shelter, carried out by a volunteer. */
public class Delivery {
    private final String id = UUID.randomUUID().toString();
    private final FoodRequest request;
    private final Volunteer volunteer;
    private final LocalDate pickupDate;
    private boolean confirmed;
    private int receivedQuantity;
    private String discrepancyNote;

    public Delivery(FoodRequest request, Volunteer volunteer, LocalDate pickupDate) {
        this.request = Validator.requireNonNull(request, "Food request");
        this.volunteer = Validator.requireNonNull(volunteer, "Volunteer");
        this.pickupDate = Validator.requireNotPast(pickupDate, "Pickup date");
    }

    /** The shelter confirms how much arrived. A smaller quantity is recorded as a discrepancy. */
    public void confirm(int received, String note) {
        if (confirmed) throw new IllegalStateException("This delivery was already confirmed.");
        int expected = getExpectedQuantity();
        if (received < 0 || received > expected) {
            throw new IllegalArgumentException("Received quantity must be between 0 and " + expected + ".");
        }
        if (received < expected) {
            discrepancyNote = Validator.requireText(note, "A note explaining the missing food");
        }
        receivedQuantity = received;
        confirmed = true;
    }

    public int getExpectedQuantity() { return request.getAllocatedQuantity(); }
    public boolean hasDiscrepancy() { return confirmed && receivedQuantity < getExpectedQuantity(); }

    public String getId() { return id; }
    public FoodRequest getRequest() { return request; }
    public Volunteer getVolunteer() { return volunteer; }
    public LocalDate getPickupDate() { return pickupDate; }
    public boolean isConfirmed() { return confirmed; }
    public int getReceivedQuantity() { return receivedQuantity; }
    public String getDiscrepancyNote() { return discrepancyNote; }
}
