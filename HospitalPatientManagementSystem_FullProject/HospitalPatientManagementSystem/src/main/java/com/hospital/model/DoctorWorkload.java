package com.hospital.model;

public record DoctorWorkload(long doctorId, String doctorCode, String doctorName, String specialization,
                             int total, int upcoming, int completed, int cancelled) {
}
