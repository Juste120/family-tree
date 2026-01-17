package juste.family_tree.Mapper;
import juste.family_tree.dtos.requests.PersonCreateDTO;
import juste.family_tree.dtos.requests.PersonUpdateDTO;
import juste.family_tree.dtos.responses.CountResponseDTO;
import juste.family_tree.dtos.responses.PersonDTO;
import juste.family_tree.dtos.responses.PersonSummaryDTO;
import juste.family_tree.dtos.responses.RelationshipDTO;
import juste.family_tree.entity.Person;
import juste.family_tree.enums.RelationType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@Component
public class PersonMapper {

    /**
     * Convertit une Entity Person en PersonDTO complet
     */
    public PersonDTO toDTO(Person person) {
        if (person == null) {
            return null;
        }

        return new PersonDTO(
                person.getId(),
                person.getFirstName(),
                person.getLastName(),
                person.getBirthDate(),
                person.getDeathDate(),
                person.getGender(),
                person.getAge(),
                person.getFullName(),
                person.isAlive(),
                toSummaryDTOSet(person.getChildren()),
                toSummaryDTOSet(person.getParents()),
                toSummaryDTOSet(person.getSpouses())
        );
    }

    /**
     * Convertit une Entity Person en PersonSummaryDTO (sans relations)
     */
    public PersonSummaryDTO toSummaryDTO(Person person) {
        if (person == null) {
            return null;
        }

        return new PersonSummaryDTO(
                person.getId(),
                person.getFirstName(),
                person.getLastName(),
                person.getFullName(),
                person.getBirthDate(),
                person.getDeathDate(),
                person.getAge(),
                person.getGender(),
                person.isAlive()
        );
    }

    /**
     * Convertit un Set de Person en Set de PersonSummaryDTO
     */
    public Set<PersonSummaryDTO> toSummaryDTOSet(Set<Person> persons) {
        if (persons == null || persons.isEmpty()) {
            return Collections.emptySet();
        }

        return persons.stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toSet());
    }

    /**
     * Convertit un PersonCreateDTO en Entity Person
     */
    public Person toEntity(PersonCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        return Person.builder()
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .birthDate(dto.birthDate())
                .deathDate(dto.deathDate())
                .gender(dto.gender())
                .build();
    }

    /**
     * Met à jour une Entity Person avec les données d'un PersonUpdateDTO
     * Ne modifie que les champs non-null
     */
    public void updateEntityFromDTO(Person person, PersonUpdateDTO dto) {
        if (dto == null || person == null) {
            return;
        }

        if (dto.firstName() != null) {
            person.setFirstName(dto.firstName());
        }

        if (dto.lastName() != null) {
            person.setLastName(dto.lastName());
        }

        if (dto.birthDate() != null) {
            person.setBirthDate(dto.birthDate());
        }

        // DeathDate peut être null (pour "ressusciter" quelqu'un)
        person.setDeathDate(dto.deathDate());

        if (dto.gender() != null) {
            person.setGender(dto.gender());
        }
    }

    /**
     * Crée un RelationshipDTO pour une relation créée
     */
    public RelationshipDTO toRelationshipDTO(Person person1, Person person2, String relationType) {
        if (person1 == null || person2 == null) {
            return null;
        }

        String message = buildRelationshipMessage(person1, person2, relationType);

        return new RelationshipDTO(
                person1.getId(),
                message,
                toSummaryDTO(person1),
                toSummaryDTO(person2),
                relationType
        );
    }

    /**
     * Construit un message descriptif pour une relation
     */
    private String buildRelationshipMessage(Person person1, Person person2, String relationType) {
        String fullName1 = person1.getFullName();
        String fullName2 = person2.getFullName();

        try {
            RelationType type = RelationType.valueOf(relationType);
            return type.formatMessage(fullName1, fullName2);
        } catch (IllegalArgumentException e) {
            return "Relation " + relationType + " créée entre " + fullName1 + " et " + fullName2;
        }
    }

    /**
     * Crée un CountResponseDTO
     */
    public CountResponseDTO toCountResponseDTO(Long count, String type, String description) {
        return new CountResponseDTO(count, type, description);
    }
}
