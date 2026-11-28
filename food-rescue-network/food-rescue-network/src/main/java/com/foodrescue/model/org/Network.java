package com.foodrescue.model.org;

import com.foodrescue.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The City Food Sharing Network: holds the enterprises that cooperate. */
public class Network {
    private final String name;
    private final List<Enterprise> enterprises = new ArrayList<>();

    public Network(String name) { this.name = Validator.requireText(name, "Network name"); }

    public Enterprise addEnterprise(Enterprise enterprise) {
        Validator.requireNonNull(enterprise, "Enterprise");
        boolean duplicate = enterprises.stream()
                .anyMatch(e -> e.getName().equalsIgnoreCase(enterprise.getName()));
        if (duplicate) {
            throw new IllegalArgumentException("Enterprise '" + enterprise.getName() + "' already exists.");
        }
        enterprises.add(enterprise);
        return enterprise;
    }

    public String getName() { return name; }
    public List<Enterprise> getEnterprises() { return Collections.unmodifiableList(enterprises); }

    public List<Enterprise> getEnterprises(EnterpriseType type) {
        return enterprises.stream().filter(e -> e.getType() == type).toList();
    }

    @Override
    public String toString() { return name; }
}
