package com.foodrescue.model.org;

import com.foodrescue.model.role.Role;
import com.foodrescue.model.user.User;
import com.foodrescue.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** A group of organizations of the same kind. Abstract: the three subclasses say what they allow. */
public abstract class Enterprise {
    private final String name;
    private final EnterpriseType type;
    private final List<Organization> organizations = new ArrayList<>();
    private final List<User> admins = new ArrayList<>();

    protected Enterprise(String name, EnterpriseType type) {
        this.name = Validator.requireText(name, "Enterprise name");
        this.type = Validator.requireNonNull(type, "Enterprise type");
    }

    /** Which kinds of organization can join this enterprise. */
    public abstract Set<OrganizationType> getAllowedOrganizationTypes();

    /** The operational roles used in this enterprise. */
    public abstract List<Role> getSupportedRoles();

    public Organization addOrganization(Organization organization) {
        Validator.requireNonNull(organization, "Organization");
        if (!getAllowedOrganizationTypes().contains(organization.getType())) {
            throw new IllegalArgumentException(
                    organization.getType() + " cannot join the " + name + " enterprise.");
        }
        boolean duplicate = organizations.stream()
                .anyMatch(o -> o.getName().equalsIgnoreCase(organization.getName()));
        if (duplicate) {
            throw new IllegalArgumentException("Organization '" + organization.getName() + "' already exists.");
        }
        organization.setEnterprise(this);
        organizations.add(organization);
        return organization;
    }

    public Organization createOrganization(String orgName, OrganizationType orgType) {
        return addOrganization(new Organization(orgName, orgType));
    }

    /** Adds an enterprise administrator (a user whose role has enterprise scope). */
    public void addAdmin(User user) {
        Validator.requireNonNull(user, "User");
        if (user.getRole().getScope() != Role.Scope.ENTERPRISE) {
            throw new IllegalArgumentException(user.getRole().getName() + " is not an enterprise administrator.");
        }
        user.setEnterprise(this);
        admins.add(user);
    }

    public void removeAdmin(User user) {
        if (admins.remove(user)) user.setEnterprise(null);
    }

    public String getName() { return name; }
    public EnterpriseType getType() { return type; }
    public List<Organization> getOrganizations() { return Collections.unmodifiableList(organizations); }
    public List<User> getAdmins() { return Collections.unmodifiableList(admins); }

    @Override
    public String toString() { return name; }
}
