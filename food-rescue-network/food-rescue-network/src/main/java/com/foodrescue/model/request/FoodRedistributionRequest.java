package com.foodrescue.model.request;

import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.user.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One shelter asks another shelter to hand over surplus food. */
public class FoodRedistributionRequest extends WorkRequest {
    private final List<RequestedItem> requestedItems;
    private final List<FoodItem> transferredItems = new ArrayList<>();

    public FoodRedistributionRequest(User sender, Organization donorShelter, List<RequestedItem> items) {
        super(sender, sender.getOrganization(), donorShelter, "Food transfer request");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("A transfer request needs at least one item.");
        }
        this.requestedItems = new ArrayList<>(items);
    }

    public List<RequestedItem> getRequestedItems() { return Collections.unmodifiableList(requestedItems); }
    public List<FoodItem> getTransferredItems() { return Collections.unmodifiableList(transferredItems); }
    public void setTransferredItems(List<FoodItem> items) { transferredItems.clear(); transferredItems.addAll(items); }

    @Override
    public String getRequestType() { return "Food Redistribution Request"; }

    @Override
    public int getTotalQuantity() { return requestedItems.stream().mapToInt(RequestedItem::quantity).sum(); }
}
