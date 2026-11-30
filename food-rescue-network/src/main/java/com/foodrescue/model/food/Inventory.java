package com.foodrescue.model.food;

import com.foodrescue.exception.InventoryException;
import com.foodrescue.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/** Stock held by one organization. Removing food always takes the earliest expiration date first. */
public class Inventory {
    private final List<FoodItem> items = new ArrayList<>();

    /** Adds a batch. A batch with the same name, unit and expiration date is merged into the existing one. */
    public void add(FoodItem item) {
        Validator.requireNonNull(item, "Food item");
        for (FoodItem existing : items) {
            if (existing.getName().equalsIgnoreCase(item.getName())
                    && existing.getUnit().equalsIgnoreCase(item.getUnit())
                    && existing.getExpirationDate().equals(item.getExpirationDate())) {
                existing.setQuantity(existing.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public void addAll(List<FoodItem> batches) {
        batches.forEach(this::add);
    }

    /** Quantity of one food that is not expired. */
    public int getQuantity(String name) {
        return items.stream()
                .filter(i -> i.getName().equalsIgnoreCase(name) && !i.isExpired())
                .mapToInt(FoodItem::getQuantity).sum();
    }

    public boolean hasStock(String name, int quantity) {
        return quantity > 0 && getQuantity(name) >= quantity;
    }

    /**
     * Removes the quantity (earliest expiration first) and returns the batches that were taken.
     * Nothing is removed when the stock is not enough.
     */
    public List<FoodItem> remove(String name, int quantity) {
        Validator.requirePositive(quantity, "Quantity");
        if (!hasStock(name, quantity)) {
            throw new InventoryException("Not enough " + name + " in stock (requested " + quantity
                    + ", available " + getQuantity(name) + ").");
        }
        List<FoodItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparing(FoodItem::getExpirationDate));
        List<FoodItem> taken = new ArrayList<>();
        int remaining = quantity;
        for (FoodItem batch : sorted) {
            if (remaining == 0) break;
            if (!batch.getName().equalsIgnoreCase(name) || batch.isExpired()) continue;
            int take = Math.min(remaining, batch.getQuantity());
            taken.add(batch.copyWithQuantity(take));
            batch.setQuantity(batch.getQuantity() - take);
            remaining -= take;
        }
        items.removeIf(i -> i.getQuantity() == 0);
        return taken;
    }

    /** Throws away expired batches and returns them. */
    public List<FoodItem> removeExpired() {
        List<FoodItem> expired = new ArrayList<>();
        for (Iterator<FoodItem> it = items.iterator(); it.hasNext(); ) {
            FoodItem item = it.next();
            if (item.isExpired()) {
                expired.add(item);
                it.remove();
            }
        }
        return expired;
    }

    public int getTotalQuantity() {
        return items.stream().mapToInt(FoodItem::getQuantity).sum();
    }

    public List<FoodItem> getItems() { return Collections.unmodifiableList(items); }
}
