package juste.family_tree.exceptions;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}