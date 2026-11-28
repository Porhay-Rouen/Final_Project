package com.foodrescue;

import static org.junit.jupiter.api.Assertions.*;

import com.foodrescue.exception.InventoryException;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.food.Inventory;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class InventoryTest {
    LocalDate d(int days) { return LocalDate.now().plusDays(days); }

    @Test
    void sameBatchIsMerged() {
        Inventory inv = new Inventory();
        inv.add(new FoodItem("Rice", 10, "kg", d(30)));
        inv.add(new FoodItem("rice", 5, "kg", d(30)));
        assertEquals(1, inv.getItems().size());
        assertEquals(15, inv.getQuantity("RICE"));
    }

    @Test
    void cannotRemoveMoreThanInStockAndNothingChanges() {
        Inventory inv = new Inventory();
        inv.add(new FoodItem("Rice", 10, "kg", d(30)));
        assertThrows(InventoryException.class, () -> inv.remove("Rice", 11));
        assertEquals(10, inv.getQuantity("Rice"));
        assertThrows(InventoryException.class, () -> inv.remove("Beans", 1));
        assertThrows(IllegalArgumentException.class, () -> inv.remove("Rice", 0));
        assertThrows(IllegalArgumentException.class, () -> inv.remove("Rice", -2));
    }

    @Test
    void earliestExpirationLeavesFirst() {
        Inventory inv = new Inventory();
        inv.add(new FoodItem("Bread", 10, "loaves", d(20)));
        inv.add(new FoodItem("Bread", 10, "loaves", d(3)));
        List<FoodItem> taken = inv.remove("Bread", 12);
        assertEquals(d(3), taken.get(0).getExpirationDate());
        assertEquals(10, taken.get(0).getQuantity());
        assertEquals(2, taken.get(1).getQuantity());
        assertEquals(8, inv.getQuantity("Bread"));
    }

    @Test
    void emptyBatchesDisappear() {
        Inventory inv = new Inventory();
        inv.add(new FoodItem("Soup", 4, d(9)));
        inv.remove("Soup", 4);
        assertTrue(inv.getItems().isEmpty());
        assertEquals(0, inv.getTotalQuantity());
    }
}
