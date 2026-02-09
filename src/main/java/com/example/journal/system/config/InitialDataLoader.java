package com.example.journal.system.config;

import com.example.journal.system.entity.*;
import com.example.journal.system.repository.MedicalRecordRepository;
import com.example.journal.system.repository.PatientRepository;
import com.example.journal.system.repository.UserAccountRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InitialDataLoader {

    private final UserAccountRepository userRepo;
    private final PatientRepository patientRepo;
    private final MedicalRecordRepository recordRepo;
    private final PasswordEncoder encoder;

    public InitialDataLoader(
            UserAccountRepository userRepo,
            PatientRepository patientRepo,
            MedicalRecordRepository recordRepo,
            PasswordEncoder encoder
    ) {
        this.userRepo = userRepo;
        this.patientRepo = patientRepo;
        this.recordRepo = recordRepo;
        this.encoder = encoder;
    }

    @PostConstruct
    @Transactional
    public void init() {

        if (userRepo.count() == 0) {

            UserAccount doc1 = new UserAccount(null, "drsmith", encoder.encode("doctor123"), "ROLE_ADMIN", null);
            UserAccount doc2 = new UserAccount(null, "drjones", encoder.encode("doctor123"), "ROLE_ADMIN", null);
            UserAccount doc3 = new UserAccount(null, "drwhite", encoder.encode("doctor123"), "ROLE_ADMIN", null);

            userRepo.saveAll(List.of(doc1, doc2, doc3));
        }

        if (patientRepo.count() == 0) {

            Patient p1 = makePatient("19900312-1234", "Anna Andersson", Gender.FEMALE,
                    "anna@example.com", "0723456789");
            Patient p2 = makePatient("19850723-5678", "Björn Berg", Gender.MALE,
                    "bjorn@example.com", "0701122334");
            Patient p3 = makePatient("19920102-1111", "Cecilia Claesson", Gender.FEMALE,
                    "cecilia@example.com", "0739988776");
            Patient p4 = makePatient("19781030-2222", "David Dahl", Gender.MALE,
                    "david@example.com", "0703344556");
            Patient p5 = makePatient("20001205-3333", "Emma Ek", Gender.FEMALE,
                    "emma@example.com", "0765432199");

            patientRepo.saveAll(List.of(p1, p2, p3, p4, p5));

            userRepo.saveAll(List.of(
                    makeUser("anna", p1),
                    makeUser("bjorn", p2),
                    makeUser("cecilia", p3),
                    makeUser("david", p4),
                    makeUser("emma", p5)
            ));
        }

        if (recordRepo.count() == 0) {

            UserAccount doc1 = userRepo.findByUsername("drsmith").orElseThrow();

            List<Patient> patients = patientRepo.findAll();

            createRecord(patients.get(0), doc1, RecordType.DIAGNOSIS, "Influensa med feber och hosta.");
            createRecord(patients.get(1), doc1, RecordType.NOTE, "Knäsmärta efter träning.");
            createRecord(patients.get(2), doc1, RecordType.PRESCRIPTION, "Insomningstabletter utskrivna.");
            createRecord(patients.get(3), doc1, RecordType.DIAGNOSIS, "Diskbråck i ländryggen.");
            createRecord(patients.get(4), doc1, RecordType.NOTE, "Lätt förkylning kvarstår.");
        }
    }

    private Patient makePatient(String personalNumber, String name, Gender gender,
                                String email, String phone) {

        Patient p = new Patient();
        p.setPersonalNumber(personNumberFormat(personalNumber));
        p.setName(name);
        p.setGender(gender);
        p.setEmail(email);
        p.setPhone(phone);

        return p;
    }

    private String personNumberFormat(String pn) {
        return pn.contains("-") ? pn : pn.substring(0, 8) + "-" + pn.substring(8);
    }

    private UserAccount makeUser(String username, Patient patient) {
        return new UserAccount(
                null,
                username,
                encoder.encode("pass123"),
                "ROLE_USER",
                patient.getId()
        );
    }

    private void createRecord(Patient patient, UserAccount doctor, RecordType type, String description) {
        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        record.setType(type);
        record.setDescription(description);
        record.setCreatedBy(doctor.getUsername());

        recordRepo.save(record);
    }
}
