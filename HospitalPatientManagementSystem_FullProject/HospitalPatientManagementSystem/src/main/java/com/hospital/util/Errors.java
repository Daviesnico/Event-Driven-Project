package com.hospital.util;

import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

/** Turns exceptions into messages a hospital user can act on. */
public final class Errors {
    private Errors() { }

    public static Throwable unwrap(Throwable t) {
        while ((t instanceof ExecutionException || t instanceof InvocationTargetException) && t.getCause() != null) {
            t = t.getCause();
        }
        return t;
    }

    public static String friendly(Throwable error) {
        Throwable t = unwrap(error);
        if (t instanceof SQLException s) {
            String msg = s.getMessage() == null ? "" : s.getMessage().toLowerCase();
            String state = s.getSQLState() == null ? "" : s.getSQLState();
            if (msg.contains("uq_doctor_slot")) {
                return "That doctor already has an appointment at this date and time.";
            }
            if (state.startsWith("23") && (msg.contains("foreign key") || msg.contains("referential"))) {
                return "This record is linked to appointments or medical records, so it can't be deleted. "
                        + "Remove or cancel those first.";
            }
            if (state.startsWith("23") && (msg.contains("duplicate") || msg.contains("unique"))) {
                return "A record with the same unique value already exists.";
            }
            if (state.startsWith("08")) {
                return "Can't reach the database. Check that the server is running and the connection settings are correct.";
            }
            return "Database error: " + s.getMessage();
        }
        return t.getMessage() == null ? t.toString() : t.getMessage();
    }
}
