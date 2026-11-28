package com.foodrescue;

import static org.junit.jupiter.api.Assertions.*;

import com.foodrescue.exception.InvalidStatusTransitionException;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.request.FoodRequest;
import com.foodrescue.model.request.RequestStatus;
import com.foodrescue.model.request.RequestedItem;
import com.foodrescue.model.user.User;
import com.foodrescue.util.DataSeeder;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RequestStatusTest {
    static User manager;
    static User coordinator;
    static Organization bank;

    @BeforeAll
    static void setUp() {
        Ecosystem eco = DataSeeder.seed();
        manager = eco.getUserDirectory().find("shelter.manager.a").orElseThrow();
        coordinator = eco.getUserDirectory().find("distribution.coordinator").orElseThrow();
        bank = eco.findOrganization("Central Community Food Bank").orElseThrow();
    }

    FoodRequest newRequest() { return new FoodRequest(manager, bank, List.of(new RequestedItem("Rice", 5))); }

    @Test
    void newRequestsStartAsSubmitted() {
        FoodRequest r = newRequest();
        assertEquals(RequestStatus.SUBMITTED, r.getStatus());
        assertEquals(1, r.getHistory().size());
    }

    @Test
    void cannotSkipSteps() {
        FoodRequest r = newRequest();
        assertThrows(InvalidStatusTransitionException.class, () -> r.updateStatus(RequestStatus.COMPLETED, coordinator));
        assertThrows(InvalidStatusTransitionException.class, () -> r.updateStatus(RequestStatus.IN_PROGRESS, coordinator));
        assertThrows(InvalidStatusTransitionException.class, () -> r.updateStatus(RequestStatus.ASSIGNED, coordinator));
        assertEquals(RequestStatus.SUBMITTED, r.getStatus());
    }

    @Test
    void rejectedRequestsAreFinal() {
        FoodRequest r = newRequest();
        r.updateStatus(RequestStatus.REJECTED, coordinator);
        assertNotNull(r.getResolvedAt());
        for (RequestStatus s : RequestStatus.values()) {
            assertThrows(InvalidStatusTransitionException.class, () -> r.updateStatus(s, coordinator));
        }
    }

    @Test
    void fullPathWorksAndIsRecorded() {
        FoodRequest r = newRequest();
        r.updateStatus(RequestStatus.APPROVED, coordinator);
        r.updateStatus(RequestStatus.ASSIGNED, coordinator);
        r.updateStatus(RequestStatus.IN_PROGRESS, coordinator);
        assertNull(r.getResolvedAt());
        r.updateStatus(RequestStatus.COMPLETED, coordinator);
        assertNotNull(r.getResolvedAt());
        assertEquals(5, r.getHistory().size());
        assertEquals("distribution.coordinator", r.getLastUpdatedBy().getUsername());
        assertThrows(InvalidStatusTransitionException.class, () -> r.updateStatus(RequestStatus.APPROVED, coordinator));
    }
}
