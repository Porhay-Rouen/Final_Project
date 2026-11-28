package com.foodrescue.model.request;

import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.food.Donation;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.user.User;
import com.foodrescue.util.Validator;

/** Supplier to Food Bank: "please collect this surplus food". */
public class DonationCollectionRequest extends WorkRequest {
    private final Donation donation;
    private Volunteer pickupVolunteer;

    public DonationCollectionRequest(User sender, Organization foodBank, Donation donation) {
        super(sender, Validator.requireNonNull(donation, "Donation").getSupplier(), foodBank,
                "Donation of " + donation.getTotalQuantity() + " units");
        this.donation = donation;
    }

    public Donation getDonation() { return donation; }
    public Volunteer getPickupVolunteer() { return pickupVolunteer; }
    public void setPickupVolunteer(Volunteer volunteer) { this.pickupVolunteer = volunteer; }

    @Override
    public String getRequestType() { return "Donation Collection Request"; }

    @Override
    public int getTotalQuantity() { return donation.getTotalQuantity(); }
}
