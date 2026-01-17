package juste.family_tree.enums;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public enum Gender {
    M("Masculin"),
    F("Féminin"),
    OTHER("Autre");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
