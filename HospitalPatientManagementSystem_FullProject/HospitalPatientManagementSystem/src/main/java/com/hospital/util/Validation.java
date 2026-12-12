package com.hospital.util;

import java.time.LocalDate;

public final class Validation {
    private Validation() { }

    /** Returns an error message when the value is blank, otherwise null. */
    public static String required(String value, String label) {
        if (value == null || value.trim().isEmpty()) return label + " is required";
        return null;
    }

    public static boolean validPhone(String value) {
        return value != null && value.matches("[+0-9() .-]{7,20}");
    }

    public static boolean validDate(String value) {
        try {
            return LocalDate.parse(value) != null;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean validUsername(String value) {
        return value != null && value.matches("[A-Za-z0-9._-]{3,60}");
    }

    /** Returns an error message when the password is too weak, otherwise null. */
    public static String passwordProblem(char[] password) {
        if (password == null || password.length < 6) return "Password must be at least 6 characters";
        return null;
    }
}
