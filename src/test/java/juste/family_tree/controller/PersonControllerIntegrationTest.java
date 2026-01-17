package juste.family_tree.controller;
import com.fasterxml.jackson.databind.ObjectMapper;
import juste.family_tree.dtos.requests.PersonCreateDTO;
import juste.family_tree.dtos.responses.PersonDTO;
import juste.family_tree.enums.Gender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("PersonController Integration Tests")
class PersonControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/persons - Récupérer toutes les personnes")
    void getAllPersons_Success() throws Exception {
        mockMvc.perform(get("/api/v1/persons"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @DisplayName("POST /api/v1/persons - Créer une personne")
    void createPerson_Success() throws Exception {
        PersonCreateDTO createDTO = new PersonCreateDTO(
                "Alice",
                "Martin",
                LocalDate.of(1990, 5, 15),
                null,
                Gender.F
        );

        String jsonContent = objectMapper.writeValueAsString(createDTO);

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Martin"))
                .andExpect(jsonPath("$.fullName").value("Alice Martin"))
                .andExpect(jsonPath("$.gender").value("F"));
    }

    @Test
    @DisplayName("POST /api/v1/persons - Validation échoue (prénom vide)")
    void createPerson_ValidationFails() throws Exception {
        PersonCreateDTO invalidDTO = new PersonCreateDTO(
                "",  // ❌ Vide
                "Martin",
                LocalDate.of(1990, 5, 15),
                null,
                Gender.F
        );

        String jsonContent = objectMapper.writeValueAsString(invalidDTO);

        mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Erreur de validation des données"))
                .andExpect(jsonPath("$.errors.firstName").exists());
    }

    @Test
    @DisplayName("GET /api/v1/persons/{id} - Personne non trouvée")
    void getPersonById_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/persons/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("POST /api/v1/persons/{parentId}/children/{childId} - Ajouter relation")
    void addChild_Success() throws Exception {
        // Créer le parent
        PersonCreateDTO parentDTO = new PersonCreateDTO(
                "Parent",
                "Test",
                LocalDate.of(1970, 1, 1),
                null,
                Gender.M
        );

        MvcResult parentResult = mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(parentDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        PersonDTO parent = objectMapper.readValue(
                parentResult.getResponse().getContentAsString(),
                PersonDTO.class
        );

        // Créer l'enfant
        PersonCreateDTO childDTO = new PersonCreateDTO(
                "Child",
                "Test",
                LocalDate.of(2000, 1, 1),
                null,
                Gender.F
        );

        MvcResult childResult = mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(childDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        PersonDTO child = objectMapper.readValue(
                childResult.getResponse().getContentAsString(),
                PersonDTO.class
        );

        // Ajouter la relation
        mockMvc.perform(post("/api/v1/persons/" + parent.id() + "/children/" + child.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationType").value("PARENT_OF"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("GET /api/v1/persons/search - Recherche par nom")
    void searchByLastName_Success() throws Exception {
        mockMvc.perform(get("/api/v1/persons/search")
                        .param("lastName", "Dupont"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @DisplayName("DELETE /api/v1/persons/{id} - Supprimer une personne")
    void deletePerson_Success() throws Exception {
        // Créer une personne
        PersonCreateDTO createDTO = new PersonCreateDTO(
                "ToDelete",
                "Test",
                LocalDate.of(1990, 1, 1),
                null,
                Gender.M
        );

        MvcResult result = mockMvc.perform(post("/api/v1/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        PersonDTO created = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                PersonDTO.class
        );

        // Supprimer
        mockMvc.perform(delete("/api/v1/persons/" + created.id()))
                .andExpect(status().isNoContent());

        // Vérifier qu'elle n'existe plus
        mockMvc.perform(get("/api/v1/persons/" + created.id()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/v1/persons/health - Health check")
    void healthCheck_Success() throws Exception {
        mockMvc.perform(get("/api/v1/persons/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("running")));
    }
}
