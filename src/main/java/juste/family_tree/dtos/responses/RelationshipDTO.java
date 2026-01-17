package juste.family_tree.dtos.responses;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public record RelationshipDTO(
        Long id,
        String message,
        PersonSummaryDTO person1,
        PersonSummaryDTO person2,
        String relationType
) {}
