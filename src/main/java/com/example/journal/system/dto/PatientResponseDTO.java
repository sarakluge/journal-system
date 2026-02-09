package com.example.journal.system.dto;

import com.example.journal.system.entity.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponseDTO {

    private UUID id;
    private String personalNumber;
    private String name;
    private Gender gender;
    private String email;
    private String phone;
    private List<MedicalRecordResponseDTO> journal;

}
