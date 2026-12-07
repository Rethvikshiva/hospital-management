package com.hospital;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;
import com.hospital.util.DatabaseUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final AppointmentService appointmentService = new AppointmentService();

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║       HOSPITAL MANAGEMENT SYSTEM v1.0                     ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");

        Main app = new Main();
        app.testConnection();
        app.run();
    }

    private void testConnection() {
        System.out.println("\nTesting database connection...");
        DatabaseUtil.testConnection();
        System.out.println();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntChoice("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> patientMenu();
                    case 2 -> doctorMenu();
                    case 3 -> appointmentMenu();
                    case 4 -> {
                        System.out.println("\nThank you for using Hospital Management System!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.err.println("Input error: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Unexpected error: " + e.getMessage());
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
        scanner.close();
    }

    private void printMainMenu() {
        System.out.println("\n┌────────────────────────────────────────────────────────────┐");
        System.out.println("│                    MAIN MENU                               │");
        System.out.println("├────────────────────────────────────────────────────────────┤");
        System.out.println("│  1. Patient Management                                     │");
        System.out.println("│  2. Doctor Management                                      │");
        System.out.println("│  3. Appointment Management                                 │");
        System.out.println("│  4. Exit                                                   │");
        System.out.println("└────────────────────────────────────────────────────────────┘");
    }

    // ==================== PATIENT MENU ====================
    private void patientMenu() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌────────────────────────────────────────────────────────────┐");
            System.out.println("│                    PATIENT MENU                            │");
            System.out.println("├────────────────────────────────────────────────────────────┤");
            System.out.println("│  1. Add New Patient                                        │");
            System.out.println("│  2. View All Patients                                      │");
            System.out.println("│  3. Search Patient by Name                                 │");
            System.out.println("│  4. View Patient Details                                   │");
            System.out.println("│  5. Update Patient                                         │");
            System.out.println("│  6. Delete Patient                                         │");
            System.out.println("│  7. Back to Main Menu                                      │");
            System.out.println("└────────────────────────────────────────────────────────────┘");

            int choice = readIntChoice("Enter your choice: ");

            switch (choice) {
                case 1 -> addPatient();
                case 2 -> viewAllPatients();
                case 3 -> searchPatientByName();
                case 4 -> viewPatientDetails();
                case 5 -> updatePatient();
                case 6 -> deletePatient();
                case 7 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void addPatient() throws SQLException {
        System.out.println("\n--- Add New Patient ---");
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        int age = readInt("Age: ");

        System.out.print("Gender (MALE/FEMALE/OTHER): ");
        String genderStr = scanner.nextLine().trim().toUpperCase();
        Patient.Gender gender;
        try {
            gender = Patient.Gender.valueOf(genderStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid gender. Using OTHER.");
            gender = Patient.Gender.OTHER;
        }

        System.out.print("Phone (optional): ");
        String phone = scanner.nextLine().trim();

        System.out.print("Email (optional): ");
        String email = scanner.nextLine().trim();

        System.out.print("Address (optional): ");
        String address = scanner.nextLine().trim();

        Patient patient = patientService.addPatient(name, age, gender, phone, email, address);
        System.out.println("\n✓ Patient added successfully! ID: " + patient.getId());
    }

    private void viewAllPatients() throws SQLException {
        List<Patient> patients = patientService.getAllPatients();
        printPatientTable(patients);
    }

    private void searchPatientByName() throws SQLException {
        System.out.print("Enter name to search: ");
        String name = scanner.nextLine().trim();
        List<Patient> patients = patientService.searchPatients(name);
        if (patients.isEmpty()) {
            System.out.println("No patients found matching: " + name);
        } else {
            printPatientTable(patients);
        }
    }

    private void viewPatientDetails() throws SQLException {
        int id = readInt("Enter Patient ID: ");
        patientService.getPatient(id).ifPresentOrElse(
                this::printPatientDetails,
                () -> System.out.println("Patient not found with ID: " + id)
        );
    }

    private void updatePatient() throws SQLException {
        int id = readInt("Enter Patient ID to update: ");
        patientService.getPatient(id).ifPresentOrElse(patient -> {
            System.out.println("\nCurrent: " + patient);
            System.out.println("Leave blank to keep current value.");

            System.out.print("Name [" + patient.getName() + "]: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) patient.setName(name);

            System.out.print("Age [" + patient.getAge() + "]: ");
            String ageStr = scanner.nextLine().trim();
            if (!ageStr.isEmpty()) patient.setAge(Integer.parseInt(ageStr));

            System.out.print("Gender [" + patient.getGender() + "]: ");
            String genderStr = scanner.nextLine().trim().toUpperCase();
            if (!genderStr.isEmpty()) {
                try {
                    patient.setGender(Patient.Gender.valueOf(genderStr));
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid gender, keeping current.");
                }
            }

            System.out.print("Phone [" + patient.getPhone() + "]: ");
            String phone = scanner.nextLine().trim();
            if (!phone.isEmpty()) patient.setPhone(phone);

            System.out.print("Email [" + patient.getEmail() + "]: ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) patient.setEmail(email);

            System.out.print("Address [" + patient.getAddress() + "]: ");
            String address = scanner.nextLine().trim();
            if (!address.isEmpty()) patient.setAddress(address);

            try {
                if (patientService.updatePatient(patient)) {
                    System.out.println("\n✓ Patient updated successfully!");
                }
            } catch (SQLException e) {
                System.err.println("Error updating patient: " + e.getMessage());
            }
        }, () -> System.out.println("Patient not found with ID: " + id));
    }

    private void deletePatient() throws SQLException {
        int id = readInt("Enter Patient ID to delete: ");
        patientService.getPatient(id).ifPresentOrElse(patient -> {
            System.out.println("Patient to delete: " + patient);
            System.out.print("Are you sure? (y/N): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("y") || confirm.equals("yes")) {
                try {
                    if (patientService.deletePatient(id)) {
                        System.out.println("✓ Patient deleted successfully!");
                    }
                } catch (SQLException e) {
                    System.err.println("Error deleting patient: " + e.getMessage());
                }
            } else {
                System.out.println("Deletion cancelled.");
            }
        }, () -> System.out.println("Patient not found with ID: " + id));
    }

    // ==================== DOCTOR MENU ====================
    private void doctorMenu() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌────────────────────────────────────────────────────────────┐");
            System.out.println("│                    DOCTOR MENU                             │");
            System.out.println("├────────────────────────────────────────────────────────────┤");
            System.out.println("│  1. Add New Doctor                                         │");
            System.out.println("│  2. View All Doctors                                       │");
            System.out.println("│  3. View Available Doctors                                 │");
            System.out.println("│  4. Search Doctor by Specialty                             │");
            System.out.println("│  5. View Doctor Details                                    │");
            System.out.println("│  6. Update Doctor                                          │");
            System.out.println("│  7. Delete Doctor                                          │");
            System.out.println("│  8. Back to Main Menu                                      │");
            System.out.println("└────────────────────────────────────────────────────────────┘");

            int choice = readIntChoice("Enter your choice: ");

            switch (choice) {
                case 1 -> addDoctor();
                case 2 -> viewAllDoctors();
                case 3 -> viewAvailableDoctors();
                case 4 -> searchDoctorBySpecialty();
                case 5 -> viewDoctorDetails();
                case 6 -> updateDoctor();
                case 7 -> deleteDoctor();
                case 8 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void addDoctor() throws SQLException {
        System.out.println("\n--- Add New Doctor ---");
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Specialty: ");
        String specialty = scanner.nextLine().trim();

        System.out.print("Phone (optional): ");
        String phone = scanner.nextLine().trim();

        System.out.print("Email (optional): ");
        String email = scanner.nextLine().trim();

        Doctor doctor = doctorService.addDoctor(name, specialty, phone, email);
        System.out.println("\n✓ Doctor added successfully! ID: " + doctor.getId());
    }

    private void viewAllDoctors() throws SQLException {
        List<Doctor> doctors = doctorService.getAllDoctors();
        printDoctorTable(doctors);
    }

    private void viewAvailableDoctors() throws SQLException {
        List<Doctor> doctors = doctorService.getAvailableDoctors();
        printDoctorTable(doctors);
    }

    private void searchDoctorBySpecialty() throws SQLException {
        System.out.print("Enter specialty to search: ");
        String specialty = scanner.nextLine().trim();
        List<Doctor> doctors = doctorService.searchBySpecialty(specialty);
        if (doctors.isEmpty()) {
            System.out.println("No doctors found with specialty: " + specialty);
        } else {
            printDoctorTable(doctors);
        }
    }

    private void viewDoctorDetails() throws SQLException {
        int id = readInt("Enter Doctor ID: ");
        doctorService.getDoctor(id).ifPresentOrElse(
                this::printDoctorDetails,
                () -> System.out.println("Doctor not found with ID: " + id)
        );
    }

    private void updateDoctor() throws SQLException {
        int id = readInt("Enter Doctor ID to update: ");
        doctorService.getDoctor(id).ifPresentOrElse(doctor -> {
            System.out.println("\nCurrent: " + doctor);
            System.out.println("Leave blank to keep current value.");

            System.out.print("Name [" + doctor.getName() + "]: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) doctor.setName(name);

            System.out.print("Specialty [" + doctor.getSpecialty() + "]: ");
            String specialty = scanner.nextLine().trim();
            if (!specialty.isEmpty()) doctor.setSpecialty(specialty);

            System.out.print("Phone [" + doctor.getPhone() + "]: ");
            String phone = scanner.nextLine().trim();
            if (!phone.isEmpty()) doctor.setPhone(phone);

            System.out.print("Email [" + doctor.getEmail() + "]: ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) doctor.setEmail(email);

            System.out.print("Available (true/false) [" + doctor.isAvailable() + "]: ");
            String availStr = scanner.nextLine().trim().toLowerCase();
            if (!availStr.isEmpty()) {
                doctor.setAvailable(availStr.equals("true") || availStr.equals("yes"));
            }

            try {
                if (doctorService.updateDoctor(doctor)) {
                    System.out.println("\n✓ Doctor updated successfully!");
                }
            } catch (SQLException e) {
                System.err.println("Error updating doctor: " + e.getMessage());
            }
        }, () -> System.out.println("Doctor not found with ID: " + id));
    }

    private void deleteDoctor() throws SQLException {
        int id = readInt("Enter Doctor ID to delete: ");
        doctorService.getDoctor(id).ifPresentOrElse(doctor -> {
            System.out.println("Doctor to delete: " + doctor);
            System.out.print("Are you sure? (y/N): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("y") || confirm.equals("yes")) {
                try {
                    if (doctorService.deleteDoctor(id)) {
                        System.out.println("✓ Doctor deleted successfully!");
                    }
                } catch (SQLException e) {
                    System.err.println("Error deleting doctor: " + e.getMessage());
                }
            } else {
                System.out.println("Deletion cancelled.");
            }
        }, () -> System.out.println("Doctor not found with ID: " + id));
    }

    // ==================== APPOINTMENT MENU ====================
    private void appointmentMenu() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌────────────────────────────────────────────────────────────┐");
            System.out.println("│                  APPOINTMENT MENU                          │");
            System.out.println("├────────────────────────────────────────────────────────────┤");
            System.out.println("│  1. Book New Appointment                                   │");
            System.out.println("│  2. View All Appointments                                  │");
            System.out.println("│  3. View Appointments by Patient                           │");
            System.out.println("│  4. View Appointments by Doctor                            │");
            System.out.println("│  5. View Appointments by Date Range                        │");
            System.out.println("│  6. View Appointment Details                               │");
            System.out.println("│  7. Update Appointment                                     │");
            System.out.println("│  8. Cancel Appointment                                     │");
            System.out.println("│  9. Complete Appointment                                   │");
            System.out.println("│  10. Delete Appointment                                    │");
            System.out.println("│  11. Back to Main Menu                                     │");
            System.out.println("└────────────────────────────────────────────────────────────┘");

            int choice = readIntChoice("Enter your choice: ");

            switch (choice) {
                case 1 -> bookAppointment();
                case 2 -> viewAllAppointments();
                case 3 -> viewAppointmentsByPatient();
                case 4 -> viewAppointmentsByDoctor();
                case 5 -> viewAppointmentsByDateRange();
                case 6 -> viewAppointmentDetails();
                case 7 -> updateAppointment();
                case 8 -> cancelAppointment();
                case 9 -> completeAppointment();
                case 10 -> deleteAppointment();
                case 11 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void bookAppointment() throws SQLException {
        System.out.println("\n--- Book New Appointment ---");

        List<Patient> patients = patientService.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("No patients available. Please add a patient first.");
            return;
        }
        printPatientTable(patients);
        int patientId = readInt("Select Patient ID: ");

        List<Doctor> doctors = doctorService.getAvailableDoctors();
        if (doctors.isEmpty()) {
            System.out.println("No available doctors. Please add a doctor first.");
            return;
        }
        printDoctorTable(doctors);
        int doctorId = readInt("Select Doctor ID: ");

        Optional<Doctor> doctorOpt = doctorService.getDoctor(doctorId);
        if (doctorOpt.isEmpty() || !doctorOpt.get().isAvailable()) {
            System.out.println("Selected doctor is not available.");
            return;
        }

        System.out.print("Appointment Date (yyyy-MM-dd HH:mm): ");
        String dateStr = scanner.nextLine().trim();
        LocalDateTime appointmentDate;
        try {
            appointmentDate = LocalDateTime.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-MM-dd HH:mm (e.g., 2024-12-25 14:30)");
            return;
        }

        if (!appointmentService.isDoctorAvailable(doctorId, appointmentDate)) {
            System.out.println("Doctor is already booked at this time. Please choose another time.");
            return;
        }

        System.out.print("Notes (optional): ");
        String notes = scanner.nextLine().trim();

        Appointment appointment = appointmentService.bookAppointment(patientId, doctorId, appointmentDate, notes);
        System.out.println("\n✓ Appointment booked successfully! ID: " + appointment.getId());
    }

    private void viewAllAppointments() throws SQLException {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        printAppointmentTable(appointments);
    }

    private void viewAppointmentsByPatient() throws SQLException {
        int patientId = readInt("Enter Patient ID: ");
        patientService.getPatient(patientId).ifPresentOrElse(patient -> {
            try {
                List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patientId);
                System.out.println("\nAppointments for: " + patient.getName());
                printAppointmentTable(appointments);
            } catch (SQLException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }, () -> System.out.println("Patient not found with ID: " + patientId));
    }

    private void viewAppointmentsByDoctor() throws SQLException {
        int doctorId = readInt("Enter Doctor ID: ");
        doctorService.getDoctor(doctorId).ifPresentOrElse(doctor -> {
            try {
                List<Appointment> appointments = appointmentService.getAppointmentsByDoctor(doctorId);
                System.out.println("\nAppointments for Dr. " + doctor.getName() + " (" + doctor.getSpecialty() + ")");
                printAppointmentTable(appointments);
            } catch (SQLException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }, () -> System.out.println("Doctor not found with ID: " + doctorId));
    }

    private void viewAppointmentsByDateRange() throws SQLException {
        System.out.print("Start Date (yyyy-MM-dd HH:mm): ");
        String startStr = scanner.nextLine().trim();
        System.out.print("End Date (yyyy-MM-dd HH:mm): ");
        String endStr = scanner.nextLine().trim();

        try {
            LocalDateTime start = LocalDateTime.parse(startStr, DATE_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endStr, DATE_FORMATTER);

            List<Appointment> appointments = appointmentService.getAppointmentsByDateRange(start, end);
            System.out.println("\nAppointments from " + start.format(DATE_FORMATTER) + " to " + end.format(DATE_FORMATTER));
            printAppointmentTable(appointments);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-MM-dd HH:mm");
        }
    }

    private void viewAppointmentDetails() throws SQLException {
        int id = readInt("Enter Appointment ID: ");
        appointmentService.getAppointment(id).ifPresentOrElse(
                this::printAppointmentDetails,
                () -> System.out.println("Appointment not found with ID: " + id)
        );
    }

    private void updateAppointment() throws SQLException {
        int id = readInt("Enter Appointment ID to update: ");
        appointmentService.getAppointment(id).ifPresentOrElse(appointment -> {
            System.out.println("\nCurrent: " + appointment);
            System.out.println("Leave blank to keep current value.");

            System.out.print("New Date (yyyy-MM-dd HH:mm) [" + appointment.getAppointmentDate().format(DATE_FORMATTER) + "]: ");
            String dateStr = scanner.nextLine().trim();
            if (!dateStr.isEmpty()) {
                try {
                    LocalDateTime newDate = LocalDateTime.parse(dateStr, DATE_FORMATTER);
                    if (appointmentService.isDoctorAvailable(appointment.getDoctorId(), newDate) ||
                        newDate.equals(appointment.getAppointmentDate())) {
                        appointment.setAppointmentDate(newDate);
                    } else {
                        System.out.println("Doctor not available at that time. Keeping current date.");
                    }
                } catch (DateTimeParseException | SQLException e) {
                    System.out.println("Invalid date or error checking availability. Keeping current date.");
                }
            }

            System.out.print("Notes [" + appointment.getNotes() + "]: ");
            String notes = scanner.nextLine().trim();
            if (!notes.isEmpty()) appointment.setNotes(notes);

            try {
                if (appointmentService.updateAppointment(appointment)) {
                    System.out.println("\n✓ Appointment updated successfully!");
                }
            } catch (SQLException e) {
                System.err.println("Error updating appointment: " + e.getMessage());
            }
        }, () -> System.out.println("Appointment not found with ID: " + id));
    }

    private void cancelAppointment() throws SQLException {
        int id = readInt("Enter Appointment ID to cancel: ");
        appointmentService.getAppointment(id).ifPresentOrElse(appointment -> {
            System.out.println("Appointment to cancel: " + appointment);
            System.out.print("Are you sure? (y/N): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("y") || confirm.equals("yes")) {
                try {
                    if (appointmentService.cancelAppointment(id)) {
                        System.out.println("✓ Appointment cancelled successfully!");
                    }
                } catch (SQLException e) {
                    System.err.println("Error cancelling appointment: " + e.getMessage());
                }
            } else {
                System.out.println("Cancellation aborted.");
            }
        }, () -> System.out.println("Appointment not found with ID: " + id));
    }

    private void completeAppointment() throws SQLException {
        int id = readInt("Enter Appointment ID to complete: ");
        appointmentService.getAppointment(id).ifPresentOrElse(appointment -> {
            System.out.println("Appointment to complete: " + appointment);
            System.out.print("Are you sure? (y/N): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("y") || confirm.equals("yes")) {
                try {
                    if (appointmentService.completeAppointment(id)) {
                        System.out.println("✓ Appointment marked as completed!");
                    }
                } catch (SQLException e) {
                    System.err.println("Error completing appointment: " + e.getMessage());
                }
            } else {
                System.out.println("Action aborted.");
            }
        }, () -> System.out.println("Appointment not found with ID: " + id));
    }

    private void deleteAppointment() throws SQLException {
        int id = readInt("Enter Appointment ID to delete: ");
        appointmentService.getAppointment(id).ifPresentOrElse(appointment -> {
            System.out.println("Appointment to delete: " + appointment);
            System.out.print("Are you sure? (y/N): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("y") || confirm.equals("yes")) {
                try {
                    if (appointmentService.deleteAppointment(id)) {
                        System.out.println("✓ Appointment deleted successfully!");
                    }
                } catch (SQLException e) {
                    System.err.println("Error deleting appointment: " + e.getMessage());
                }
            } else {
                System.out.println("Deletion cancelled.");
            }
        }, () -> System.out.println("Appointment not found with ID: " + id));
    }

    // ==================== PRINT HELPERS ====================
    private void printPatientTable(List<Patient> patients) {
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        System.out.printf("%-5s %-20s %-5s %-8s %-15s %-30s%n", "ID", "Name", "Age", "Gender", "Phone", "Email");
        System.out.println("─".repeat(90));
        for (Patient p : patients) {
            System.out.printf("%-5d %-20s %-5d %-8s %-15s %-30s%n",
                    p.getId(),
                    truncate(p.getName(), 20),
                    p.getAge(),
                    p.getGender(),
                    truncate(p.getPhone() != null ? p.getPhone() : "", 15),
                    truncate(p.getEmail() != null ? p.getEmail() : "", 30));
        }
    }

    private void printPatientDetails(Patient p) {
        System.out.println("\n┌────────────────────────────────────────────────────────────┐");
        System.out.println("│                    PATIENT DETAILS                         │");
        System.out.println("├────────────────────────────────────────────────────────────┤");
        System.out.printf("│ ID: %-54d │%n", p.getId());
        System.out.printf("│ Name: %-51s │%n", p.getName());
        System.out.printf("│ Age: %-52d │%n", p.getAge());
        System.out.printf("│ Gender: %-49s │%n", p.getGender());
        System.out.printf("│ Phone: %-50s │%n", p.getPhone() != null ? p.getPhone() : "N/A");
        System.out.printf("│ Email: %-50s │%n", p.getEmail() != null ? p.getEmail() : "N/A");
        System.out.printf("│ Address: %-48s │%n", p.getAddress() != null ? truncate(p.getAddress(), 48) : "N/A");
        System.out.printf("│ Created: %-48s │%n", p.getCreatedAt() != null ? p.getCreatedAt().toString() : "N/A");
        System.out.println("└────────────────────────────────────────────────────────────┘");
    }

    private void printDoctorTable(List<Doctor> doctors) {
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        System.out.printf("%-5s %-20s %-20s %-15s %-30s %-10s%n", "ID", "Name", "Specialty", "Phone", "Email", "Available");
        System.out.println("─".repeat(110));
        for (Doctor d : doctors) {
            System.out.printf("%-5d %-20s %-20s %-15s %-30s %-10s%n",
                    d.getId(),
                    truncate(d.getName(), 20),
                    truncate(d.getSpecialty(), 20),
                    truncate(d.getPhone() != null ? d.getPhone() : "", 15),
                    truncate(d.getEmail() != null ? d.getEmail() : "", 30),
                    d.isAvailable() ? "Yes" : "No");
        }
    }

    private void printDoctorDetails(Doctor d) {
        System.out.println("\n┌────────────────────────────────────────────────────────────┐");
        System.out.println("│                    DOCTOR DETAILS                          │");
        System.out.println("├────────────────────────────────────────────────────────────┤");
        System.out.printf("│ ID: %-54d │%n", d.getId());
        System.out.printf("│ Name: %-51s │%n", d.getName());
        System.out.printf("│ Specialty: %-46s │%n", d.getSpecialty());
        System.out.printf("│ Phone: %-50s │%n", d.getPhone() != null ? d.getPhone() : "N/A");
        System.out.printf("│ Email: %-50s │%n", d.getEmail() != null ? d.getEmail() : "N/A");
        System.out.printf("│ Available: %-46s │%n", d.isAvailable() ? "Yes" : "No");
        System.out.printf("│ Created: %-48s │%n", d.getCreatedAt() != null ? d.getCreatedAt().toString() : "N/A");
        System.out.println("└────────────────────────────────────────────────────────────┘");
    }

    private void printAppointmentTable(List<Appointment> appointments) {
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        System.out.printf("%-5s %-20s %-20s %-20s %-12s%n", "ID", "Patient", "Doctor", "Date/Time", "Status");
        System.out.println("─".repeat(85));
        for (Appointment a : appointments) {
            String dateStr = a.getAppointmentDate() != null ?
                    a.getAppointmentDate().format(DateTimeFormatter.ofPattern("MM/dd HH:mm")) : "N/A";
            System.out.printf("%-5d %-20s %-20s %-20s %-12s%n",
                    a.getId(),
                    truncate(a.getPatientName() != null ? a.getPatientName() : "N/A", 20),
                    truncate(a.getDoctorName() != null ? a.getDoctorName() : "N/A", 20),
                    dateStr,
                    a.getStatus());
        }
    }

    private void printAppointmentDetails(Appointment a) {
        System.out.println("\n┌────────────────────────────────────────────────────────────┐");
        System.out.println("│                  APPOINTMENT DETAILS                       │");
        System.out.println("├────────────────────────────────────────────────────────────┤");
        System.out.printf("│ ID: %-54d │%n", a.getId());
        System.out.printf("│ Patient: %-48s │%n", a.getPatientName() != null ? a.getPatientName() : "N/A");
        System.out.printf("│ Doctor: %-49s │%n", a.getDoctorName() != null ? "Dr. " + a.getDoctorName() + " (" + a.getDoctorSpecialty() + ")" : "N/A");
        System.out.printf("│ Date/Time: %-46s │%n", a.getAppointmentDate() != null ? a.getAppointmentDate().format(DATE_FORMATTER) : "N/A");
        System.out.printf("│ Status: %-49s │%n", a.getStatus());
        System.out.printf("│ Notes: %-50s │%n", a.getNotes() != null ? truncate(a.getNotes(), 50) : "N/A");
        System.out.println("└────────────────────────────────────────────────────────────┘");
    }

    private String truncate(String str, int maxLen) {
        if (str == null) return "";
        return str.length() > maxLen ? str.substring(0, maxLen - 3) + "..." : str;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private int readIntChoice(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid menu number.");
            }
        }
    }
}