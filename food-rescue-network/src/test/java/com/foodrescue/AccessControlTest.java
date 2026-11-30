package com.foodrescue;

import static org.junit.jupiter.api.Assertions.*;

import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.role.ShelterManagerRole;
import com.foodrescue.model.user.User;
import com.foodrescue.security.AccessPolicy;
import com.foodrescue.security.AuthService;
import com.foodrescue.util.DataSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccessControlTest {
    Ecosystem eco;
    AuthService auth;

    @BeforeEach
    void setUp() {
        eco = DataSeeder.seed();
        auth = new AuthService(eco);
    }

    User u(String name) { return eco.getUserDirectory().find(name).orElseThrow(); }
    Organization org(String name) { return eco.findOrganization(name).orElseThrow(); }

    @Test
    void organizationUsersOnlyAccessTheirOwnOrganizationAndEnterprise() {
        User manager = u("shelter.manager.a");
        assertTrue(AccessPolicy.canAccessOrganization(manager, org("Community Shelter A")));
        assertFalse(AccessPolicy.canAccessOrganization(manager, org("Community Shelter B")));
        assertFalse(AccessPolicy.canAccessOrganization(manager, org("Central Community Food Bank")));
        assertTrue(AccessPolicy.canAccessEnterprise(manager, org("Community Shelter A").getEnterprise()));
        assertFalse(AccessPolicy.canAccessEnterprise(manager, org("Central Community Food Bank").getEnterprise()));
    }

    @Test
    void enterpriseAdminSeesOnlyOwnEnterprise() {
        User admin = u("bankadmin");
        assertTrue(AccessPolicy.canAccessOrganization(admin, org("Central Community Food Bank")));
        assertTrue(AccessPolicy.canAccessOrganization(admin, org("Community Food Distribution Center")));
        assertFalse(AccessPolicy.canAccessOrganization(admin, org("Community Shelter A")));
    }

    @Test
    void systemAndNetworkAdminsSeeEverything() {
        for (String name : new String[] {"sysadmin", "netadmin"}) {
            for (Organization o : eco.getAllOrganizations()) {
                assertTrue(AccessPolicy.canAccessOrganization(u(name), o));
            }
        }
    }

    @Test
    void adminsCanOnlyManageUsersInsideTheirReach() {
        assertTrue(AccessPolicy.canManageUser(u("sysadmin"), u("netadmin")));
        assertFalse(AccessPolicy.canManageUser(u("netadmin"), u("sysadmin")));
        assertTrue(AccessPolicy.canManageUser(u("recipientadmin"), u("shelter.manager.b")));
        assertFalse(AccessPolicy.canManageUser(u("recipientadmin"), u("donation.coordinator")));
        assertTrue(AccessPolicy.canManageUser(u("orgadmin.shelter_a"), u("shelter.intake.a")));
        assertFalse(AccessPolicy.canManageUser(u("orgadmin.shelter_a"), u("shelter.intake.b")));
        assertFalse(AccessPolicy.canManageUser(u("orgadmin.shelter_a"), u("orgadmin.shelter_a")));
    }

    @Test
    void operationalUsersCannotManageAnyone() {
        assertFalse(AccessPolicy.canManageUser(u("shelter.manager.a"), u("shelter.intake.a")));
    }

    @Test
    void deleteUserFollowsTheSameRules() {
        assertThrows(SecurityException.class, () -> auth.deleteUser(u("shelter.manager.a"), u("shelter.intake.a")));
        User target = u("shelter.intake.a");
        auth.deleteUser(u("orgadmin.shelter_a"), target);
        assertTrue(eco.getUserDirectory().find("shelter.intake.a").isEmpty());
        assertFalse(org("Community Shelter A").getUsers().contains(target));
    }

    @Test
    void roleMustMatchTheEnterprise() {
        // a Shelter Manager cannot be added to a food bank
        assertThrows(IllegalArgumentException.class, () -> auth.registerOrgUser(
                "wrong.place", "Wrong Place", "Password123", new ShelterManagerRole(), org("Central Community Food Bank")));
    }
}
