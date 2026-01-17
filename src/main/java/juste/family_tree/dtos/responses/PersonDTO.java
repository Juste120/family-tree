package juste.family_tree.dtos.responses;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import juste.family_tree.enums.Gender;

import java.time.LocalDate;
import java.util.Set;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public record PersonDTO(
        Long id,

        @NotBlank(message = "Le prénom est obligatoire")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        String lastName,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate birthDate,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate deathDate,

        Gender gender,
        Integer age,
        String fullName,
        Boolean isAlive,
        Set<PersonSummaryDTO> children,
        Set<PersonSummaryDTO> parents,
        Set<PersonSummaryDTO> spouses
) {
    public PersonDTO {
        if (children == null) children = Set.of();
        if (parents == null) parents = Set.of();
        if (spouses == null) spouses = Set.of();
    }
}
