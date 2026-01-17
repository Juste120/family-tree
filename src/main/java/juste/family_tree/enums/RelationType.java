package juste.family_tree.enums;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
public enum RelationType {
    PARENT_OF("Parent de"),
    MARRIED_TO("Marié(e) à"),
    SIBLING_OF("Frère/Sœur de"),
    DIVORCED_FROM("Divorcé(e) de");

    private final String label;

    RelationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String formatMessage(String person1Name, String person2Name) {
        return switch (this) {
            case PARENT_OF -> person1Name + " est maintenant parent de " + person2Name;
            case MARRIED_TO -> person1Name + " et " + person2Name + " sont maintenant mariés";
            case SIBLING_OF -> person1Name + " et " + person2Name + " sont maintenant frères/sœurs";
            case DIVORCED_FROM -> person1Name + " et " + person2Name + " sont maintenant divorcés";
        };
    }
}