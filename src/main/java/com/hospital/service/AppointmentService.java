package com.hospital.service;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;
import com.hospital.util.DatabaseUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AppointmentService {
    private final AppointmentDAO appointmentDAO;

    public AppointmentService() {
        this.appointmentDAO = new AppointmentDAO();
    }

    public Appointment bookAppointment(int patientId, int doctorId, LocalDateTime appointmentDate, String notes) throws SQLException {
        validateAppointment(patientId, doctorId, appointmentDate);
        Appointment appointment = new Appointment(patientId, doctorId, appointmentDate, notes);
        appointmentDAO.save(appointment);
        return appointment;
    }

    public Optional<Appointment> getAppointment(int id) throws SQLException {
        return appointmentDAO.findById(id);
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        return appointmentDAO.findAll();
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) throws SQLException {
        return appointmentDAO.findByPatient(patientId);
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId) throws SQLException {
        return appointmentDAO.findByDoctor(doctorId);
    }

    public List<Appointment> getAppointmentsByDateRange(LocalDateTime start, LocalDateTime end) throws SQLException {
        return appointmentDAO.findByDateRange(start, end);
    }

    public boolean updateAppointment(Appointment appointment) throws SQLException {
        validateAppointment(appointment.getPatientId(), appointment.getDoctorId(), appointment.getAppointmentDate());
        return appointmentDAO.update(appointment);
    }

    public boolean cancelAppointment(int id) throws SQLException {
        Optional<Appointment> appointmentOpt = appointmentDAO.findById(id);
        if (appointmentOpt.isEmpty()) {
            return false;
        }
        Appointment appointment = appointmentOpt.get();
        appointment.setStatus(Appointment.Status.CANCELLED);
        return appointmentDAO.update(appointment);
    }

    public boolean completeAppointment(int id) throws SQLException {
        Optional<Appointment> appointmentOpt = appointmentDAO.findById(id);
        if (appointmentOpt.isEmpty()) {
            return false;
        }
        Appointment appointment = appointmentOpt.get();
        appointment.setStatus(Appointment.Status.COMPLETED);
        return appointmentDAO.update(appointment);
    }

    public boolean deleteAppointment(int id) throws SQLException {
        return appointmentDAO.deleteById(id);
    }

    public boolean isDoctorAvailable(int doctorId, LocalDateTime appointmentDate) throws SQLException {
        return !appointmentDAO.isDoctorBooked(doctorId, appointmentDate);
    }

    private void validateAppointment(int patientId, int doctorId, LocalDateTime appointmentDate) {
        if (patientId <= 0) {
            throw new IllegalArgumentException("Valid patient ID is required");
        }
        if (doctorId <= 0) {
            throw new IllegalArgumentException("Valid doctor ID is required");
        }
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment date is required");
        }
        if (appointmentDate.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment date cannot be in the past");
        }
    }

    public void testConnection() {
        DatabaseUtil.testConnection();
    }
}