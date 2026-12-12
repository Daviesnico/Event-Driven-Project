package com.hospital.util;

import com.hospital.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates any missing tables and the first administrator account. */
public final class DatabaseInitializer {

    public static final String DEFAULT_ADMIN = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private DatabaseInitializer() { }

    public static void run() throws SQLException {
        boolean embedded = DatabaseConnection.isEmbedded();
        // H2 cannot compare or search large TEXT values the way MySQL does, so it gets VARCHAR.
        String text = embedded ? "VARCHAR(4000)" : "TEXT";
        try (Connection c = DatabaseConnection.getConnection(); Statement s = c.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS users (
                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                 username VARCHAR(60) NOT NULL UNIQUE,
                 password_hash VARCHAR(255) NOT NULL,
                 role VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS patients (
                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                 patient_code VARCHAR(24) NOT NULL UNIQUE,
                 full_name VARCHAR(120) NOT NULL,
                 date_of_birth DATE NOT NULL,
                 sex VARCHAR(20) NOT NULL,
                 phone VARCHAR(30) NOT NULL,
                 address VARCHAR(255) NOT NULL,
                 registered_on DATE NOT NULL,
                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS doctors (
                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                 doctor_code VARCHAR(24) NOT NULL UNIQUE,
                 full_name VARCHAR(120) NOT NULL,
                 specialization VARCHAR(100) NOT NULL,
                 phone VARCHAR(30) NOT NULL,
                 availability VARCHAR(120) NOT NULL,
                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS appointments (
                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                 patient_id BIGINT NOT NULL,
                 doctor_id BIGINT NOT NULL,
                 appointment_date DATE NOT NULL,
                 appointment_time TIME NOT NULL,
                 reason VARCHAR(255) NOT NULL,
                 status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                 CONSTRAINT fk_appointment_patient FOREIGN KEY(patient_id) REFERENCES patients(id),
                 CONSTRAINT fk_appointment_doctor FOREIGN KEY(doctor_id) REFERENCES doctors(id),
                 CONSTRAINT uq_doctor_slot UNIQUE(doctor_id, appointment_date, appointment_time))""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS medical_records (
                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                 patient_id BIGINT NOT NULL,
                 doctor_id BIGINT NOT NULL,
                 visit_date DATE NOT NULL,
                 diagnosis %s NOT NULL,
                 treatment_notes %s,
                 prescription %s,
                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                 CONSTRAINT fk_record_patient FOREIGN KEY(patient_id) REFERENCES patients(id),
                 CONSTRAINT fk_record_doctor FOREIGN KEY(doctor_id) REFERENCES doctors(id))""".formatted(text, text, text));
            if (embedded) {
                s.execute("CREATE INDEX IF NOT EXISTS idx_patient_name ON patients(full_name)");
                s.execute("CREATE INDEX IF NOT EXISTS idx_appointment_date ON appointments(appointment_date)");
            }
        }

        if (count("users") == 0) {
            addUser(DEFAULT_ADMIN, DEFAULT_ADMIN_PASSWORD, User.ADMIN);
            if (embedded) {
                addUser("doctor", "doctor123", User.DOCTOR);
                addUser("reception", "reception123", User.RECEPTIONIST);
            }
        }
        if (embedded && count("patients") == 0 && count("doctors") == 0) {
            DemoData.load();
        }
    }

    private static int count(String table) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            r.next();
            return r.getInt(1);
        }
    }

    private static void addUser(String username, String pw, String role) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO users(username,password_hash,role) VALUES(?,?,?)")) {
            p.setString(1, username);
            p.setString(2, PasswordHasher.hash(pw.toCharArray()));
            p.setString(3, role);
            p.executeUpdate();
        }
    }
}
