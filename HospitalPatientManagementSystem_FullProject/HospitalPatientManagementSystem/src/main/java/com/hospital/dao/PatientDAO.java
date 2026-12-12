package com.hospital.dao;

import com.hospital.model.Patient;
import com.hospital.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    private static final String SELECT =
            "SELECT id,patient_code,full_name,date_of_birth,sex,phone,address,registered_on FROM patients";

    public List<Patient> findAll(String query) throws SQLException {
        String sql = SELECT + " WHERE patient_code LIKE ? OR full_name LIKE ? OR phone LIKE ? ORDER BY id DESC";
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, q);
            p.setString(2, q);
            p.setString(3, q);
            return list(p);
        }
    }

    public List<Patient> recent(int limit) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(SELECT + " ORDER BY registered_on DESC, id DESC LIMIT ?")) {
            p.setInt(1, limit);
            return list(p);
        }
    }

    /** Inserts the patient, giving it the next free PAT-number, and returns the new id. */
    public long insert(Patient x) throws SQLException {
        String sql = "INSERT INTO patients(patient_code,full_name,date_of_birth,sex,phone,address,registered_on) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            String code = x.getCode() == null || x.getCode().isBlank() ? Codes.next(c, "patients", "patient_code", "PAT-%05d") : x.getCode();
            p.setString(1, code);
            p.setString(2, x.getFullName());
            p.setDate(3, java.sql.Date.valueOf(x.getDateOfBirth()));
            p.setString(4, x.getSex());
            p.setString(5, x.getPhone());
            p.setString(6, x.getAddress());
            p.setDate(7, java.sql.Date.valueOf(x.getRegisteredOn()));
            p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0;
            }
        }
    }

    public void update(Patient x) throws SQLException {
        String sql = "UPDATE patients SET full_name=?,date_of_birth=?,sex=?,phone=?,address=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, x.getFullName());
            p.setDate(2, java.sql.Date.valueOf(x.getDateOfBirth()));
            p.setString(3, x.getSex());
            p.setString(4, x.getPhone());
            p.setString(5, x.getAddress());
            p.setLong(6, x.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM patients WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private List<Patient> list(PreparedStatement p) throws SQLException {
        List<Patient> rows = new ArrayList<>();
        try (ResultSet r = p.executeQuery()) {
            while (r.next()) {
                rows.add(new Patient(r.getLong("id"), r.getString("patient_code"), r.getString("full_name"),
                        r.getDate("date_of_birth").toLocalDate(), r.getString("sex"), r.getString("phone"),
                        r.getString("address"), r.getDate("registered_on").toLocalDate()));
            }
        }
        return rows;
    }
}
