CREATE DATABASE IF NOT EXISTS hospital_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hospital_management;

CREATE TABLE IF NOT EXISTS users (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 username VARCHAR(60) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 role VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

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
 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 INDEX idx_patient_name(full_name)
);

CREATE TABLE IF NOT EXISTS doctors (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 doctor_code VARCHAR(24) NOT NULL UNIQUE,
 full_name VARCHAR(120) NOT NULL,
 specialization VARCHAR(100) NOT NULL,
 phone VARCHAR(30) NOT NULL,
 availability VARCHAR(120) NOT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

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
 CONSTRAINT uq_doctor_slot UNIQUE(doctor_id, appointment_date, appointment_time),
 INDEX idx_appointment_date(appointment_date)
);

CREATE TABLE IF NOT EXISTS medical_records (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 patient_id BIGINT NOT NULL,
 doctor_id BIGINT NOT NULL,
 visit_date DATE NOT NULL,
 diagnosis TEXT NOT NULL,
 treatment_notes TEXT,
 prescription TEXT,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_record_patient FOREIGN KEY(patient_id) REFERENCES patients(id),
 CONSTRAINT fk_record_doctor FOREIGN KEY(doctor_id) REFERENCES doctors(id)
);

-- Optional fictional demonstration rows; execute only in a non-production database.
INSERT IGNORE INTO patients(patient_code,full_name,date_of_birth,sex,phone,address,registered_on)
VALUES ('PAT-DEMO-001','Demo Patient One','1995-04-12','Other','000-000-0000','Training address only','2026-01-01');
INSERT IGNORE INTO doctors(doctor_code,full_name,specialization,phone,availability)
VALUES ('DOC-DEMO-001','Demo Doctor One','General Practice','000-000-0000','Weekdays by appointment');
