package com.foodrescue.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

/** Shared input validation. Every model class and service uses these checks. */
public final class Validator {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,30}");

    private Validator() { }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    public static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value;
    }

    public static int requirePositive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be greater than zero.");
        }
        return value;
    }

    public static String requireUsername(String username) {
        String u = requireText(username, "Username");
        if (!USERNAME.matcher(u).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3-30 characters: letters, digits, dot, underscore or dash.");
        }
        return u;
    }

    /** At least 8 characters with at least one letter and one digit. */
    public static void requirePassword(String password) {
        if (password == null || password.length() < 8
                || password.chars().noneMatch(Character::isLetter)
                || password.chars().noneMatch(Character::isDigit)) {
            throw new IllegalArgumentException(
                    "Password must be at least 8 characters and contain a letter and a digit.");
        }
    }

    public static LocalDate requireNotPast(LocalDate date, String field) {
        requireNonNull(date, field);
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(field + " cannot be in the past.");
        }
        return date;
    }
}
