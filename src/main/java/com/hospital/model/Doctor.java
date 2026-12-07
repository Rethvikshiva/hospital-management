package com.hospital.model;

import java.time.LocalDateTime;

public class Doctor {
    private int id;
    private String name;
    private String specialty;
    private String phone;
    private String email;
    private boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Doctor() {}

    // Constructor for new doctors (without ID)
    public Doctor(String name, String specialty, String phone, String email) {
        this.name = name;
        this.specialty = specialty;
        this.phone = phone;
        this.email = email;
        this.available = true;
    }

    // Full constructor
    public Doctor(int id, String name, String specialty, String phone, String email,
                  boolean available, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.phone = phone;
        this.email = email;
        this.available = available;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return String.format("Doctor{id=%d, name='%s', specialty='%s', available=%s}",
                id, name, specialty, available ? "Yes" : "No");
    }
}