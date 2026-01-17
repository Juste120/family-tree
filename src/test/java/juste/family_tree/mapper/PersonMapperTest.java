package juste.family_tree.mapper;
import juste.family_tree.Mapper.PersonMapper;
import juste.family_tree.dtos.requests.PersonCreateDTO;
import juste.family_tree.dtos.requests.PersonUpdateDTO;
import juste.family_tree.dtos.responses.PersonDTO;
import juste.family_tree.dtos.responses.PersonSummaryDTO;
import juste.family_tree.entity.Person;
import juste.family_tree.enums.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@DisplayName("PersonMapper Tests")
class PersonMapperTest {

    private PersonMapper personMapper;
    private Person testPerson;

    @BeforeEach
    void setUp() {
        personMapper = new PersonMapper();

        testPerson = Person.builder()
                .id(1L)
                .firstName("Jean")
                .lastName("Dupont")
                .birthDate(LocalDate.of(1970, 1, 1))
                .deathDate(null)
                .gender(Gender.M)
                .children(new HashSet<>())
                .parents(new HashSet<>())
                .spouses(new HashSet<>())
                .build();
    }

    @Test
    @DisplayName("Mapper Entity vers DTO")
    void toDTO_Success() {
        // When
        PersonDTO result = personMapper.toDTO(testPerson);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.firstName()).isEqualTo("Jean");
        assertThat(result.lastName()).isEqualTo("Dupont");
        assertThat(result.fullName()).isEqualTo("Jean Dupont");
        assertThat(result.isAlive()).isTrue();
    }

    @Test
    @DisplayName("Mapper Entity vers SummaryDTO")
    void toSummaryDTO_Success() {
        // When
        PersonSummaryDTO result = personMapper.toSummaryDTO(testPerson);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.fullName()).isEqualTo("Jean Dupont");
    }

    @Test
    @DisplayName("Mapper CreateDTO vers Entity")
    void toEntity_Success() {
        // Given
        PersonCreateDTO createDTO = new PersonCreateDTO(
                "Alice", "Martin",
                LocalDate.of(1990, 5, 15),
                null, Gender.F
        );

        // When
        Person result = personMapper.toEntity(createDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("Alice");
        assertThat(result.getLastName()).isEqualTo("Martin");
        assertThat(result.getGender()).isEqualTo(Gender.F);
    }

    @Test
    @DisplayName("Mapper null retourne null")
    void toDTO_NullInput() {
        // When
        PersonDTO result = personMapper.toDTO(null);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Mettre à jour Entity depuis UpdateDTO")
    void updateEntityFromDTO_Success() {
        // Given
        PersonUpdateDTO updateDTO = new PersonUpdateDTO(
                "Jean-Pierre", null, null, null, null
        );

        // When
        personMapper.updateEntityFromDTO(testPerson, updateDTO);

        // Then
        assertThat(testPerson.getFirstName()).isEqualTo("Jean-Pierre");
        assertThat(testPerson.getLastName()).isEqualTo("Dupont"); // Inchangé
    }
}