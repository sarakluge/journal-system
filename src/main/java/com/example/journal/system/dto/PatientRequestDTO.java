package com.example.journal.system.dto;

import com.example.journal.system.entity.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PatientRequestDTO {

    @NotBlank(message = "Personal number cannot be blank")
    @Pattern(
            regexp = "^\\d{8}-?\\d{4}$",
            message = "Invalid personal number (format: YYYYMMDDXXXX)")
    private String personalNumber;

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(
            regexp = "^(?:\\+46|0)[0-9]{7,12}$",
            message = "Invalid phone format")
    private String phone;

}
