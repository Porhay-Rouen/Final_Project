package com.foodrescue.model.org;

public enum EnterpriseType {
    FOOD_SUPPLIER("Food Supplier"),
    FOOD_BANK("Food Bank"),
    FOOD_RECIPIENT("Food Recipient");

    private final String label;

    EnterpriseType(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
