package com.hospital.dao;

import com.hospital.model.MedicalRecord;
import com.hospital.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDAO {
    private static final String SELECT = "SELECT r.id,r.patient_id,p.patient_code,p.full_name AS patient_name,"
            + "r.doctor_id,d.full_name AS doctor_name,r.visit_date,r.diagnosis,r.treatment_notes,r.prescription "
            + "FROM medical_records r JOIN patients p ON p.id=r.patient_id JOIN doctors d ON d.id=r.doctor_id";

    public List<MedicalRecord> find(String query) throws SQLException {
        String sql = SELECT + " WHERE p.full_name LIKE ? OR p.patient_code LIKE ? OR d.full_name LIKE ? OR r.diagnosis LIKE ?"
                + " ORDER BY r.visit_date DESC, r.id DESC";
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        List<MedicalRecord> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) p.setString(i, q);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new MedicalRecord(r.getLong("id"), r.getLong("patient_id"), r.getString("patient_code"),
                            r.getString("patient_name"), r.getLong("doctor_id"), r.getString("doctor_name"),
                            r.getDate("visit_date").toLocalDate(), r.getString("diagnosis"),
                            r.getString("treatment_notes"), r.getString("prescription")));
                }
            }
        }
        return out;
    }

    public void save(MedicalRecord m) throws SQLException {
        String sql = m.id() == 0
                ? "INSERT INTO medical_records(patient_id,doctor_id,visit_date,diagnosis,treatment_notes,prescription) VALUES(?,?,?,?,?,?)"
                : "UPDATE medical_records SET patient_id=?,doctor_id=?,visit_date=?,diagnosis=?,treatment_notes=?,prescription=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, m.patientId());
            p.setLong(2, m.doctorId());
            p.setDate(3, Date.valueOf(m.visitDate()));
            p.setString(4, m.diagnosis());
            p.setString(5, m.treatmentNotes());
            p.setString(6, m.prescription());
            if (m.id() != 0) p.setLong(7, m.id());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM medical_records WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }
}
