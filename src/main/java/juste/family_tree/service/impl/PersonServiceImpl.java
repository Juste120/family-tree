package juste.family_tree.service.impl;

import juste.family_tree.Mapper.PersonMapper;
import juste.family_tree.dtos.requests.PersonCreateDTO;
import juste.family_tree.dtos.requests.PersonUpdateDTO;
import juste.family_tree.dtos.responses.CountResponseDTO;
import juste.family_tree.dtos.responses.PersonDTO;
import juste.family_tree.dtos.responses.PersonSummaryDTO;
import juste.family_tree.dtos.responses.RelationshipDTO;
import juste.family_tree.entity.Person;
import juste.family_tree.exceptions.PersonNotFoundException;
import juste.family_tree.exceptions.RelationshipException;
import juste.family_tree.exceptions.ValidationException;
import juste.family_tree.repository.PersonRepository;
import juste.family_tree.service.PersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    @Override
    @Transactional
    public PersonDTO createPerson(PersonCreateDTO createDTO) {
        log.info("Creating person: {} {}", createDTO.firstName(), createDTO.lastName());

        Person person = personMapper.toEntity(createDTO);
        person.validate();

        Person saved = personRepository.save(person);
        log.info("Person created with ID: {}", saved.getId());

        return personMapper.toDTO(saved);
    }

    @Override
    public List<PersonSummaryDTO> getAllPersons() {
        log.debug("Fetching all persons");
        return personRepository.findAll().stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public PersonDTO getPersonById(Long id) {
        log.debug("Fetching person with ID: {}", id);
        Person person = findPersonOrThrow(id);
        return personMapper.toDTO(person);
    }

    @Override
    @Transactional
    public PersonDTO updatePerson(Long id, PersonUpdateDTO updateDTO) {
        log.info("Updating person with ID: {}", id);

        Person person = findPersonOrThrow(id);
        personMapper.updateEntityFromDTO(person, updateDTO);
        person.validate();

        Person updated = personRepository.save(person);
        log.info("Person updated: {}", updated.getFullName());

        return personMapper.toDTO(updated);
    }

    @Override
    @Transactional
    public void deletePerson(Long id) {
        log.info("Deleting person with ID: {}", id);

        if (!personRepository.existsById(id)) {
            throw new PersonNotFoundException(id);
        }

        personRepository.deleteById(id);
        log.info("Person deleted with ID: {}", id);
    }

    @Override
    public List<PersonSummaryDTO> findByLastName(String lastName) {
        log.debug("Searching persons with lastName: {}", lastName);
        return personRepository.findByLastName(lastName).stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public PersonDTO findByFirstNameAndLastName(String firstName, String lastName) {
        log.debug("Searching person: {} {}", firstName, lastName);
        return personRepository.findByFirstNameAndLastName(firstName, lastName)
                .map(personMapper::toDTO)
                .orElseThrow(() -> new PersonNotFoundException(
                        "Personne non trouvée: " + firstName + " " + lastName));
    }

    @Override
    @Transactional
    public RelationshipDTO addChild(Long parentId, Long childId) {
        log.info("Adding child relationship: parent={}, child={}", parentId, childId);

        if (parentId.equals(childId)) {
            throw new RelationshipException("Une personne ne peut pas être son propre parent");
        }

        Person parent = findPersonOrThrow(parentId);
        Person child = findPersonOrThrow(childId);

        // Vérifier que la relation n'existe pas déjà
        if (parent.getChildren().contains(child)) {
            throw new RelationshipException("Cette relation parent-enfant existe déjà");
        }

        // Vérifier la cohérence des âges
        if (parent.getBirthDate() != null && child.getBirthDate() != null) {
            if (parent.getBirthDate().isAfter(child.getBirthDate())) {
                throw new ValidationException("Le parent ne peut pas être né après l'enfant");
            }
        }

        parent.addChild(child);
        personRepository.save(parent);

        log.info("Child relationship added: {} is parent of {}",
                parent.getFullName(), child.getFullName());

        return personMapper.toRelationshipDTO(parent, child, "PARENT_OF");
    }

    @Override
    @Transactional
    public RelationshipDTO addSpouse(Long person1Id, Long person2Id) {
        log.info("Adding spouse relationship: person1={}, person2={}", person1Id, person2Id);

        if (person1Id.equals(person2Id)) {
            throw new RelationshipException("Une personne ne peut pas être son propre conjoint");
        }

        Person person1 = findPersonOrThrow(person1Id);
        Person person2 = findPersonOrThrow(person2Id);

        if (person1.getSpouses().contains(person2)) {
            throw new RelationshipException("Ces personnes sont déjà mariées");
        }

        person1.addSpouse(person2);
        personRepository.save(person1);

        log.info("Spouse relationship added: {} and {} are now married",
                person1.getFullName(), person2.getFullName());

        return personMapper.toRelationshipDTO(person1, person2, "MARRIED_TO");
    }

    @Override
    @Transactional
    public void removeChild(Long parentId, Long childId) {
        log.info("Removing child relationship: parent={}, child={}", parentId, childId);

        Person parent = findPersonOrThrow(parentId);
        Person child = findPersonOrThrow(childId);

        parent.removeChild(child);
        personRepository.save(parent);

        log.info("Child relationship removed");
    }

    @Override
    @Transactional
    public void removeSpouse(Long person1Id, Long person2Id) {
        log.info("Removing spouse relationship: person1={}, person2={}", person1Id, person2Id);

        Person person1 = findPersonOrThrow(person1Id);
        Person person2 = findPersonOrThrow(person2Id);

        person1.removeSpouse(person2);
        personRepository.save(person1);

        log.info("Spouse relationship removed");
    }

    @Override
    public List<PersonSummaryDTO> getDescendants(Long personId) {
        log.debug("Fetching descendants for person ID: {}", personId);
        return personRepository.findAllDescendants(personId).stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public List<PersonSummaryDTO> getAncestors(Long personId) {
        log.debug("Fetching ancestors for person ID: {}", personId);
        return personRepository.findAllAncestors(personId).stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public List<PersonSummaryDTO> getSiblings(Long personId) {
        log.debug("Fetching siblings for person ID: {}", personId);
        return personRepository.findSiblings(personId).stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public List<PersonSummaryDTO> getGrandchildren(Long personId) {
        log.debug("Fetching grandchildren for person ID: {}", personId);
        return personRepository.findGrandchildren(personId).stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public List<PersonSummaryDTO> getGrandparents(Long personId) {
        log.debug("Fetching grandparents for person ID: {}", personId);
        return personRepository.findGrandparents(personId).stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public CountResponseDTO countDescendants(Long personId) {
        log.debug("Counting descendants for person ID: {}", personId);
        Long count = personRepository.countDescendants(personId);
        return new CountResponseDTO(
                count,
                "descendants",
                "Nombre de descendants"
        );
    }

    @Override
    public List<PersonSummaryDTO> findRelationshipPath(Long person1Id, Long person2Id) {
        log.debug("Finding path between {} and {}", person1Id, person2Id);
        return personRepository.findShortestPath(person1Id, person2Id).stream()
                .map(personMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public CountResponseDTO countAllPersons() {
        log.debug("Counting all persons");
        long count = personRepository.count();
        return new CountResponseDTO(
                count,
                "total",
                "Nombre total de personnes"
        );
    }

    @Override
    public CountResponseDTO countAlivePersons() {
        log.debug("Counting alive persons");
        long count = personRepository.countByDeathDateIsNull();
        return new CountResponseDTO(
                count,
                "alive",
                "Nombre de personnes vivantes"
        );
    }

    /**
     * Méthode utilitaire pour récupérer une personne ou lancer une exception
     */
    private Person findPersonOrThrow(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new PersonNotFoundException(id));
    }
}