package com.hospital.service;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import com.hospital.util.DatabaseUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PatientService {
    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAO();
    }

    public Patient addPatient(String name, int age, Patient.Gender gender, String phone, String email, String address) throws SQLException {
        validatePatient(name, age, gender);
        Patient patient = new Patient(name, age, gender, phone, email, address);
        patientDAO.save(patient);
        return patient;
    }

    public Optional<Patient> getPatient(int id) throws SQLException {
        return patientDAO.findById(id);
    }

    public List<Patient> getAllPatients() throws SQLException {
        return patientDAO.findAll();
    }

    public List<Patient> searchPatients(String name) throws SQLException {
        return patientDAO.findByName(name);
    }

    public boolean updatePatient(Patient patient) throws SQLException {
        validatePatient(patient.getName(), patient.getAge(), patient.getGender());
        return patientDAO.update(patient);
    }

    public boolean deletePatient(int id) throws SQLException {
        return patientDAO.deleteById(id);
    }

    private void validatePatient(String name, int age, Patient.Gender gender) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty");
        }
        if (age <= 0 || age > 150) {
            throw new IllegalArgumentException("Age must be between 1 and 150");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Gender is required");
        }
    }

    public void testConnection() {
        DatabaseUtil.testConnection();
    }
}