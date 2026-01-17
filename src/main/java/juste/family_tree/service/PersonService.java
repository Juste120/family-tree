package juste.family_tree.service;

import juste.family_tree.dtos.requests.PersonCreateDTO;
import juste.family_tree.dtos.requests.PersonUpdateDTO;
import juste.family_tree.dtos.responses.CountResponseDTO;
import juste.family_tree.dtos.responses.PersonDTO;
import juste.family_tree.dtos.responses.PersonSummaryDTO;
import juste.family_tree.dtos.responses.RelationshipDTO;

import java.util.List;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public interface PersonService {

    // ========== CRUD Operations ==========

    /**
     * Crée une nouvelle personne
     */
    PersonDTO createPerson(PersonCreateDTO createDTO);

    /**
     * Récupère toutes les personnes (version simplifiée)
     */
    List<PersonSummaryDTO> getAllPersons();

    /**
     * Récupère une personne complète par son ID
     */
    PersonDTO getPersonById(Long id);

    /**
     * Met à jour une personne
     */
    PersonDTO updatePerson(Long id, PersonUpdateDTO updateDTO);

    /**
     * Supprime une personne
     */
    void deletePerson(Long id);

    // ========== Search Operations ==========

    /**
     * Recherche des personnes par nom de famille
     */
    List<PersonSummaryDTO> findByLastName(String lastName);

    /**
     * Recherche des personnes par prénom et nom
     */
    PersonDTO findByFirstNameAndLastName(String firstName, String lastName);

    // ========== Relationship Operations ==========

    /**
     * Ajoute une relation parent-enfant
     */
    RelationshipDTO addChild(Long parentId, Long childId);

    /**
     * Ajoute une relation de mariage
     */
    RelationshipDTO addSpouse(Long person1Id, Long person2Id);

    /**
     * Retire une relation parent-enfant
     */
    void removeChild(Long parentId, Long childId);

    /**
     * Retire une relation de mariage
     */
    void removeSpouse(Long person1Id, Long person2Id);

    // ========== Family Tree Navigation ==========

    /**
     * Récupère tous les descendants d'une personne
     */
    List<PersonSummaryDTO> getDescendants(Long personId);

    /**
     * Récupère tous les ancêtres d'une personne
     */
    List<PersonSummaryDTO> getAncestors(Long personId);

    /**
     * Récupère les frères et sœurs d'une personne
     */
    List<PersonSummaryDTO> getSiblings(Long personId);

    /**
     * Récupère les petits-enfants
     */
    List<PersonSummaryDTO> getGrandchildren(Long personId);

    /**
     * Récupère les grands-parents
     */
    List<PersonSummaryDTO> getGrandparents(Long personId);

    /**
     * Compte le nombre de descendants
     */
    CountResponseDTO countDescendants(Long personId);

    /**
     * Trouve le chemin le plus court entre deux personnes
     */
    List<PersonSummaryDTO> findRelationshipPath(Long person1Id, Long person2Id);

    // ========== Statistics ==========

    /**
     * Compte le nombre total de personnes
     */
    CountResponseDTO countAllPersons();

    /**
     * Compte les personnes vivantes
     */
    CountResponseDTO countAlivePersons();
}
