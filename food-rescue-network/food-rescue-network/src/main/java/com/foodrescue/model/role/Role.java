package com.foodrescue.model.role;

import com.foodrescue.model.org.EnterpriseType;
import javax.swing.JPanel;

/**
 * Base class of all 12 roles (8 operational + 4 admin).
 * After login the app calls createWorkArea(...) on the user's role to get the screen to show.
 */
public abstract class Role {

    /** How far a role reaches: the whole system, the network, one enterprise, or one organization. */
    public enum Scope { SYSTEM, NETWORK, ENTERPRISE, ORGANIZATION }

    private final String name;
    private final Scope scope;
    private final EnterpriseType enterpriseType; // null for admin roles
    private final boolean admin;

    protected Role(String name, Scope scope, EnterpriseType enterpriseType, boolean admin) {
        this.name = name;
        this.scope = scope;
        this.enterpriseType = enterpriseType;
        this.admin = admin;
    }

    public String getName() { return name; }
    public Scope getScope() { return scope; }
    /** The enterprise type this role works in, or null for admin roles. */
    public EnterpriseType getEnterpriseType() { return enterpriseType; }
    public boolean isAdmin() { return admin; }

    /** Builds the main screen for this role. Each role owner replaces the placeholder panel. */
    public abstract JPanel createWorkArea(WorkAreaContext context);

    @Override
    public boolean equals(Object o) { return o != null && o.getClass() == getClass(); }

    @Override
    public int hashCode() { return getClass().hashCode(); }

    @Override
    public String toString() { return name; }
}
