package com.hospital.model;

import java.time.LocalDate;

public record MedicalRecord(long id,
                            long patientId, String patientCode, String patientName,
                            long doctorId, String doctorName,
                            LocalDate visitDate, String diagnosis, String treatmentNotes, String prescription) {
}
