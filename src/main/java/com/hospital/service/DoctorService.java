package com.hospital.service;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;
import com.hospital.util.DatabaseUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DoctorService {
    private final DoctorDAO doctorDAO;

    public DoctorService() {
        this.doctorDAO = new DoctorDAO();
    }

    public Doctor addDoctor(String name, String specialty, String phone, String email) throws SQLException {
        validateDoctor(name, specialty);
        Doctor doctor = new Doctor(name, specialty, phone, email);
        doctorDAO.save(doctor);
        return doctor;
    }

    public Optional<Doctor> getDoctor(int id) throws SQLException {
        return doctorDAO.findById(id);
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        return doctorDAO.findAll();
    }

    public List<Doctor> getAvailableDoctors() throws SQLException {
        return doctorDAO.findAvailable();
    }

    public List<Doctor> searchBySpecialty(String specialty) throws SQLException {
        return doctorDAO.findBySpecialty(specialty);
    }

    public boolean updateDoctor(Doctor doctor) throws SQLException {
        validateDoctor(doctor.getName(), doctor.getSpecialty());
        return doctorDAO.update(doctor);
    }

    public boolean deleteDoctor(int id) throws SQLException {
        return doctorDAO.deleteById(id);
    }

    private void validateDoctor(String name, String specialty) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be empty");
        }
        if (specialty == null || specialty.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialty cannot be empty");
        }
    }

    public void testConnection() {
        DatabaseUtil.testConnection();
    }
}