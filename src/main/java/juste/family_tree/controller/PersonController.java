package juste.family_tree.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import juste.family_tree.dtos.requests.PersonCreateDTO;
import juste.family_tree.dtos.requests.PersonUpdateDTO;
import juste.family_tree.dtos.responses.CountResponseDTO;
import juste.family_tree.dtos.responses.PersonDTO;
import juste.family_tree.dtos.responses.PersonSummaryDTO;
import juste.family_tree.dtos.responses.RelationshipDTO;
import juste.family_tree.service.PersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@RestController
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
@Tag(name = "Person", description = "API de gestion des personnes")
public class PersonController {

    private final PersonService personService;

    // ========== CRUD Operations ==========

    @Operation(summary = "Récupérer toutes les personnes")
    @GetMapping
    public ResponseEntity<List<PersonSummaryDTO>> getAllPersons() {
        log.info("GET /api/v1/persons - Fetching all persons");
        List<PersonSummaryDTO> persons = personService.getAllPersons();
        return ResponseEntity.ok(persons);
    }

    @Operation(summary = "Récupérer une personne par ID")
    @GetMapping("/{id}")
    public ResponseEntity<PersonDTO> getPersonById(@PathVariable Long id) {
        log.info("GET /api/v1/persons/{} - Fetching person", id);
        PersonDTO person = personService.getPersonById(id);
        return ResponseEntity.ok(person);
    }

