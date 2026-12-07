package com.hospital.dao;

import com.hospital.model.Appointment;
import com.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentDAO {
    private static final String INSERT_SQL = """
        INSERT INTO appointments (patient_id, doctor_id, appointment_date, status, notes)
        VALUES (?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE appointments SET patient_id=?, doctor_id=?, appointment_date=?, status=?, notes=?
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM appointments WHERE id=?";
    private static final String FIND_BY_ID_SQL = """
        SELECT a.*, p.name as patient_name, d.name as doctor_name, d.specialty as doctor_specialty
        FROM appointments a
        JOIN patients p ON a.patient_id = p.id
        JOIN doctors d ON a.doctor_id = d.id
        WHERE a.id=?
        """;

    private static final String FIND_ALL_SQL = """
        SELECT a.*, p.name as patient_name, d.name as doctor_name, d.specialty as doctor_specialty
        FROM appointments a
        JOIN patients p ON a.patient_id = p.id
        JOIN doctors d ON a.doctor_id = d.id
        ORDER BY a.appointment_date DESC
        """;

    private static final String FIND_BY_PATIENT_SQL = """
        SELECT a.*, p.name as patient_name, d.name as doctor_name, d.specialty as doctor_specialty
        FROM appointments a
        JOIN patients p ON a.patient_id = p.id
        JOIN doctors d ON a.doctor_id = d.id
        WHERE a.patient_id=?
        ORDER BY a.appointment_date DESC
        """;

    private static final String FIND_BY_DOCTOR_SQL = """
        SELECT a.*, p.name as patient_name, d.name as doctor_name, d.specialty as doctor_specialty
        FROM appointments a
        JOIN patients p ON a.patient_id = p.id
        JOIN doctors d ON a.doctor_id = d.id
        WHERE a.doctor_id=?
        ORDER BY a.appointment_date DESC
        """;

    private static final String FIND_BY_DATE_RANGE_SQL = """
        SELECT a.*, p.name as patient_name, d.name as doctor_name, d.specialty as doctor_specialty
        FROM appointments a
        JOIN patients p ON a.patient_id = p.id
        JOIN doctors d ON a.doctor_id = d.id
        WHERE a.appointment_date BETWEEN ? AND ?
        ORDER BY a.appointment_date
        """;

    private static final String CHECK_DOCTOR_AVAILABILITY_SQL = """
        SELECT COUNT(*) FROM appointments
        WHERE doctor_id = ? AND appointment_date = ? AND status != 'CANCELLED'
        """;

    public int save(Appointment appointment) throws SQLException {
        // Check doctor availability before booking
        if (isDoctorBooked(appointment.getDoctorId(), appointment.getAppointmentDate())) {
            throw new SQLException("Doctor is not available at the selected time.");
        }

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, appointment.getPatientId());
            stmt.setInt(2, appointment.getDoctorId());
            stmt.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentDate()));
            stmt.setString(4, appointment.getStatus().name());
            stmt.setString(5, appointment.getNotes());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating appointment failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    appointment.setId(generatedKeys.getInt(1));
                    return appointment.getId();
                } else {
                    throw new SQLException("Creating appointment failed, no ID obtained.");
                }
            }
        }
    }

    public boolean update(Appointment appointment) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setInt(1, appointment.getPatientId());
            stmt.setInt(2, appointment.getDoctorId());
            stmt.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentDate()));
            stmt.setString(4, appointment.getStatus().name());
            stmt.setString(5, appointment.getNotes());
            stmt.setInt(6, appointment.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public Optional<Appointment> findById(int id) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToAppointment(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Appointment> findAll() throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                appointments.add(mapRowToAppointment(rs));
            }
        }
        return appointments;
    }

    public List<Appointment> findByPatient(int patientId) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_PATIENT_SQL)) {

            stmt.setInt(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapRowToAppointment(rs));
                }
            }
        }
        return appointments;
    }

    public List<Appointment> findByDoctor(int doctorId) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_DOCTOR_SQL)) {

            stmt.setInt(1, doctorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapRowToAppointment(rs));
                }
            }
        }
        return appointments;
    }

    public List<Appointment> findByDateRange(LocalDateTime start, LocalDateTime end) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_DATE_RANGE_SQL)) {

            stmt.setTimestamp(1, Timestamp.valueOf(start));
            stmt.setTimestamp(2, Timestamp.valueOf(end));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapRowToAppointment(rs));
                }
            }
        }
        return appointments;
    }

    public boolean isDoctorBooked(int doctorId, LocalDateTime appointmentDate) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CHECK_DOCTOR_AVAILABILITY_SQL)) {

            stmt.setInt(1, doctorId);
            stmt.setTimestamp(2, Timestamp.valueOf(appointmentDate));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Appointment mapRowToAppointment(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setId(rs.getInt("id"));
        appointment.setPatientId(rs.getInt("patient_id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setAppointmentDate(rs.getTimestamp("appointment_date").toLocalDateTime());
        appointment.setStatus(Appointment.Status.valueOf(rs.getString("status")));
        appointment.setNotes(rs.getString("notes"));
        appointment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        appointment.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

        // Joined fields
        appointment.setPatientName(rs.getString("patient_name"));
        appointment.setDoctorName(rs.getString("doctor_name"));
        appointment.setDoctorSpecialty(rs.getString("doctor_specialty"));

        return appointment;
    }
}