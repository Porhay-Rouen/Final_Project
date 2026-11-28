package com.foodrescue.model.request;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The requests an organization has sent or received. */
public class WorkQueue {
    private final List<WorkRequest> requests = new ArrayList<>();

    public void add(WorkRequest request) {
        if (!requests.contains(request)) requests.add(request);
    }

    public List<WorkRequest> getRequests() { return Collections.unmodifiableList(requests); }

    public List<WorkRequest> getByStatus(RequestStatus status) {
        return requests.stream().filter(r -> r.getStatus() == status).toList();
    }

    /** All requests of one kind, for example getByType(FoodRequest.class). */
    public <T extends WorkRequest> List<T> getByType(Class<T> type) {
        return requests.stream().filter(type::isInstance).map(type::cast).toList();
    }
}
