package com.example.journal.system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    @Pattern(
            regexp = "^\\d{8}-?\\d{4}$",
            message = "Invalid personal number (format: YYYYMMDDXXXX)")
    private String personalNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(unique = true)
    @Email(message = "Invalid email format")
    private String email;

    @Pattern(
            regexp = "^(?:\\+46|0)[0-9]{7,12}$",
            message = "Invalid phone number format")
    private String phone;

    @OneToMany(
            mappedBy = "patient",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<MedicalRecord> journal = new ArrayList<>();
}
