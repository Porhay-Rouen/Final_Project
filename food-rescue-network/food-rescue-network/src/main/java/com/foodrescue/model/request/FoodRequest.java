package com.foodrescue.model.request;

import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.user.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Shelter to Food Bank: "we need this food". The food bank fills allocatedItems when it approves. */
public class FoodRequest extends WorkRequest {
    private final List<RequestedItem> requestedItems;
    private final List<FoodItem> allocatedItems = new ArrayList<>();

    public FoodRequest(User sender, Organization foodBank, List<RequestedItem> items) {
        super(sender, sender.getOrganization(), foodBank, "Food request");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("A food request needs at least one item.");
        }
        this.requestedItems = new ArrayList<>(items);
    }

    public List<RequestedItem> getRequestedItems() { return Collections.unmodifiableList(requestedItems); }
    public List<FoodItem> getAllocatedItems() { return Collections.unmodifiableList(allocatedItems); }
    public void setAllocatedItems(List<FoodItem> items) { allocatedItems.clear(); allocatedItems.addAll(items); }
    public int getAllocatedQuantity() { return allocatedItems.stream().mapToInt(FoodItem::getQuantity).sum(); }

    @Override
    public String getRequestType() { return "Shelter Food Request"; }

    @Override
    public int getTotalQuantity() { return requestedItems.stream().mapToInt(RequestedItem::quantity).sum(); }
}
