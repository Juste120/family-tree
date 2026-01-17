package juste.family_tree.dtos.responses;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public record ErrorResponse(
        int status,
        String message,
        java.util.Map<String, String> errors,
        java.time.LocalDateTime timestamp,
        String path
) {
    public ErrorResponse(int status, String message, String path) {
        this(status, message, null, java.time.LocalDateTime.now(), path);
    }

    public ErrorResponse(int status, String message, java.util.Map<String, String> errors, String path) {
        this(status, message, errors, java.time.LocalDateTime.now(), path);
    }
}