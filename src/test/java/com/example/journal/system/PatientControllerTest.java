package com.example.journal.system;


import com.example.journal.system.controller.PatientController;
import com.example.journal.system.dto.PatientResponseDTO;
import com.example.journal.system.entity.Gender;
import com.example.journal.system.service.PatientService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PatientController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientService patientService;

    @Test
    @DisplayName("Test that get patient returns response 200")
    void getPatientByIdReturns200() throws Exception {
        UUID id = UUID.randomUUID();

        PatientResponseDTO dto = new PatientResponseDTO(
                id,
                "199001011234",
                "Anna Andersson",
                Gender.FEMALE,
                "anna@email.com",
                "0765432199",
                List.of()
        );

        when(patientService.getPatientById(id)).thenReturn(dto);

        mockMvc.perform(get("/api/patients/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Anna Andersson"));
    }

    @Test
    @DisplayName("Test that create patient returns response 201")
    void createPatientReturns201() throws Exception {
        UUID id = UUID.randomUUID();

        PatientResponseDTO response = new PatientResponseDTO(
                id,
                "199001011234",
                "Anna Andersson",
                Gender.FEMALE,
                "anna@email.com",
                "0765432199",
                List.of()
        );

        when(patientService.createPatient(any())).thenReturn(response);

        String json = """
        {
          "personalNumber": "199001011234",
          "name": "Anna Andersson",
          "gender": "FEMALE",
          "email": "anna@email.com",
          "phone": "0765432199"
        }
        """;

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Anna Andersson"));
    }
}