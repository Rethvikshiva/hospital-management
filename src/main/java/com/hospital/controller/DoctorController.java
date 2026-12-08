package com.hospital.controller;

import com.hospital.model.Doctor;
import com.hospital.service.DoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService service = new DoctorService();

    @GetMapping
    public List<Doctor> list(@RequestParam(defaultValue = "false") boolean available) throws SQLException {
        return available ? service.getAvailableDoctors() : service.getAllDoctors();
    }

    @PostMapping
    public ResponseEntity<Doctor> add(@RequestBody Doctor d) throws SQLException {
        Doctor saved = service.addDoctor(d.getName(), d.getSpecialty(), d.getPhone(), d.getEmail());
        return ResponseEntity.status(201).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Doctor> update(@PathVariable int id, @RequestBody Doctor d) throws SQLException {
        d.setId(id);
        return service.updateDoctor(d) ? ResponseEntity.ok(d) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) throws SQLException {
        return service.deleteDoctor(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
