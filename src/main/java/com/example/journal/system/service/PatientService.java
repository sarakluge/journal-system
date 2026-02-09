package com.example.journal.system.service;

import com.example.journal.system.dto.MedicalRecordResponseDTO;
import com.example.journal.system.dto.PatientRequestDTO;
import com.example.journal.system.dto.PatientResponseDTO;
import com.example.journal.system.entity.Patient;
import com.example.journal.system.exception.ResourceNotFoundException;
import com.example.journal.system.repository.PatientRepository;
import com.example.journal.system.security.SecurityUtil;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientResponseDTO createPatient(PatientRequestDTO dto) {
        if (!SecurityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admins may add new patient");
        }

        if (patientRepository.findByPersonalNumber(dto.getPersonalNumber()).isPresent()) {
            throw new IllegalArgumentException("Patient with this personal number already exists");
        }

        Patient patient = new Patient();
        patient.setPersonalNumber(dto.getPersonalNumber());
        patient.setName(dto.getName());
        patient.setGender(dto.getGender());
        patient.setEmail(dto.getEmail());
        patient.setPhone(dto.getPhone());
        patientRepository.save(patient);

        return convertToDto(patient);
    }

    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO dto) {
        checkPatientAccess(id);

        Patient patient = patientRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        patient.setPersonalNumber(dto.getPersonalNumber());
        patient.setName(dto.getName());
        patient.setGender(dto.getGender());
        patient.setEmail(dto.getEmail());
        patient.setPhone(dto.getPhone());

        patientRepository.save(patient);
        return convertToDto(patient);
    }

    public void deletePatient(UUID id) {
        checkPatientAccess(id);

        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Patient not found");
        }
        patientRepository.deleteById(id);
    }

    public List<PatientResponseDTO> getAllPatients() {
        if (!SecurityUtil.isAdmin()) {
            throw new AccessDeniedException("Only admins may view all patients");
        }

        return patientRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public PatientResponseDTO getPatientById(UUID id) {
        checkPatientAccess(id);
        return patientRepository.findById(id)
                .map(this::convertToDto)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
    }

    private void checkPatientAccess(UUID patientId) {
        if (SecurityUtil.isAdmin()) return;

        UUID current = SecurityUtil.currentPatientId();
        if (current == null || !current.equals(patientId)) {
            throw new AccessDeniedException("You may only access your own patient data");
        }
    }

    private PatientResponseDTO convertToDto(Patient patient) {
        List<MedicalRecordResponseDTO> journalDtos = patient.getJournal().stream()
                .map(record -> {
                    MedicalRecordResponseDTO recordDto = new MedicalRecordResponseDTO();
                    recordDto.setId(record.getId());
                    recordDto.setType(record.getType());
                    recordDto.setDescription(record.getDescription());
                    recordDto.setCreatedAt(record.getCreatedAt());
                    recordDto.setUpdatedAt(record.getUpdatedAt());
                    recordDto.setPatientId(record.getPatient().getId());
                    recordDto.setCreatedBy(record.getCreatedBy());
                    return recordDto;
                })
                .toList();

        return new PatientResponseDTO(
                patient.getId(),
                patient.getPersonalNumber(),
                patient.getName(),
                patient.getGender(),
                patient.getEmail(),
                patient.getPhone(),
                journalDtos
        );
    }
}
