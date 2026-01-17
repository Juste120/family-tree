package juste.family_tree;
import juste.family_tree.Mapper.PersonMapper;
import juste.family_tree.dtos.requests.PersonCreateDTO;
import juste.family_tree.dtos.responses.CountResponseDTO;
import juste.family_tree.dtos.responses.PersonDTO;
import juste.family_tree.dtos.responses.RelationshipDTO;
import juste.family_tree.entity.Person;
import juste.family_tree.enums.Gender;
import juste.family_tree.exceptions.PersonNotFoundException;
import juste.family_tree.exceptions.RelationshipException;
import juste.family_tree.repository.PersonRepository;
import juste.family_tree.service.impl.PersonServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PersonService Tests")
class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PersonMapper personMapper;

    @InjectMocks
    private PersonServiceImpl personService;

    private Person testPerson;
    private PersonDTO testPersonDTO;
    private PersonCreateDTO testCreateDTO;

    @BeforeEach
    void setUp() {
        testPerson = Person.builder()
                .id(1L)
                .firstName("Jean")
                .lastName("Dupont")
                .birthDate(LocalDate.of(1970, 1, 1))
                .gender(Gender.M)
                .build();

        testPersonDTO = new PersonDTO(
                1L, "Jean", "Dupont",
                LocalDate.of(1970, 1, 1), null,
                Gender.M, 56, "Jean Dupont", true,
                Set.of(), Set.of(), Set.of()
        );

        testCreateDTO = new PersonCreateDTO(
                "Jean", "Dupont",
                LocalDate.of(1970, 1, 1),
                null, Gender.M
        );
    }

    @Test
    @DisplayName("Créer une personne - Succès")
    void createPerson_Success() {
        // Given
        when(personMapper.toEntity(testCreateDTO)).thenReturn(testPerson);
        when(personRepository.save(any(Person.class))).thenReturn(testPerson);
        when(personMapper.toDTO(testPerson)).thenReturn(testPersonDTO);

        // When
        PersonDTO result = personService.createPerson(testCreateDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.firstName()).isEqualTo("Jean");
        verify(personRepository, times(1)).save(any(Person.class));
    }

    @Test
    @DisplayName("Récupérer une personne par ID - Succès")
    void getPersonById_Success() {
        // Given
        when(personRepository.findById(1L)).thenReturn(Optional.of(testPerson));
        when(personMapper.toDTO(testPerson)).thenReturn(testPersonDTO);

        // When
        PersonDTO result = personService.getPersonById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        verify(personRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Récupérer une personne par ID - Non trouvée")
    void getPersonById_NotFound() {
        // Given
        when(personRepository.findById(999L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> personService.getPersonById(999L))
                .isInstanceOf(PersonNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("Ajouter une relation parent-enfant - Succès")
    void addChild_Success() {
        // Given
        Person child = Person.builder()
                .id(2L)
                .firstName("Marie")
                .lastName("Dupont")
                .birthDate(LocalDate.of(2000, 1, 1))
                .gender(Gender.F)
                .build();

        when(personRepository.findById(1L)).thenReturn(Optional.of(testPerson));
        when(personRepository.findById(2L)).thenReturn(Optional.of(child));
        when(personRepository.save(any(Person.class))).thenReturn(testPerson);

        RelationshipDTO relationshipDTO = new RelationshipDTO(
                1L, "message", null, null, "PARENT_OF"
        );
        when(personMapper.toRelationshipDTO(any(), any(), any()))
                .thenReturn(relationshipDTO);

        // When
        RelationshipDTO result = personService.addChild(1L, 2L);

        // Then
        assertThat(result).isNotNull();
        verify(personRepository, times(1)).save(testPerson);
    }

    @Test
    @DisplayName("Ajouter relation parent-enfant - Même personne")
    void addChild_SamePerson() {
        // When/Then
        assertThatThrownBy(() -> personService.addChild(1L, 1L))
                .isInstanceOf(RelationshipException.class)
                .hasMessageContaining("propre parent");
    }

    @Test
    @DisplayName("Supprimer une personne - Succès")
    void deletePerson_Success() {
        // Given
        when(personRepository.existsById(1L)).thenReturn(true);
        doNothing().when(personRepository).deleteById(1L);

        // When
        personService.deletePerson(1L);

        // Then
        verify(personRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Compter les descendants")
    void countDescendants_Success() {
        // Given
        when(personRepository.countDescendants(1L)).thenReturn(5L);

        // When
        CountResponseDTO result = personService.countDescendants(1L);

        // Then
        assertThat(result.count()).isEqualTo(5L);
        assertThat(result.type()).isEqualTo("descendants");
    }
}