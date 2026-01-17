package juste.family_tree.exceptions;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public class PersonNotFoundException extends RuntimeException {

    public PersonNotFoundException(Long id) {
        super("Personne non trouvée avec l'ID: " + id);
    }

    public PersonNotFoundException(String message) {
        super(message);
    }
}
