package com.example.journal.system;

import com.example.journal.system.dto.PatientRequestDTO;
import com.example.journal.system.dto.PatientResponseDTO;
import com.example.journal.system.entity.Gender;
import com.example.journal.system.entity.Patient;
import com.example.journal.system.exception.ResourceNotFoundException;
import com.example.journal.system.repository.PatientRepository;
import com.example.journal.system.security.SecurityUtil;
import com.example.journal.system.service.PatientService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    @Test
    @DisplayName("Patient service should call repository on save")
    void createPatientCallsRepositorySave() {
        PatientRequestDTO p = new PatientRequestDTO();
        p.setPersonalNumber("199001011234");
        p.setName("Anna Andersson");
        p.setGender(Gender.FEMALE);
        p.setEmail("anna@email.com");
        p.setPhone("0765432199");

        try (var mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::isAdmin).thenReturn(true);

            patientService.createPatient(p);

            verify(patientRepository, times(1)).save(any(Patient.class));

        }
    }

    @Test
    @DisplayName("Get patient by id returns correct patient")
    void getPatientById() {
        Patient p = new Patient();
        UUID id = UUID.randomUUID();
        p.setId(id);
        p.setPersonalNumber("199001011234");
        p.setName("Anna Andersson");
        p.setGender(Gender.FEMALE);
        p.setEmail("anna@email.com");
        p.setPhone("0765432199");

        when(patientRepository.findById(id)).thenReturn(Optional.of(p));

        try (var mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::isAdmin).thenReturn(true);


            PatientResponseDTO result = patientService.getPatientById(id);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(p.getId());
            assertThat(result.getName()).isEqualTo("Anna Andersson");
        }
    }

    @Test
    @DisplayName("Get patient by id throws ResourceNotFoundException if patient not found")
    void getPatientByIdThrowsNotFoundException() {
        UUID id = UUID.randomUUID();

        when(patientRepository.findById(id)).thenReturn(Optional.empty());

        try (var mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::isAdmin).thenReturn(true);

            ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                    () -> patientService.getPatientById(id));

            assertThat(exception.getMessage()).isEqualTo("Patient not found");
        }
    }

    @Test
    @DisplayName("Delete patient calls repository delete once and never saves")
    void deletePatientInteractions() {
        UUID id = UUID.randomUUID();

        when(patientRepository.existsById(id)).thenReturn(true);

        try (var mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::isAdmin).thenReturn(true);

            patientService.deletePatient(id);

            verify(patientRepository, times(1)).deleteById(id);
            verify(patientRepository, never()).save(any());
        }
    }
}
