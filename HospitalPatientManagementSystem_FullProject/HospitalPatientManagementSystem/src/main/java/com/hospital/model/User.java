package com.hospital.model;

import java.time.LocalDateTime;

public record User(long id, String username, String role, LocalDateTime createdAt) {
    public static final String ADMIN = "ADMIN";
    public static final String DOCTOR = "DOCTOR";
    public static final String RECEPTIONIST = "RECEPTIONIST";

    public String roleLabel() {
        return switch (role) {
            case ADMIN -> "Administrator";
            case DOCTOR -> "Doctor";
            case RECEPTIONIST -> "Receptionist";
            default -> role;
        };
    }
}
