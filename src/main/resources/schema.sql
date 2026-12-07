-- Hospital Management System Database Schema
-- Run this to initialize the database

CREATE DATABASE IF NOT EXISTS hospital;
USE hospital;

-- Patients table
CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL CHECK (age > 0 AND age < 150),
    gender ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Doctors table
CREATE TABLE IF NOT EXISTS doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialty VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Appointments table
CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATETIME NOT NULL,
    status ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED') DEFAULT 'SCHEDULED',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    INDEX idx_appointment_date (appointment_date),
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id)
);

-- Sample data for testing
INSERT IGNORE INTO doctors (name, specialty, phone, email) VALUES
('Dr. Sarah Johnson', 'Cardiology', '555-0101', 'sarah.johnson@hospital.com'),
('Dr. Michael Chen', 'Neurology', '555-0102', 'michael.chen@hospital.com'),
('Dr. Emily Rodriguez', 'Pediatrics', '555-0103', 'emily.rodriguez@hospital.com'),
('Dr. James Wilson', 'Orthopedics', '555-0104', 'james.wilson@hospital.com'),
('Dr. Lisa Anderson', 'Dermatology', '555-0105', 'lisa.anderson@hospital.com');

INSERT IGNORE INTO patients (name, age, gender, phone, email, address) VALUES
('John Smith', 45, 'MALE', '555-1001', 'john.smith@email.com', '123 Main St, City'),
('Maria Garcia', 32, 'FEMALE', '555-1002', 'maria.garcia@email.com', '456 Oak Ave, City'),
('Robert Brown', 67, 'MALE', '555-1003', 'robert.brown@email.com', '789 Pine Rd, City'),
('Jennifer Davis', 28, 'FEMALE', '555-1004', 'jennifer.davis@email.com', '321 Elm Blvd, City'),
('William Miller', 54, 'MALE', '555-1005', 'william.miller@email.com', '654 Maple Dr, City');