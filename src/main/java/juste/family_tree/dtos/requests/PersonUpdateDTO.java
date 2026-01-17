package juste.family_tree.dtos.requests;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Size;
import juste.family_tree.enums.Gender;

import java.time.LocalDate;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public record PersonUpdateDTO(
        @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
        String firstName,

        @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
        String lastName,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate birthDate,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate deathDate,

        Gender gender
) {}
