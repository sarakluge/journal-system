package com.example.journal.system.service;

import com.example.journal.system.dto.MedicalRecordRequestDTO;
import com.example.journal.system.dto.MedicalRecordResponseDTO;
import com.example.journal.system.entity.MedicalRecord;
import com.example.journal.system.entity.Patient;
import com.example.journal.system.exception.ResourceNotFoundException;
import com.example.journal.system.repository.MedicalRecordRepository;
import com.example.journal.system.repository.PatientRepository;
import com.example.journal.system.security.SecurityUtil;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;

    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository, PatientRepository patientRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.patientRepository = patientRepository;
    }

    public MedicalRecordResponseDTO createMedicalRecord(UUID patientId, MedicalRecordRequestDTO dto) {
        if (!SecurityUtil.isAdmin()) {
            throw new AccessDeniedException("Only doctors can create medical records");
        }

        if (dto.getType() == null) {
            throw new IllegalArgumentException("Record type cannot be null");
        }
        if (dto.getDescription() == null || dto.getDescription().isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty");
        }

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        record.setType(dto.getType());
        record.setDescription(dto.getDescription());
        record.setCreatedBy(SecurityUtil.getCurrentUser().getUsername());

        medicalRecordRepository.save(record);

        return convertToDto(record);
    }

    public MedicalRecordResponseDTO updateRecord(UUID id, MedicalRecordRequestDTO dto) {
        if (!SecurityUtil.isAdmin()) {
            throw new AccessDeniedException("Only doctors can update medical records");
        }

        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found"));

        record.setType(dto.getType());
        record.setDescription(dto.getDescription());

        medicalRecordRepository.save(record);

        return convertToDto(record);
    }

    public void deleteRecord(UUID id) {
        if (!SecurityUtil.isAdmin()) {
            throw new AccessDeniedException("Only doctors can delete medical records");
        }

        if (!medicalRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Medical record not found");
        }
        medicalRecordRepository.deleteById(id);
    }

    public List<MedicalRecordResponseDTO> getAllRecords() {
        if(SecurityUtil.isAdmin()) {
            return medicalRecordRepository.findAll()
                    .stream()
                    .map(this::convertToDto)
                    .toList();
        } else {
            UUID patientId = SecurityUtil.currentPatientId();
            return medicalRecordRepository.findByPatientId(patientId).stream()
                    .map(this::convertToDto)
                    .toList();
        }

    }

    public MedicalRecordResponseDTO getRecordById(UUID id) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found"));

        if (!SecurityUtil.isAdmin() && !record.getPatient().getId().equals(SecurityUtil.currentPatientId())) {
            throw new AccessDeniedException("You do not have permission to view this record");
        }

        return convertToDto(record);
    }

    private MedicalRecordResponseDTO convertToDto(MedicalRecord record) {
        return new MedicalRecordResponseDTO(
                record.getId(),
                record.getPatient().getId(),
                record.getType(),
                record.getDescription(),
                record.getCreatedAt(),
                record.getUpdatedAt(),
                record.getCreatedBy()
        );
    }
}