    @Operation(summary = "Créer une nouvelle personne")
    @PostMapping
    public ResponseEntity<PersonDTO> createPerson(
            @Valid @RequestBody PersonCreateDTO createDTO) {
        log.info("POST /api/v1/persons - Creating person");
        PersonDTO created = personService.createPerson(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Mettre à jour une personne")
    @PutMapping("/{id}")
    public ResponseEntity<PersonDTO> updatePerson(
            @PathVariable Long id,
            @Valid @RequestBody PersonUpdateDTO updateDTO) {
        log.info("PUT /api/v1/persons/{} - Updating person", id);
        PersonDTO updated = personService.updatePerson(id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Mise à jour partielle d'une personne")
    @PatchMapping("/{id}")
    public ResponseEntity<PersonDTO> patchPerson(
            @PathVariable Long id,
            @RequestBody PersonUpdateDTO updateDTO) {
        log.info("PATCH /api/v1/persons/{} - Partial update", id);
        PersonDTO updated = personService.updatePerson(id, updateDTO);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Supprimer une personne")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long id) {
        log.info("DELETE /api/v1/persons/{} - Deleting person", id);
        personService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Search Operations ==========

    @Operation(summary = "Rechercher par nom de famille")
    @GetMapping("/search")
    public ResponseEntity<List<PersonSummaryDTO>> searchByLastName(
            @RequestParam String lastName) {
        log.info("GET /api/v1/persons/search?lastName={}", lastName);
        List<PersonSummaryDTO> persons = personService.findByLastName(lastName);
        return ResponseEntity.ok(persons);
    }

    @Operation(summary = "Rechercher par prénom et nom")
    @GetMapping("/search/full")
    public ResponseEntity<PersonDTO> searchByFullName(
            @RequestParam String firstName,
            @RequestParam String lastName) {
        log.info("GET /api/v1/persons/search/full?firstName={}&lastName={}",
                firstName, lastName);
        PersonDTO person = personService.findByFirstNameAndLastName(firstName, lastName);
        return ResponseEntity.ok(person);
    }

    // ========== Relationship Operations ==========

    @Operation(summary = "Ajouter une relation parent-enfant")
    @PostMapping("/{parentId}/children/{childId}")
    public ResponseEntity<RelationshipDTO> addChild(
            @PathVariable Long parentId,
            @PathVariable Long childId) {
        log.info("POST /api/v1/persons/{}/children/{}", parentId, childId);
        RelationshipDTO relationship = personService.addChild(parentId, childId);
        return ResponseEntity.ok(relationship);
    }

    @Operation(summary = "Retirer une relation parent-enfant")
    @DeleteMapping("/{parentId}/children/{childId}")
    public ResponseEntity<Void> removeChild(
            @PathVariable Long parentId,
            @PathVariable Long childId) {
        log.info("DELETE /api/v1/persons/{}/children/{}", parentId, childId);
        personService.removeChild(parentId, childId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Ajouter une relation de mariage")
    @PostMapping("/{person1Id}/spouse/{person2Id}")
    public ResponseEntity<RelationshipDTO> addSpouse(
            @PathVariable Long person1Id,
            @PathVariable Long person2Id) {
        log.info("POST /api/v1/persons/{}/spouse/{}", person1Id, person2Id);
        RelationshipDTO relationship = personService.addSpouse(person1Id, person2Id);
        return ResponseEntity.ok(relationship);
    }

    @Operation(summary = "Retirer une relation de mariage")
    @DeleteMapping("/{person1Id}/spouse/{person2Id}")
    public ResponseEntity<Void> removeSpouse(
            @PathVariable Long person1Id,
            @PathVariable Long person2Id) {
        log.info("DELETE /api/v1/persons/{}/spouse/{}", person1Id, person2Id);
        personService.removeSpouse(person1Id, person2Id);
        return ResponseEntity.noContent().build();
    }

    // ========== Family Tree Navigation ==========

    @Operation(summary = "Obtenir tous les descendants")
    @GetMapping("/{id}/descendants")
    public ResponseEntity<List<PersonSummaryDTO>> getDescendants(@PathVariable Long id) {
        log.info("GET /api/v1/persons/{}/descendants", id);
        List<PersonSummaryDTO> descendants = personService.getDescendants(id);
        return ResponseEntity.ok(descendants);
    }

    @Operation(summary = "Obtenir tous les ancêtres")
    @GetMapping("/{id}/ancestors")
    public ResponseEntity<List<PersonSummaryDTO>> getAncestors(@PathVariable Long id) {
        log.info("GET /api/v1/persons/{}/ancestors", id);
        List<PersonSummaryDTO> ancestors = personService.getAncestors(id);
        return ResponseEntity.ok(ancestors);
    }

    @Operation(summary = "Obtenir les frères et sœurs")
    @GetMapping("/{id}/siblings")
    public ResponseEntity<List<PersonSummaryDTO>> getSiblings(@PathVariable Long id) {
        log.info("GET /api/v1/persons/{}/siblings", id);
        List<PersonSummaryDTO> siblings = personService.getSiblings(id);
        return ResponseEntity.ok(siblings);
    }

    @Operation(summary = "Obtenir les petits-enfants")
    @GetMapping("/{id}/grandchildren")
    public ResponseEntity<List<PersonSummaryDTO>> getGrandchildren(@PathVariable Long id) {
        log.info("GET /api/v1/persons/{}/grandchildren", id);
        List<PersonSummaryDTO> grandchildren = personService.getGrandchildren(id);
        return ResponseEntity.ok(grandchildren);
    }

    @Operation(summary = "Obtenir les grands-parents")
    @GetMapping("/{id}/grandparents")
    public ResponseEntity<List<PersonSummaryDTO>> getGrandparents(@PathVariable Long id) {
        log.info("GET /api/v1/persons/{}/grandparents", id);
        List<PersonSummaryDTO> grandparents = personService.getGrandparents(id);
        return ResponseEntity.ok(grandparents);
    }

    @Operation(summary = "Compter les descendants")
    @GetMapping("/{id}/descendants/count")
    public ResponseEntity<CountResponseDTO> countDescendants(@PathVariable Long id) {
        log.info("GET /api/v1/persons/{}/descendants/count", id);
        CountResponseDTO count = personService.countDescendants(id);
        return ResponseEntity.ok(count);
    }

    @Operation(summary = "Trouver le chemin entre deux personnes")
    @GetMapping("/path")
    public ResponseEntity<List<PersonSummaryDTO>> findPath(
            @RequestParam Long from,
            @RequestParam Long to) {
        log.info("GET /api/v1/persons/path?from={}&to={}", from, to);
        List<PersonSummaryDTO> path = personService.findRelationshipPath(from, to);
        return ResponseEntity.ok(path);
    }

    // ========== Statistics ==========

    @Operation(summary = "Compter toutes les personnes")
    @GetMapping("/stats/count")
    public ResponseEntity<CountResponseDTO> countAllPersons() {
        log.info("GET /api/v1/persons/stats/count");
        CountResponseDTO count = personService.countAllPersons();
        return ResponseEntity.ok(count);
    }

    @Operation(summary = "Compter les personnes vivantes")
    @GetMapping("/stats/alive")
    public ResponseEntity<CountResponseDTO> countAlivePersons() {
        log.info("GET /api/v1/persons/stats/alive");
        CountResponseDTO count = personService.countAlivePersons();
        return ResponseEntity.ok(count);
    }

    // ========== Health Check ==========

    @Operation(summary = "Health check endpoint")
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Family Tree API is running");
    }
}
