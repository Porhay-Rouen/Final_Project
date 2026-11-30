package com.foodrescue.model.food;

import com.foodrescue.model.org.Organization;
import com.foodrescue.util.Validator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Surplus food offered by a supplier. Its status is tracked by a DonationCollectionRequest. */
public class Donation {
    private final String id = UUID.randomUUID().toString();
    private final Organization supplier;
    private final List<FoodItem> items;
    private final LocalDate createdDate = LocalDate.now();

    public Donation(Organization supplier, List<FoodItem> items) {
        this.supplier = Validator.requireNonNull(supplier, "Supplier");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("A donation needs at least one food item.");
        }
        this.items = new ArrayList<>(items);
    }

    public String getId() { return id; }
    public Organization getSupplier() { return supplier; }
    public LocalDate getCreatedDate() { return createdDate; }
    public List<FoodItem> getItems() { return Collections.unmodifiableList(items); }
    public int getTotalQuantity() { return items.stream().mapToInt(FoodItem::getQuantity).sum(); }
}
