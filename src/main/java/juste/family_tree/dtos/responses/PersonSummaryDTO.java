package juste.family_tree.dtos.responses;

import com.fasterxml.jackson.annotation.JsonFormat;
import juste.family_tree.enums.Gender;

import java.time.LocalDate;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public record PersonSummaryDTO(
        Long id,
        String firstName,
        String lastName,
        String fullName,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate birthDate,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate deathDate,

        Integer age,
        Gender gender,
        Boolean isAlive
) {}
