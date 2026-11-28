package com.foodrescue.exception;

/** Thrown when an inventory operation is not allowed (not enough stock, bad quantity). */
public class InventoryException extends RuntimeException {
    public InventoryException(String message) {
        super(message);
    }
}
