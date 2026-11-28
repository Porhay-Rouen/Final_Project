package com.foodrescue.model.org;

import com.foodrescue.model.request.WorkRequest;
import com.foodrescue.security.UserDirectory;
import com.foodrescue.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The top of everything: networks, enterprises, organizations and all users. */
public class Ecosystem {
    private final String name;
    private final List<Network> networks = new ArrayList<>();
    private final UserDirectory userDirectory = new UserDirectory();

    public Ecosystem(String name) { this.name = Validator.requireText(name, "Ecosystem name"); }

    public Network addNetwork(Network network) {
        networks.add(Validator.requireNonNull(network, "Network"));
        return network;
    }

    public List<Enterprise> getAllEnterprises() {
        return networks.stream().flatMap(n -> n.getEnterprises().stream()).toList();
    }

    public List<Organization> getAllOrganizations() {
        return getAllEnterprises().stream().flatMap(e -> e.getOrganizations().stream()).toList();
    }

    public Optional<Organization> findOrganization(String orgName) {
        return getAllOrganizations().stream().filter(o -> o.getName().equalsIgnoreCase(orgName)).findFirst();
    }

    /** Every request in the system, each one once (a request sits in two work queues). */
    public List<WorkRequest> getAllRequests() {
        Map<String, WorkRequest> byId = new LinkedHashMap<>();
        for (Organization org : getAllOrganizations()) {
            for (WorkRequest r : org.getWorkQueue().getRequests()) byId.put(r.getId(), r);
        }
        return new ArrayList<>(byId.values());
    }

    public String getName() { return name; }
    public List<Network> getNetworks() { return Collections.unmodifiableList(networks); }
    public UserDirectory getUserDirectory() { return userDirectory; }

    @Override
    public String toString() { return name; }
}
