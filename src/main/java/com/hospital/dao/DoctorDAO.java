package com.hospital.dao;

import com.hospital.model.Doctor;
import com.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorDAO {
    private static final String INSERT_SQL = """
        INSERT INTO doctors (name, specialty, phone, email, available)
        VALUES (?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_SQL = """
        UPDATE doctors SET name=?, specialty=?, phone=?, email=?, available=?
        WHERE id=?
        """;

    private static final String DELETE_SQL = "DELETE FROM doctors WHERE id=?";
    private static final String FIND_BY_ID_SQL = "SELECT * FROM doctors WHERE id=?";
    private static final String FIND_ALL_SQL = "SELECT * FROM doctors ORDER BY name";
    private static final String FIND_BY_SPECIALTY_SQL = "SELECT * FROM doctors WHERE specialty LIKE ? ORDER BY name";
    private static final String FIND_AVAILABLE_SQL = "SELECT * FROM doctors WHERE available = TRUE ORDER BY name";

    public int save(Doctor doctor) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, doctor.getName());
            stmt.setString(2, doctor.getSpecialty());
            stmt.setString(3, doctor.getPhone());
            stmt.setString(4, doctor.getEmail());
            stmt.setBoolean(5, doctor.isAvailable());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating doctor failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    doctor.setId(generatedKeys.getInt(1));
                    return doctor.getId();
                } else {
                    throw new SQLException("Creating doctor failed, no ID obtained.");
                }
            }
        }
    }

    public boolean update(Doctor doctor) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, doctor.getName());
            stmt.setString(2, doctor.getSpecialty());
            stmt.setString(3, doctor.getPhone());
            stmt.setString(4, doctor.getEmail());
            stmt.setBoolean(5, doctor.isAvailable());
            stmt.setInt(6, doctor.getId());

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

    public Optional<Doctor> findById(int id) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToDoctor(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Doctor> findAll() throws SQLException {
        List<Doctor> doctors = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                doctors.add(mapRowToDoctor(rs));
            }
        }
        return doctors;
    }

    public List<Doctor> findBySpecialty(String specialty) throws SQLException {
        List<Doctor> doctors = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_SPECIALTY_SQL)) {

            stmt.setString(1, "%" + specialty + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    doctors.add(mapRowToDoctor(rs));
                }
            }
        }
        return doctors;
    }

    public List<Doctor> findAvailable() throws SQLException {
        List<Doctor> doctors = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_AVAILABLE_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                doctors.add(mapRowToDoctor(rs));
            }
        }
        return doctors;
    }

    private Doctor mapRowToDoctor(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(rs.getInt("id"));
        doctor.setName(rs.getString("name"));
        doctor.setSpecialty(rs.getString("specialty"));
        doctor.setPhone(rs.getString("phone"));
        doctor.setEmail(rs.getString("email"));
        doctor.setAvailable(rs.getBoolean("available"));
        doctor.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        doctor.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return doctor;
    }
}