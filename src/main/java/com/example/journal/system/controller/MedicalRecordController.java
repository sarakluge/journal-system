package com.example.journal.system.controller;

import com.example.journal.system.dto.MedicalRecordRequestDTO;
import com.example.journal.system.dto.MedicalRecordResponseDTO;
import com.example.journal.system.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @GetMapping
    public ResponseEntity<List<MedicalRecordResponseDTO>> getAll() {
        return ResponseEntity.ok(medicalRecordService.getAllRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecordResponseDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(medicalRecordService.getRecordById(id));
    }

    @PostMapping("/patient/{patientId}")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalRecordResponseDTO create(@PathVariable UUID patientId, @Valid @RequestBody MedicalRecordRequestDTO dto) {
        return medicalRecordService.createMedicalRecord(patientId, dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalRecordResponseDTO> update(@PathVariable UUID id, @Valid @RequestBody MedicalRecordRequestDTO dto) {
        return ResponseEntity.ok(medicalRecordService.updateRecord(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        medicalRecordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
