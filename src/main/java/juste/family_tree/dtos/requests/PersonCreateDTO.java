package juste.family_tree.dtos.requests;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import juste.family_tree.enums.Gender;

import java.time.LocalDate;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public record PersonCreateDTO(
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
        String lastName,

        @Past(message = "La date de naissance doit être dans le passé")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate birthDate,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate deathDate,

        @NotNull(message = "Le genre est obligatoire")
        Gender gender
) {
    // Validation personnalisée
    public PersonCreateDTO {
        if (deathDate != null && birthDate != null && deathDate.isBefore(birthDate)) {
            throw new IllegalArgumentException("La date de décès ne peut pas être avant la date de naissance");
        }
    }
}
