package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** An appointment row joined with the patient and doctor names used by the screens. */
public record Appointment(long id,
                          long patientId, String patientCode, String patientName,
                          long doctorId, String doctorName, String specialization,
                          LocalDate date, LocalTime time, String reason, String status) {

    public static final String BOOKED = "BOOKED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CANCELLED = "CANCELLED";

    /** Creates an unsaved appointment (id 0) from the values a user enters. */
    public static Appointment draft(long id, long patientId, long doctorId, LocalDate date, LocalTime time, String reason) {
        return new Appointment(id, patientId, null, null, doctorId, null, null, date, time, reason, BOOKED);
    }
}
