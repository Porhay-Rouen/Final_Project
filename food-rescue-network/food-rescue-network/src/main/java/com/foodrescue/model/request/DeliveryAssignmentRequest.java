package com.foodrescue.model.request;

import com.foodrescue.model.delivery.Delivery;
import com.foodrescue.model.user.User;
import com.foodrescue.util.Validator;

/** Food Bank to its Delivery and Volunteer Coordinator: "deliver this food to the shelter". */
public class DeliveryAssignmentRequest extends WorkRequest {
    private final Delivery delivery;

    public DeliveryAssignmentRequest(User sender, Delivery delivery) {
        super(sender,
                Validator.requireNonNull(delivery, "Delivery").getRequest().getReceiverOrg(),
                delivery.getRequest().getReceiverOrg(),
                "Delivery for " + delivery.getRequest().getSenderOrg().getName());
        this.delivery = delivery;
    }

    public Delivery getDelivery() { return delivery; }

    @Override
    public String getRequestType() { return "Delivery Assignment Request"; }

    @Override
    public int getTotalQuantity() { return delivery.getExpectedQuantity(); }
}
