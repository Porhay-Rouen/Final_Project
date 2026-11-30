package com.foodrescue.exception;

/** Thrown when a request is moved to a status that is not allowed from its current status. */
public class InvalidStatusTransitionException extends IllegalStateException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
