package com.foodrescue;

import static org.junit.jupiter.api.Assertions.*;

import com.foodrescue.model.food.Donation;
import com.foodrescue.model.food.FoodItem;
import com.foodrescue.model.org.FoodRecipientEnterprise;
import com.foodrescue.model.org.FoodSupplierEnterprise;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.org.OrganizationType;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.util.Validator;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidationTest {
    LocalDate soon = LocalDate.now().plusDays(5);

    @Test
    void foodItemRejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> new FoodItem("", 5, soon));
        assertThrows(IllegalArgumentException.class, () -> new FoodItem("Rice", 0, soon));
        assertThrows(IllegalArgumentException.class, () -> new FoodItem("Rice", -3, soon));
        assertThrows(IllegalArgumentException.class, () -> new FoodItem("Rice", 5, LocalDate.now().minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> new FoodItem("Rice", 5, null));
        assertDoesNotThrow(() -> new FoodItem("Rice", 5, LocalDate.now()));
    }

    @Test
    void usernameRules() {
        assertThrows(IllegalArgumentException.class, () -> Validator.requireUsername("ab"));
        assertThrows(IllegalArgumentException.class, () -> Validator.requireUsername("has space"));
        assertThrows(IllegalArgumentException.class, () -> Validator.requireUsername(null));
        assertEquals("good.name_1", Validator.requireUsername("good.name_1"));
    }

    @Test
    void requestedItemAndDonationNeedRealContent() {
        assertThrows(IllegalArgumentException.class, () -> new RequestedItem("Rice", 0));
        assertThrows(IllegalArgumentException.class, () -> new RequestedItem(" ", 5));
        Organization restaurant = new Organization("R", OrganizationType.RESTAURANT);
        assertThrows(IllegalArgumentException.class, () -> new Donation(restaurant, List.of()));
    }

    @Test
    void enterpriseOnlyAcceptsItsOwnOrganizationTypes() {
        FoodSupplierEnterprise suppliers = new FoodSupplierEnterprise("Suppliers");
        assertThrows(IllegalArgumentException.class,
                () -> suppliers.createOrganization("Some Shelter", OrganizationType.SHELTER));
        assertDoesNotThrow(() -> suppliers.createOrganization("Some Cafe", OrganizationType.RESTAURANT));
        assertThrows(IllegalArgumentException.class,
                () -> suppliers.createOrganization("some cafe", OrganizationType.RESTAURANT));
        FoodRecipientEnterprise recipients = new FoodRecipientEnterprise("Recipients");
        assertThrows(IllegalArgumentException.class,
                () -> recipients.createOrganization("Big Grocery", OrganizationType.GROCERY_STORE));
    }
}
