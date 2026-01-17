package juste.family_tree.dtos.responses;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public record CountResponseDTO(
        Long count,
        String type,
        String description
) {
    public CountResponseDTO(Long count, String type) {
        this(count, type, null);
    }
}