package juste.family_tree.entity;

import juste.family_tree.enums.Gender;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import lombok.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@Node("Person")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Person {

    @Id
    @GeneratedValue
    private Long id;

    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private LocalDate deathDate;
    private Gender gender;

    /**
     * Relations sortantes : les enfants de cette personne
     */
    @Relationship(type = "PARENT_OF", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private Set<Person> children = new HashSet<>();

    /**
     * Relations entrantes : les parents de cette personne
     */
    @Relationship(type = "PARENT_OF", direction = Relationship.Direction.INCOMING)
    @Builder.Default
    private Set<Person> parents = new HashSet<>();

    /**
     * Relations bidirectionnelles : conjoints
     */
    @Relationship(type = "MARRIED_TO")
    @Builder.Default
    private Set<Person> spouses = new HashSet<>();

    /**
     * Ajoute un enfant et établit la relation bidirectionnelle
     */
    public void addChild(Person child) {
        if (child != null) {
            this.children.add(child);
            child.getParents().add(this);
        }
    }

    /**
     * Retire un enfant et supprime la relation
     */
    public void removeChild(Person child) {
        if (child != null) {
            this.children.remove(child);
            child.getParents().remove(this);
        }
    }

    /**
     * Ajoute un conjoint (relation bidirectionnelle)
     */
    public void addSpouse(Person spouse) {
        if (spouse != null) {
            this.spouses.add(spouse);
            spouse.getSpouses().add(this);
        }
    }

    /**
     * Retire un conjoint
     */
    public void removeSpouse(Person spouse) {
        if (spouse != null) {
            this.spouses.remove(spouse);
            spouse.getSpouses().remove(this);
        }
    }

    /**
     * Calcule l'âge en années
     */
    public Integer getAge() {
        if (birthDate == null) return null;

        LocalDate endDate = deathDate != null ? deathDate : LocalDate.now();
        return Period.between(birthDate, endDate).getYears();
    }

    /**
     * Retourne le nom complet
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Vérifie si la personne est vivante
     */
    public boolean isAlive() {
        return deathDate == null;
    }

    /**
     * Validation métier : vérifie la cohérence des dates
     */
    public void validate() {
        if (deathDate != null && birthDate != null && deathDate.isBefore(birthDate)) {
            throw new IllegalStateException("La date de décès ne peut pas être avant la date de naissance");
        }

        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            throw new IllegalStateException("La date de naissance ne peut pas être dans le futur");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Person{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", birthDate=" + birthDate +
                ", gender=" + gender +
                '}';
    }
}
