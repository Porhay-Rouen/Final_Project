package com.foodrescue.model.request;

import com.foodrescue.util.Validator;

/** A line on a shelter's request: which food and how much. */
public record RequestedItem(String name, int quantity) {
    public RequestedItem {
        name = Validator.requireText(name, "Food name");
        Validator.requirePositive(quantity, "Quantity");
    }
}
