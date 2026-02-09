package com.example.journal.system.dto;

import com.example.journal.system.entity.RecordType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordRequestDTO {

    @NotNull(message = "Record type cannot be null")
    private RecordType type;

    @NotBlank(message = "Description cannot be empty")
    private String description;

}
