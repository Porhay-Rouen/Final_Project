package com.foodrescue.model.food;

import com.foodrescue.util.Validator;
import java.time.LocalDate;
import java.util.UUID;

/** One batch of food: a name, a quantity and an expiration date. */
public class FoodItem {
    private final String id = UUID.randomUUID().toString();
    private final String name;
    private final String unit;
    private final LocalDate expirationDate;
    private int quantity;

    public FoodItem(String name, int quantity, String unit, LocalDate expirationDate) {
        this.name = Validator.requireText(name, "Food name");
        this.quantity = Validator.requirePositive(quantity, "Quantity");
        this.unit = Validator.requireText(unit, "Unit");
        this.expirationDate = Validator.requireNotPast(expirationDate, "Expiration date");
    }

    public FoodItem(String name, int quantity, LocalDate expirationDate) {
        this(name, quantity, "units", expirationDate);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getUnit() { return unit; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpirationDate() { return expirationDate; }

    public boolean isExpired() { return expirationDate.isBefore(LocalDate.now()); }

    /** A copy of this batch with another quantity. Used when part of a batch moves elsewhere. */
    public FoodItem copyWithQuantity(int newQuantity) {
        return new FoodItem(name, newQuantity, unit, expirationDate);
    }

    /** Only Inventory changes quantities. */
    void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public String toString() { return name + " x" + quantity + " " + unit + " (exp " + expirationDate + ")"; }
}
