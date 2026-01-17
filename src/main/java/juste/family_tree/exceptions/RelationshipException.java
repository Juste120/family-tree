package juste.family_tree.exceptions;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public class RelationshipException extends RuntimeException {

    public RelationshipException(String message) {
        super(message);
    }

    public RelationshipException(String message, Throwable cause) {
        super(message, cause);
    }
}
