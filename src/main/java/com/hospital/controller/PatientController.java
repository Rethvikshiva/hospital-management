package com.hospital.controller;

import com.hospital.model.Patient;
import com.hospital.service.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientService service = new PatientService();

    @GetMapping
    public List<Patient> list(@RequestParam(required = false) String search) throws SQLException {
        if (search == null || search.isBlank()) {
            return service.getAllPatients();
        }
        return service.searchPatients(search.trim());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> get(@PathVariable int id) throws SQLException {
        return service.getPatient(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Patient> add(@RequestBody Patient p) throws SQLException {
        Patient saved = service.addPatient(p.getName(), p.getAge(), p.getGender(),
                p.getPhone(), p.getEmail(), p.getAddress());
        return ResponseEntity.status(201).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> update(@PathVariable int id, @RequestBody Patient p) throws SQLException {
        p.setId(id);
        return service.updatePatient(p) ? ResponseEntity.ok(p) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) throws SQLException {
        return service.deletePatient(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
