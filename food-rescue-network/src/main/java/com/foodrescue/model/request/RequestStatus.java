package com.foodrescue.model.request;

/**
 * Status of a work request. Allowed path:
 * SUBMITTED -> APPROVED or REJECTED; APPROVED -> ASSIGNED or IN_PROGRESS;
 * ASSIGNED -> IN_PROGRESS; IN_PROGRESS -> COMPLETED. REJECTED and COMPLETED are final.
 */
public enum RequestStatus {
    SUBMITTED("Submitted"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String label;

    RequestStatus(String label) { this.label = label; }

    public boolean canTransitionTo(RequestStatus next) {
        return switch (this) {
            case SUBMITTED -> next == APPROVED || next == REJECTED;
            case APPROVED -> next == ASSIGNED || next == IN_PROGRESS;
            case ASSIGNED -> next == IN_PROGRESS;
            case IN_PROGRESS -> next == COMPLETED;
            case REJECTED, COMPLETED -> false;
        };
    }

    public boolean isFinal() { return this == REJECTED || this == COMPLETED; }

    @Override
    public String toString() { return label; }
}
