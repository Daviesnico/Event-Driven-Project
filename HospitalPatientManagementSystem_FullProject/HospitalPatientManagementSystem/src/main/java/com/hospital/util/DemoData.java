package com.hospital.util;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Fictional demonstration records for the embedded database. Names, phone numbers and
 * addresses are invented; the "000" phone numbers are deliberately not real.
 */
final class DemoData {
    private DemoData() { }

    private static final String[][] DOCTORS = {
            {"Dr. Fatmata Conteh", "General Practice", "Mon – Fri, 08:00 – 16:00"},
            {"Dr. Samuel Bangura", "Cardiology", "Mon, Wed, Fri"},
            {"Dr. Grace Koroma", "Paediatrics", "Mon – Fri, 09:00 – 17:00"},
            {"Dr. Ibrahim Sesay", "Orthopaedics", "Tue, Thu"},
            {"Dr. Mariama Jalloh", "Obstetrics & Gynaecology", "Mon – Sat"},
            {"Dr. Daniel Turay", "Dermatology", "Wed, Fri"},
            {"Dr. Hawa Kanu", "Internal Medicine", "Mon – Fri, 08:00 – 14:00"},
    };

    private static final String[][] PATIENTS = {
            {"Aminata Kamara", "1990-03-14", "Female", "12 Hill Station Road"},
            {"Mohamed Sankoh", "1985-07-22", "Male", "4 Wilkinson Road"},
            {"Isatu Barrie", "2016-11-02", "Female", "27 Spur Road"},
            {"Abdul Mansaray", "1972-01-30", "Male", "9 Kissy Street"},
            {"Kadiatu Fofanah", "1998-05-18", "Female", "51 Main Motor Road"},
            {"Joseph Cole", "1964-09-09", "Male", "3 Pademba Road"},
            {"Fatima Bah", "2003-12-25", "Female", "18 Lumley Beach Road"},
            {"Alhaji Kargbo", "1958-04-11", "Male", "77 Circular Road"},
            {"Mary Williams", "1993-08-03", "Female", "6 Regent Road"},
            {"Ishmael Kallon", "2011-02-17", "Male", "40 Fort Street"},
            {"Zainab Dumbuya", "1987-10-29", "Female", "15 Aberdeen Road"},
            {"Emmanuel Johnson", "1979-06-06", "Male", "2 Siaka Stevens Street"},
            {"Hannah Kamanda", "2000-01-21", "Female", "33 Bai Bureh Road"},
            {"Osman Koroma", "1969-03-08", "Male", "21 Murray Town Road"},
            {"Christiana Macauley", "1995-07-14", "Female", "8 Congo Cross"},
            {"Sorie Tarawalie", "2019-09-30", "Male", "60 Goderich Street"},
    };

    private static final String[] REASONS = {
            "Routine check-up", "Follow-up visit", "Persistent cough", "Blood pressure review",
            "Child immunisation", "Back pain", "Skin rash", "Antenatal visit", "Fever and headache",
            "Lab results review", "Knee injury", "Diabetes review",
    };

    private static final String[][] DIAGNOSES = {
            {"Upper respiratory tract infection", "Rest, fluids, steam inhalation", "Amoxicillin 500mg three times daily for 5 days"},
            {"Essential hypertension", "Reduce salt intake, regular exercise, review in 4 weeks", "Amlodipine 5mg once daily"},
            {"Uncomplicated malaria", "Completed rapid test; advised mosquito net use", "Artemether-lumefantrine, 3-day course"},
            {"Lower back strain", "Physiotherapy exercises, avoid heavy lifting", "Ibuprofen 400mg as needed"},
            {"Atopic dermatitis", "Use fragrance-free moisturiser twice daily", "Hydrocortisone 1% cream"},
            {"Type 2 diabetes, controlled", "Diet counselling, HbA1c in 3 months", "Metformin 500mg twice daily"},
            {"Healthy child check", "Growth on track; immunisation schedule up to date", "None"},
            {"Normal pregnancy, 24 weeks", "Ultrasound normal; next visit in 4 weeks", "Folic acid and iron supplements"},
    };

