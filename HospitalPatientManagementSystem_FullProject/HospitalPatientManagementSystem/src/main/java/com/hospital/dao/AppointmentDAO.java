package com.hospital.dao;

import com.hospital.model.Appointment;
import com.hospital.model.DoctorWorkload;
import com.hospital.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AppointmentDAO {

    /** Date filters offered by the appointments screen. */
    public enum Range { ALL, TODAY, UPCOMING, PAST }

    private static final String SELECT = "SELECT a.id,a.patient_id,p.patient_code,p.full_name AS patient_name,"
            + "a.doctor_id,d.full_name AS doctor_name,d.specialization,a.appointment_date,a.appointment_time,a.reason,a.status "
            + "FROM appointments a JOIN patients p ON p.id=a.patient_id JOIN doctors d ON d.id=a.doctor_id";

    public List<Appointment> find(String query, String status, Range range) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE (p.full_name LIKE ? OR p.patient_code LIKE ? OR d.full_name LIKE ? OR a.reason LIKE ?)");
        List<Object> params = new ArrayList<>();
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        for (int i = 0; i < 4; i++) params.add(q);
        if (status != null) {
            sql.append(" AND a.status=?");
            params.add(status);
        }
        LocalDate today = LocalDate.now();
        switch (range) {
            case TODAY -> { sql.append(" AND a.appointment_date=?"); params.add(Date.valueOf(today)); }
            case UPCOMING -> { sql.append(" AND a.appointment_date>=?"); params.add(Date.valueOf(today)); }
            case PAST -> { sql.append(" AND a.appointment_date<?"); params.add(Date.valueOf(today)); }
            default -> { }
        }
        sql.append(range == Range.UPCOMING || range == Range.TODAY
                ? " ORDER BY a.appointment_date, a.appointment_time"
                : " ORDER BY a.appointment_date DESC, a.appointment_time DESC");
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) p.setObject(i + 1, params.get(i));
            return list(p);
        }
    }

    /** The next booked appointments from today onwards. */
    public List<Appointment> upcoming(int limit) throws SQLException {
        String sql = SELECT + " WHERE a.appointment_date>=? AND a.status='BOOKED' ORDER BY a.appointment_date, a.appointment_time LIMIT ?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setDate(1, Date.valueOf(LocalDate.now()));
            p.setInt(2, limit);
            return list(p);
        }
    }

    /**
     * Books a new appointment (id 0) or reschedules an existing one. Refuses a slot the doctor
     * or the patient already has booked. A cancelled appointment in the same doctor slot is
     * removed so the slot can be reused, because the schema keeps doctor slots unique.
     */
    public void save(Appointment a) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT id,status FROM appointments WHERE doctor_id=? AND appointment_date=? AND appointment_time=? AND id<>?")) {
                    p.setLong(1, a.doctorId());
                    p.setDate(2, Date.valueOf(a.date()));
                    p.setTime(3, Time.valueOf(a.time()));
                    p.setLong(4, a.id());
                    try (ResultSet r = p.executeQuery()) {
                        while (r.next()) {
                            if (!Appointment.CANCELLED.equals(r.getString("status"))) {
                                throw new IllegalStateException("That doctor already has an appointment at this date and time. Choose another slot.");
                            }
                            try (PreparedStatement del = c.prepareStatement("DELETE FROM appointments WHERE id=?")) {
                                del.setLong(1, r.getLong("id"));
                                del.executeUpdate();
                            }
                        }
                    }
                }
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT COUNT(*) FROM appointments WHERE patient_id=? AND appointment_date=? AND appointment_time=? AND status='BOOKED' AND id<>?")) {
                    p.setLong(1, a.patientId());
                    p.setDate(2, Date.valueOf(a.date()));
                    p.setTime(3, Time.valueOf(a.time()));
                    p.setLong(4, a.id());
                    try (ResultSet r = p.executeQuery()) {
                        r.next();
                        if (r.getInt(1) > 0) {
                            throw new IllegalStateException("This patient already has another appointment at the same time.");
                        }
                    }
                }
                String sql = a.id() == 0
                        ? "INSERT INTO appointments(patient_id,doctor_id,appointment_date,appointment_time,reason,status) VALUES(?,?,?,?,?,'BOOKED')"
                        : "UPDATE appointments SET patient_id=?,doctor_id=?,appointment_date=?,appointment_time=?,reason=?,status='BOOKED' WHERE id=?";
                try (PreparedStatement p = c.prepareStatement(sql)) {
                    p.setLong(1, a.patientId());
                    p.setLong(2, a.doctorId());
                    p.setDate(3, Date.valueOf(a.date()));
                    p.setTime(4, Time.valueOf(a.time()));
                    p.setString(5, a.reason());
                    if (a.id() != 0) p.setLong(6, a.id());
                    p.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void setStatus(long id, String status) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE appointments SET status=? WHERE id=?")) {
            p.setString(1, status);
            p.setLong(2, id);
            p.executeUpdate();
        }
    }

    public void cancel(long id) throws SQLException {
        setStatus(id, Appointment.CANCELLED);
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM appointments WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    /** Counts of appointments per status, always containing BOOKED, COMPLETED and CANCELLED. */
    public Map<String, Integer> countByStatus() throws SQLException {
        Map<String, Integer> out = new LinkedHashMap<>();
        out.put(Appointment.BOOKED, 0);
        out.put(Appointment.COMPLETED, 0);
        out.put(Appointment.CANCELLED, 0);
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT status, COUNT(*) FROM appointments GROUP BY status");
             ResultSet r = p.executeQuery()) {
            while (r.next()) out.put(r.getString(1), r.getInt(2));
        }
        return out;
    }

    /** Non-cancelled appointments for each of {@code days} days starting at {@code from}. */
    public int[] countPerDay(LocalDate from, int days) throws SQLException {
        int[] out = new int[days];
        String sql = "SELECT appointment_date, COUNT(*) FROM appointments WHERE appointment_date BETWEEN ? AND ? "
                + "AND status<>'CANCELLED' GROUP BY appointment_date";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setDate(1, Date.valueOf(from));
            p.setDate(2, Date.valueOf(from.plusDays(days - 1L)));
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    int i = (int) ChronoUnit.DAYS.between(from, r.getDate(1).toLocalDate());
                    if (i >= 0 && i < days) out[i] = r.getInt(2);
                }
            }
        }
        return out;
    }

    public int countOn(LocalDate day) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM appointments WHERE appointment_date=? AND status<>'CANCELLED'")) {
            p.setDate(1, Date.valueOf(day));
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    public List<DoctorWorkload> workload() throws SQLException {
        String sql = "SELECT d.id,d.doctor_code,d.full_name,d.specialization,COUNT(a.id) AS total,"
                + "SUM(CASE WHEN a.status='BOOKED' AND a.appointment_date>=? THEN 1 ELSE 0 END) AS upcoming,"
                + "SUM(CASE WHEN a.status='COMPLETED' THEN 1 ELSE 0 END) AS completed,"
                + "SUM(CASE WHEN a.status='CANCELLED' THEN 1 ELSE 0 END) AS cancelled "
                + "FROM doctors d LEFT JOIN appointments a ON a.doctor_id=d.id "
                + "GROUP BY d.id,d.doctor_code,d.full_name,d.specialization ORDER BY total DESC, d.full_name";
        List<DoctorWorkload> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setDate(1, Date.valueOf(LocalDate.now()));
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new DoctorWorkload(r.getLong(1), r.getString(2), r.getString(3), r.getString(4),
                            r.getInt(5), r.getInt(6), r.getInt(7), r.getInt(8)));
                }
            }
        }
        return out;
    }

    private List<Appointment> list(PreparedStatement p) throws SQLException {
        List<Appointment> rows = new ArrayList<>();
        try (ResultSet r = p.executeQuery()) {
            while (r.next()) {
                rows.add(new Appointment(r.getLong("id"), r.getLong("patient_id"), r.getString("patient_code"),
                        r.getString("patient_name"), r.getLong("doctor_id"), r.getString("doctor_name"),
                        r.getString("specialization"), r.getDate("appointment_date").toLocalDate(),
                        r.getTime("appointment_time").toLocalTime(), r.getString("reason"), r.getString("status")));
            }
        }
        return rows;
    }
}
