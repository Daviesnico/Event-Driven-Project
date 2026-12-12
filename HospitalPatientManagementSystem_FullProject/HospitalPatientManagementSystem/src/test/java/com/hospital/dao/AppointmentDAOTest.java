package com.hospital.dao;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.DatabaseInitializer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Runs against a throwaway embedded database. */
class AppointmentDAOTest {
    private static final AppointmentDAO appointments = new AppointmentDAO();
    private static long patientA, patientB, doctor;
    private static final LocalDate DAY = LocalDate.now().plusDays(30);

    @BeforeAll static void setUp() throws Exception {
        System.setProperty("hpms.db", "embedded");
        System.setProperty("user.home", Files.createTempDirectory("hpms-test").toString());
        DatabaseConnection.initialize();
        DatabaseInitializer.run();
        PatientDAO patients = new PatientDAO();
        patientA = patients.insert(new Patient(0, null, "Test Patient A", LocalDate.of(1990, 1, 1), "Female", "000 000 0001", "Test street", LocalDate.now()));
        patientB = patients.insert(new Patient(0, null, "Test Patient B", LocalDate.of(1991, 1, 1), "Male", "000 000 0002", "Test street", LocalDate.now()));
        new DoctorDAO().insert(new Doctor(0, null, "Dr. Test", "000 000 0003", "General Practice", "Always"));
        doctor = new DoctorDAO().findAll("Dr. Test").get(0).getId();
    }

    @Test void embeddedDatabaseIsSeededWithDemoData() throws Exception {
        assertTrue(DatabaseConnection.isEmbedded());
        assertTrue(new DashboardDAO().count("patients") >= 16);
        assertTrue(new UserDAO().authenticate("admin", "admin123".toCharArray()).isPresent());
        assertTrue(new UserDAO().authenticate("admin", "wrong".toCharArray()).isEmpty());
    }

    @Test void refusesToDoubleBookADoctor() throws Exception {
        LocalTime t = LocalTime.of(9, 0);
        appointments.save(Appointment.draft(0, patientA, doctor, DAY, t, "Check-up"));
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> appointments.save(Appointment.draft(0, patientB, doctor, DAY, t, "Other")));
        assertTrue(ex.getMessage().contains("already has an appointment"));
    }

    @Test void cancelledSlotCanBeBookedAgain() throws Exception {
        LocalTime t = LocalTime.of(10, 0);
        appointments.save(Appointment.draft(0, patientA, doctor, DAY, t, "Check-up"));
        Appointment booked = find(patientA, t);
        appointments.setStatus(booked.id(), Appointment.CANCELLED);
        appointments.save(Appointment.draft(0, patientB, doctor, DAY, t, "Follow-up"));
        assertEquals(Appointment.BOOKED, find(patientB, t).status());
    }

    @Test void reschedulingKeepsTheSameAppointment() throws Exception {
        LocalTime t = LocalTime.of(11, 0);
        appointments.save(Appointment.draft(0, patientA, doctor, DAY, t, "Check-up"));
        Appointment booked = find(patientA, t);
        appointments.save(Appointment.draft(booked.id(), patientA, doctor, DAY, LocalTime.of(11, 30), "Check-up"));
        assertNull(find(patientA, t));
        assertEquals(booked.id(), find(patientA, LocalTime.of(11, 30)).id());
    }

    @Test void deletingAPatientWithAppointmentsIsBlocked() throws Exception {
        appointments.save(Appointment.draft(0, patientA, doctor, DAY, LocalTime.of(14, 0), "Check-up"));
        Exception ex = assertThrows(Exception.class, () -> new PatientDAO().delete(patientA));
        assertTrue(com.hospital.util.Errors.friendly(ex).contains("linked"), com.hospital.util.Errors.friendly(ex));
    }

    private static Appointment find(long patientId, LocalTime time) throws Exception {
        List<Appointment> all = appointments.find("", null, AppointmentDAO.Range.UPCOMING);
        return all.stream().filter(a -> a.patientId() == patientId && a.date().equals(DAY) && a.time().equals(time))
                .findFirst().orElse(null);
    }
}