    private static final LocalTime[] SLOTS = {
            LocalTime.of(8, 30), LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0), LocalTime.of(10, 30),
            LocalTime.of(11, 0), LocalTime.of(11, 30), LocalTime.of(13, 0), LocalTime.of(14, 0), LocalTime.of(15, 0),
    };

    static void load() throws SQLException {
        Random random = new Random(209);
        LocalDate today = LocalDate.now();
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            List<Long> doctorIds = new ArrayList<>();
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO doctors(doctor_code,full_name,specialization,phone,availability) VALUES(?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 0; i < DOCTORS.length; i++) {
                    p.setString(1, String.format("DOC-%04d", i + 1));
                    p.setString(2, DOCTORS[i][0]);
                    p.setString(3, DOCTORS[i][1]);
                    p.setString(4, String.format("+232 00 000 %03d", 200 + i));
                    p.setString(5, DOCTORS[i][2]);
                    p.executeUpdate();
                    doctorIds.add(key(p));
                }
            }
            List<Long> patientIds = new ArrayList<>();
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO patients(patient_code,full_name,date_of_birth,sex,phone,address,registered_on) VALUES(?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 0; i < PATIENTS.length; i++) {
                    p.setString(1, String.format("PAT-%05d", i + 1));
                    p.setString(2, PATIENTS[i][0]);
                    p.setDate(3, Date.valueOf(PATIENTS[i][1]));
                    p.setString(4, PATIENTS[i][2]);
                    p.setString(5, String.format("+232 00 000 %03d", 100 + i));
                    p.setString(6, PATIENTS[i][3] + ", Freetown");
                    p.setDate(7, Date.valueOf(today.minusDays(60 - i * 3L)));
                    p.executeUpdate();
                    patientIds.add(key(p));
                }
            }

            Set<String> takenSlots = new HashSet<>();
            try (PreparedStatement appt = c.prepareStatement(
                    "INSERT INTO appointments(patient_id,doctor_id,appointment_date,appointment_time,reason,status) VALUES(?,?,?,?,?,?)");
                 PreparedStatement record = c.prepareStatement(
                         "INSERT INTO medical_records(patient_id,doctor_id,visit_date,diagnosis,treatment_notes,prescription) VALUES(?,?,?,?,?,?)")) {
                for (int offset = -14; offset <= 7; offset++) {
                    LocalDate day = today.plusDays(offset);
                    int perDay = offset == 0 ? 5 : 1 + random.nextInt(offset < 0 ? 4 : 3);
                    for (int n = 0; n < perDay; n++) {
                        long doctor = doctorIds.get(random.nextInt(doctorIds.size()));
                        long patient = patientIds.get(random.nextInt(patientIds.size()));
                        LocalTime time = SLOTS[random.nextInt(SLOTS.length)];
                        if (!takenSlots.add(doctor + "|" + day + "|" + time)) continue;
                        String status;
                        if (offset < 0) status = random.nextInt(8) == 0 ? "CANCELLED" : "COMPLETED";
                        else status = random.nextInt(10) == 0 ? "CANCELLED" : "BOOKED";
                        appt.setLong(1, patient);
                        appt.setLong(2, doctor);
                        appt.setDate(3, Date.valueOf(day));
                        appt.setTime(4, Time.valueOf(time));
                        appt.setString(5, REASONS[random.nextInt(REASONS.length)]);
                        appt.setString(6, status);
                        appt.executeUpdate();
                        if (status.equals("COMPLETED") && random.nextInt(10) < 7) {
                            String[] dx = DIAGNOSES[random.nextInt(DIAGNOSES.length)];
                            record.setLong(1, patient);
                            record.setLong(2, doctor);
                            record.setDate(3, Date.valueOf(day));
                            record.setString(4, dx[0]);
                            record.setString(5, dx[1]);
                            record.setString(6, dx[2]);
                            record.executeUpdate();
                        }
                    }
                }
            }
            c.commit();
        }
    }

    private static long key(PreparedStatement p) throws SQLException {
        try (ResultSet keys = p.getGeneratedKeys()) {
            keys.next();
            return keys.getLong(1);
        }
    }
}
