package com.foodrescue.security;

import com.foodrescue.model.org.Enterprise;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.role.Role;
import com.foodrescue.model.user.User;

/** Role-based access rules at system, network, enterprise and organization level. */
public final class AccessPolicy {
    private AccessPolicy() { }

    public static boolean canAccessEnterprise(User user, Enterprise enterprise) {
        return switch (user.getRole().getScope()) {
            case SYSTEM, NETWORK -> true;
            case ENTERPRISE, ORGANIZATION -> enterprise != null && user.getEnterprise() == enterprise;
        };
    }

    public static boolean canAccessOrganization(User user, Organization organization) {
        return switch (user.getRole().getScope()) {
            case SYSTEM, NETWORK -> true;
            case ENTERPRISE -> user.getEnterprise() != null && user.getEnterprise() == organization.getEnterprise();
            case ORGANIZATION -> user.getOrganization() == organization;
        };
    }

    /** True when the actor is an admin whose reach covers the target user. Nobody manages themselves. */
    public static boolean canManageUser(User actor, User target) {
        if (!actor.getRole().isAdmin() || actor == target) return false;
        return switch (actor.getRole().getScope()) {
            case SYSTEM -> true;
            case NETWORK -> target.getRole().getScope() != Role.Scope.SYSTEM;
            case ENTERPRISE -> target.getRole().getScope() == Role.Scope.ORGANIZATION
                    && target.getEnterprise() != null && target.getEnterprise() == actor.getEnterprise();
            case ORGANIZATION -> !target.getRole().isAdmin()
                    && target.getOrganization() != null && target.getOrganization() == actor.getOrganization();
        };
    }
}
