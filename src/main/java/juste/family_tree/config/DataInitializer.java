package juste.family_tree.config;

import juste.family_tree.entity.Person;
import juste.family_tree.enums.Gender;
import juste.family_tree.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private final PersonRepository personRepository;

    @Override
    public void run(String... args) {
        long count = personRepository.count();
        if (count > 0) {
            log.info("Base de données déjà initialisée avec {} personnes", count);
            return;
        }

        log.info("=== Initialisation de la base de données ===");

        // Génération 1 : Les grands-parents
        Person grandpaJean = createAndSave(
                "Jean", "Dupont",
                LocalDate.of(1940, 3, 15),
                LocalDate.of(2015, 8, 20),
                Gender.M
        );

        Person grandmaMarie = createAndSave(
                "Marie", "Dupont",
                LocalDate.of(1942, 7, 22),
                null,
                Gender.F
        );

        // Mariage
        grandpaJean.addSpouse(grandmaMarie);
        personRepository.save(grandpaJean);

        // Génération 2 : Les parents
        Person fatherPierre = createAndSave(
                "Pierre", "Dupont",
                LocalDate.of(1965, 5, 10),
                null,
                Gender.M
        );

        Person motherSophie = createAndSave(
                "Sophie", "Dupont",
                LocalDate.of(1968, 11, 3),
                null,
                Gender.F
        );

        Person unclePaul = createAndSave(
                "Paul", "Dupont",
                LocalDate.of(1970, 2, 14),
                null,
                Gender.M
        );

        // Mariages
        fatherPierre.addSpouse(motherSophie);
        personRepository.save(fatherPierre);

        // Relations parent-enfant (génération 1 → 2)
        grandpaJean.addChild(fatherPierre);
        grandpaJean.addChild(unclePaul);
        grandmaMarie.addChild(fatherPierre);
        grandmaMarie.addChild(unclePaul);
        personRepository.save(grandpaJean);
        personRepository.save(grandmaMarie);

        // Génération 3 : Les enfants
        Person sonLuc = createAndSave(
                "Luc", "Dupont",
                LocalDate.of(1995, 9, 5),
                null,
                Gender.M
        );

        Person daughterEmma = createAndSave(
                "Emma", "Dupont",
                LocalDate.of(1998, 4, 18),
                null,
                Gender.F
        );

        Person sonThomas = createAndSave(
                "Thomas", "Dupont",
                LocalDate.of(2002, 12, 25),
                null,
                Gender.M
        );

        // Relations parent-enfant (génération 2 → 3)
        fatherPierre.addChild(sonLuc);
        fatherPierre.addChild(daughterEmma);
        fatherPierre.addChild(sonThomas);
        motherSophie.addChild(sonLuc);
        motherSophie.addChild(daughterEmma);
        motherSophie.addChild(sonThomas);
        personRepository.save(fatherPierre);
        personRepository.save(motherSophie);

        // Cousin (enfant de Paul)
        Person cousinJulie = createAndSave(
                "Julie", "Dupont",
                LocalDate.of(2000, 6, 10),
                null,
                Gender.F
        );

        unclePaul.addChild(cousinJulie);
        personRepository.save(unclePaul);

        log.info("✅ Base de données initialisée avec succès!");
        log.info("   - {} personnes créées", personRepository.count());
        log.info("   - 3 générations");
        log.info("");
        log.info("Famille Dupont:");
        log.info("  Gen 1: Jean ✝ (1940-2015) ∞ Marie (1942)");
        log.info("  Gen 2: Pierre (1965) ∞ Sophie (1968), Paul (1970)");
        log.info("  Gen 3: Luc (1995), Emma (1998), Thomas (2002), Julie (2000)");
    }

    private Person createAndSave(String firstName, String lastName,
                                 LocalDate birthDate, LocalDate deathDate,
                                 Gender gender) {
        Person person = Person.builder()
                .firstName(firstName)
                .lastName(lastName)
                .birthDate(birthDate)
                .deathDate(deathDate)
                .gender(gender)
                .build();
        return personRepository.save(person);
    }
}
