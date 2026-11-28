package com.foodrescue.model.user;

import com.foodrescue.model.org.Enterprise;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.role.Role;
import com.foodrescue.security.PasswordUtil;
import com.foodrescue.util.Validator;
import java.util.UUID;

/**
 * A person who can log in. The password is never stored in plain text.
 * Create users through AuthService so usernames stay unique and the user is attached correctly.
 */
public class User {
    private final String id = UUID.randomUUID().toString();
    private final String username;
    private final String passwordHash;
    private String fullName;
    private final Role role;
    private Organization organization; // set for organization-level users
    private Enterprise enterprise;     // set only for enterprise administrators

    public User(String username, String fullName, String rawPassword, Role role) {
        this.username = Validator.requireUsername(username);
        this.fullName = Validator.requireText(fullName, "Full name");
        Validator.requirePassword(rawPassword);
        this.passwordHash = PasswordUtil.hash(rawPassword);
        this.role = Validator.requireNonNull(role, "Role");
    }

    public boolean checkPassword(String rawPassword) {
        return rawPassword != null && PasswordUtil.verify(rawPassword, passwordHash);
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = Validator.requireText(fullName, "Full name"); }
    public Role getRole() { return role; }
    public Organization getOrganization() { return organization; }

    /** The user's enterprise: set directly for enterprise admins, otherwise taken from the organization. */
    public Enterprise getEnterprise() {
        if (enterprise != null) return enterprise;
        return organization == null ? null : organization.getEnterprise();
    }

    /** Called by Organization.addUser. Do not call directly. */
    public void setOrganization(Organization organization) { this.organization = organization; }

    /** Called by Enterprise.addAdmin. Do not call directly. */
    public void setEnterprise(Enterprise enterprise) { this.enterprise = enterprise; }

    @Override
    public String toString() { return fullName + " (" + username + ", " + role.getName() + ")"; }
}
