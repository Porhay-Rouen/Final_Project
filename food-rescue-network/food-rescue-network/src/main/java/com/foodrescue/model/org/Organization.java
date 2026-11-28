package com.foodrescue.model.org;

import com.foodrescue.model.delivery.Volunteer;
import com.foodrescue.model.food.Inventory;
import com.foodrescue.model.request.WorkQueue;
import com.foodrescue.model.role.Role;
import com.foodrescue.model.user.User;
import com.foodrescue.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** One participating organization, for example Community Shelter A. */
public class Organization {
    private final String id = UUID.randomUUID().toString();
    private final String name;
    private final OrganizationType type;
    private final List<User> users = new ArrayList<>();
    private final List<Volunteer> volunteers = new ArrayList<>();
    private final WorkQueue workQueue = new WorkQueue();
    private final Inventory inventory = new Inventory();
    private Enterprise enterprise;

    public Organization(String name, OrganizationType type) {
        this.name = Validator.requireText(name, "Organization name");
        this.type = Validator.requireNonNull(type, "Organization type");
    }

    /** Adds a user whose role works at organization level. The role must match this organization's enterprise. */
    public void addUser(User user) {
        Validator.requireNonNull(user, "User");
        if (enterprise == null) {
            throw new IllegalStateException("Add the organization to an enterprise before adding users.");
        }
        Role role = user.getRole();
        if (role.getScope() != Role.Scope.ORGANIZATION) {
            throw new IllegalArgumentException(role.getName() + " cannot belong to a single organization.");
        }
        if (role.getEnterpriseType() != null && role.getEnterpriseType() != enterprise.getType()) {
            throw new IllegalArgumentException(
                    role.getName() + " cannot work in a " + enterprise.getType() + " enterprise.");
        }
        user.setOrganization(this);
        users.add(user);
    }

    public void removeUser(User user) {
        if (users.remove(user)) user.setOrganization(null);
    }

    public void addVolunteer(Volunteer volunteer) { volunteers.add(Validator.requireNonNull(volunteer, "Volunteer")); }

    public List<Volunteer> getAvailableVolunteers() {
        return volunteers.stream().filter(Volunteer::isAvailable).toList();
    }

    public List<User> getUsersWithRole(Class<? extends Role> roleClass) {
        return users.stream().filter(u -> roleClass.isInstance(u.getRole())).toList();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public OrganizationType getType() { return type; }
    public Enterprise getEnterprise() { return enterprise; }
    public WorkQueue getWorkQueue() { return workQueue; }
    public Inventory getInventory() { return inventory; }
    public List<User> getUsers() { return Collections.unmodifiableList(users); }
    public List<Volunteer> getVolunteers() { return Collections.unmodifiableList(volunteers); }

    /** Called by Enterprise.addOrganization. Do not call directly. */
    void setEnterprise(Enterprise enterprise) { this.enterprise = enterprise; }

    @Override
    public String toString() { return name; }
}
