package com.hospital.dao;

import com.hospital.model.Doctor;
import com.hospital.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    public List<Doctor> findAll(String query) throws SQLException {
        String sql = "SELECT id,doctor_code,full_name,specialization,phone,availability FROM doctors "
                + "WHERE doctor_code LIKE ? OR full_name LIKE ? OR specialization LIKE ? ORDER BY full_name";
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        List<Doctor> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, q);
            p.setString(2, q);
            p.setString(3, q);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new Doctor(r.getLong("id"), r.getString("doctor_code"), r.getString("full_name"),
                            r.getString("phone"), r.getString("specialization"), r.getString("availability")));
                }
            }
        }
        return out;
    }

    public void insert(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctors(doctor_code,full_name,specialization,phone,availability) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            String code = d.getCode() == null || d.getCode().isBlank() ? Codes.next(c, "doctors", "doctor_code", "DOC-%04d") : d.getCode();
            p.setString(1, code);
            p.setString(2, d.getFullName());
            p.setString(3, d.getSpecialization());
            p.setString(4, d.getPhone());
            p.setString(5, d.getAvailability());
            p.executeUpdate();
        }
    }

    public void update(Doctor d) throws SQLException {
        String sql = "UPDATE doctors SET full_name=?,specialization=?,phone=?,availability=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, d.getFullName());
            p.setString(2, d.getSpecialization());
            p.setString(3, d.getPhone());
            p.setString(4, d.getAvailability());
            p.setLong(5, d.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM doctors WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }
}
