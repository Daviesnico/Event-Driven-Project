package com.hospital.util;

import com.hospital.model.User;

/** The signed-in user and what their role allows. */
public final class Session {
    private static User current;

    private Session() { }

    public static void login(User user) { current = user; }
    public static void logout() { current = null; }
    public static User user() { return current; }

    public static boolean isAdmin() { return current != null && User.ADMIN.equals(current.role()); }
    public static boolean isReceptionist() { return current != null && User.RECEPTIONIST.equals(current.role()); }

    /** Deleting patients, doctors and appointments is limited to administrators. */
    public static boolean canDelete() { return isAdmin(); }

    /** Receptionists handle registration and bookings but do not see clinical notes. */
    public static boolean canViewRecords() { return current != null && !isReceptionist(); }
}
