package com.foodrescue.model.request;

import com.foodrescue.exception.InvalidStatusTransitionException;
import com.foodrescue.model.org.Organization;
import com.foodrescue.model.user.User;
import com.foodrescue.util.Validator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Common structure for every request between organizations. Status changes are checked here,
 * so an invalid change (for example SUBMITTED to COMPLETED) is always rejected.
 */
public abstract class WorkRequest {

    /** One entry of the status history. */
    public record StatusChange(RequestStatus status, LocalDateTime at, String by) { }

    private final String id = UUID.randomUUID().toString();
    private final User sender;
    private final Organization senderOrg;
    private final Organization receiverOrg;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final List<StatusChange> history = new ArrayList<>();
    private RequestStatus status = RequestStatus.SUBMITTED;
    private User lastUpdatedBy;
    private LocalDateTime resolvedAt;
    private String message;

    protected WorkRequest(User sender, Organization senderOrg, Organization receiverOrg, String message) {
        this.sender = Validator.requireNonNull(sender, "Sender");
        this.senderOrg = Validator.requireNonNull(senderOrg, "Sender organization");
        this.receiverOrg = Validator.requireNonNull(receiverOrg, "Receiver organization");
        this.message = message;
        history.add(new StatusChange(RequestStatus.SUBMITTED, createdAt, sender.getUsername()));
    }

    /** Moves the request to a new status or throws InvalidStatusTransitionException. */
    public void updateStatus(RequestStatus next, User actor) {
        Validator.requireNonNull(next, "New status");
        Validator.requireNonNull(actor, "User making the change");
        if (!status.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(
                    "A " + status + " request cannot be changed to " + next + ".");
        }
        status = next;
        lastUpdatedBy = actor;
        LocalDateTime now = LocalDateTime.now();
        history.add(new StatusChange(next, now, actor.getUsername()));
        if (next.isFinal()) resolvedAt = now;
    }

    /** Puts the request in the work queue of both organizations. */
    public void dispatch() {
        senderOrg.getWorkQueue().add(this);
        if (receiverOrg != senderOrg) receiverOrg.getWorkQueue().add(this);
    }

    public abstract String getRequestType();
    public abstract int getTotalQuantity();

    public String getId() { return id; }
    public User getSender() { return sender; }
    public Organization getSenderOrg() { return senderOrg; }
    public Organization getReceiverOrg() { return receiverOrg; }
    public RequestStatus getStatus() { return status; }
    public User getLastUpdatedBy() { return lastUpdatedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<StatusChange> getHistory() { return Collections.unmodifiableList(history); }

    @Override
    public String toString() { return getRequestType() + " [" + status + "] " + getTotalQuantity() + " units"; }
}
