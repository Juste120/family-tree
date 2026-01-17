package juste.family_tree.repository;

import juste.family_tree.entity.Person;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@Repository
public interface PersonRepository extends Neo4jRepository<Person, Long> {

    // ========== Méthodes dérivées (Spring Data) ==========

    /**
     * Trouve toutes les personnes par nom de famille
     */
    List<Person> findByLastName(String lastName);

    /**
     * Trouve une personne par prénom et nom
     */
    Optional<Person> findByFirstNameAndLastName(String firstName, String lastName);

    /**
     * Compte les personnes vivantes (pas de date de décès)
     */
    long countByDeathDateIsNull();

    // ========== Requêtes Cypher personnalisées ==========

    /**
     * Trouve tous les descendants (récursif)
     */
    @Query("""
            MATCH (p:Person)-[:PARENT_OF*]->(descendant:Person)
            WHERE id(p) = $personId
            RETURN descendant
            """)
    List<Person> findAllDescendants(@Param("personId") Long personId);

    /**
     * Trouve tous les ancêtres (récursif)
     */
    @Query("""
            MATCH (ancestor:Person)-[:PARENT_OF*]->(p:Person)
            WHERE id(p) = $personId
            RETURN ancestor
            """)
    List<Person> findAllAncestors(@Param("personId") Long personId);

    /**
     * Trouve les frères et sœurs (même parents)
     */
    @Query("""
            MATCH (p:Person)<-[:PARENT_OF]-(parent:Person)-[:PARENT_OF]->(sibling:Person)
            WHERE id(p) = $personId AND id(p) <> id(sibling)
            RETURN DISTINCT sibling
            """)
    List<Person> findSiblings(@Param("personId") Long personId);

    /**
     * Trouve les petits-enfants (2 niveaux)
     */
    @Query("""
            MATCH (p:Person)-[:PARENT_OF]->(:Person)-[:PARENT_OF]->(grandchild:Person)
            WHERE id(p) = $personId
            RETURN grandchild
            """)
    List<Person> findGrandchildren(@Param("personId") Long personId);

    /**
     * Trouve les grands-parents (2 niveaux)
     */
    @Query("""
            MATCH (grandparent:Person)-[:PARENT_OF]->(:Person)-[:PARENT_OF]->(p:Person)
            WHERE id(p) = $personId
            RETURN grandparent
            """)
    List<Person> findGrandparents(@Param("personId") Long personId);

    /**
     * Compte le nombre de descendants
     */
    @Query("""
            MATCH (p:Person)-[:PARENT_OF*]->(descendant:Person)
            WHERE id(p) = $personId
            RETURN count(descendant)
            """)
    Long countDescendants(@Param("personId") Long personId);

    /**
     * Trouve le chemin le plus court entre deux personnes
     */
    @Query("""
            MATCH path = shortestPath((p1:Person)-[*]-(p2:Person))
            WHERE id(p1) = $person1Id AND id(p2) = $person2Id
            RETURN nodes(path)
            """)
    List<Person> findShortestPath(
            @Param("person1Id") Long person1Id,
            @Param("person2Id") Long person2Id
    );

    /**
     * Trouve les cousins (enfants des frères/sœurs des parents)
     */
    @Query("""
            MATCH (p:Person)<-[:PARENT_OF]-(parent:Person)<-[:PARENT_OF]-(grandparent:Person)-[:PARENT_OF]->(uncle:Person)
            WHERE id(p) = $personId AND id(parent) <> id(uncle)
            MATCH (uncle)-[:PARENT_OF]->(cousin:Person)
            RETURN DISTINCT cousin
            """)
    List<Person> findCousins(@Param("personId") Long personId);

    /**
     * Trouve les personnes sans enfants
     */
    @Query("""
            MATCH (p:Person)
            WHERE NOT (p)-[:PARENT_OF]->()
            RETURN p
            """)
    List<Person> findPersonsWithoutChildren();

    /**
     * Trouve les personnes sans parents enregistrés
     */
    @Query("""
            MATCH (p:Person)
            WHERE NOT (p)<-[:PARENT_OF]-()
            RETURN p
            """)
    List<Person> findPersonsWithoutParents();

    /**
     * Trouve l'ancêtre commun le plus proche de deux personnes
     */
    @Query("""
            MATCH (p1:Person)<-[:PARENT_OF*]-(common:Person)-[:PARENT_OF*]->(p2:Person)
            WHERE id(p1) = $person1Id AND id(p2) = $person2Id
            RETURN common
            ORDER BY length(path) ASC
            LIMIT 1
            """)
    Optional<Person> findCommonAncestor(
            @Param("person1Id") Long person1Id,
            @Param("person2Id") Long person2Id
    );

    /**
     * Compte le nombre de générations dans l'arbre (profondeur maximale)
     */
    @Query("""
            MATCH path = (root:Person)-[:PARENT_OF*]->(leaf:Person)
            WHERE NOT (leaf)-[:PARENT_OF]->()
            RETURN max(length(path)) as maxDepth
            """)
    Long findMaxGenerations();

    /**
     * Trouve la personne avec le plus de descendants
     */
    @Query("""
            MATCH (p:Person)-[:PARENT_OF*]->(descendant:Person)
            WITH p, count(descendant) as descendants
            RETURN p
            ORDER BY descendants DESC
            LIMIT 1
            """)
    Optional<Person> findPersonWithMostDescendants();
}
