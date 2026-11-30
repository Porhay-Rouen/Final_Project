package com.foodrescue.model.org;

public enum OrganizationType {
    RESTAURANT("Restaurant"),
    GROCERY_STORE("Grocery Store"),
    FOOD_BANK("Food Bank"),
    DISTRIBUTION_CENTER("Distribution Center"),
    SHELTER("Shelter");

    private final String label;

    OrganizationType(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
