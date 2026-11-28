package com.foodrescue.security;

import com.foodrescue.exception.AuthenticationException;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Enterprise;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.role.Role;
import com.foodrescue.model.user.Session;
import com.foodrescue.model.user.User;
import com.foodrescue.util.Validator;
import java.util.Optional;

/** Creating users, login and logout. Always create users here so usernames stay unique. */
public class AuthService {
    private final Ecosystem ecosystem;

    public AuthService(Ecosystem ecosystem) { this.ecosystem = Validator.requireNonNull(ecosystem, "Ecosystem"); }

    /** Creates a user for any role. organization/enterprise must match the role's scope (see Role.Scope). */
    public User registerUser(String username, String fullName, String rawPassword, Role role,
                             Organization organization, Enterprise enterprise) {
        Validator.requireNonNull(role, "Role");
        UserDirectory directory = ecosystem.getUserDirectory();
        Validator.requireUsername(username);
        if (directory.exists(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }
        switch (role.getScope()) {
            case ORGANIZATION -> Validator.requireNonNull(organization, "Organization");
            case ENTERPRISE -> Validator.requireNonNull(enterprise, "Enterprise");
            default -> {
                if (organization != null || enterprise != null) {
                    throw new IllegalArgumentException(role.getName() + " is not tied to an organization or enterprise.");
                }
            }
        }
        User user = new User(username, fullName, rawPassword, role);
        switch (role.getScope()) {
            case ORGANIZATION -> organization.addUser(user);
            case ENTERPRISE -> enterprise.addAdmin(user);
            default -> { }
        }
        directory.register(user);
        return user;
    }

    /** Operational roles and organization administrators. */
    public User registerOrgUser(String username, String fullName, String rawPassword, Role role, Organization org) {
        return registerUser(username, fullName, rawPassword, role, org, null);
    }

    public User registerEnterpriseAdmin(String username, String fullName, String rawPassword, Role role, Enterprise enterprise) {
        return registerUser(username, fullName, rawPassword, role, null, enterprise);
    }

    /** System and network administrators. */
    public User registerGlobalAdmin(String username, String fullName, String rawPassword, Role role) {
        return registerUser(username, fullName, rawPassword, role, null, null);
    }

    public Session login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        Optional<User> found = ecosystem.getUserDirectory().find(username.trim());
        if (found.isEmpty() || !found.get().checkPassword(password)) {
            throw new AuthenticationException("Invalid username or password.");
        }
        return new Session(found.get());
    }

    public void logout(Session session) {
        if (session != null) session.end();
    }

    /** Removes a user. Only an administrator whose reach covers the user may do this. */
    public void deleteUser(User actor, User target) {
        if (!AccessPolicy.canManageUser(actor, target)) {
            throw new SecurityException(actor.getRole().getName() + " is not allowed to delete " + target.getUsername() + ".");
        }
        if (target.getOrganization() != null) target.getOrganization().removeUser(target);
        if (target.getEnterprise() != null) target.getEnterprise().removeAdmin(target);
        ecosystem.getUserDirectory().remove(target);
    }
}
