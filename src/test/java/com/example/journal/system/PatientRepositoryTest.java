package com.example.journal.system;

import com.example.journal.system.entity.Gender;
import com.example.journal.system.entity.Patient;
import com.example.journal.system.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    private Patient savedPatient;

    @BeforeEach
    void setup() {
        Patient p1 = new Patient();
        p1.setPersonalNumber("199001011234");
        p1.setName("Anna Andersson");
        p1.setGender(Gender.FEMALE);
        p1.setEmail("anna@email.com");
        p1.setPhone("0765432199");

        Patient p2 = new Patient();
        p2.setPersonalNumber("199001011235");
        p2.setName("David Davidsson");
        p2.setGender(Gender.MALE);
        p2.setEmail("david@email.com");
        p2.setPhone("0765432198");

        savedPatient = patientRepository.save(p1);
        patientRepository.save(p2);

    }

    @Test
    @DisplayName("Find patient by id")
    void findPatientById() {

        Patient foundPatient = patientRepository.findById(savedPatient.getId()).orElse(null);

        assertThat(foundPatient).isNotNull();
        assertThat(foundPatient.getId()).isNotNull();
        assertThat(foundPatient.getPersonalNumber()).isEqualTo("199001011234");
        assertThat(foundPatient.getName()).isEqualTo("Anna Andersson");
        assertThat(foundPatient.getGender()).isEqualTo(Gender.FEMALE);
        assertThat(foundPatient.getEmail()).isEqualTo("anna@email.com");
        assertThat(foundPatient.getPhone()).isEqualTo("0765432199");

    }

    @Test
    @DisplayName("Find patient by personal number")
    void findPatientByPersonalNumber() {

        Optional<Patient> result = patientRepository.findByPersonalNumber("199001011234");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Anna Andersson");
        assertThat(result.get().getEmail()).isEqualTo("anna@email.com");
        assertThat(result.stream().count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should throw exception when saving patient with duplicate personalNumber")
    void shouldThrowExceptionForDuplicatePersonalNumber() {

        Patient p = new Patient();
        p.setPersonalNumber("199001011234");
        p.setName("Duplicate Person");
        p.setGender(Gender.FEMALE);
        p.setEmail("duplicate@email.com");
        p.setPhone("0765432198");

        assertThrows(
                org.springframework.dao.DataIntegrityViolationException.class,
                () -> patientRepository.saveAndFlush(p)
        );
    }
}
