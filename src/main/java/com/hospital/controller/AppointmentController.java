package com.hospital.controller;

import com.hospital.model.Appointment;
import com.hospital.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService service = new AppointmentService();

    @GetMapping
    public List<Appointment> list() throws SQLException {
        return service.getAllAppointments();
    }

    @PostMapping
    public ResponseEntity<?> book(@RequestBody Appointment a) throws SQLException {
        if (a.getAppointmentDate() == null) {
            throw new IllegalArgumentException("Appointment date is required");
        }
        if (!service.isDoctorAvailable(a.getDoctorId(), a.getAppointmentDate())) {
            return ResponseEntity.status(409).body(Map.of("error", "This doctor is already booked at that time."));
        }
        Appointment saved = service.bookAppointment(a.getPatientId(), a.getDoctorId(),
                a.getAppointmentDate(), a.getNotes());
        return ResponseEntity.status(201).body(saved);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable int id) throws SQLException {
        return service.cancelAppointment(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable int id) throws SQLException {
        return service.completeAppointment(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) throws SQLException {
        return service.deleteAppointment(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
