package humanitarian.model;

/**
 * Enum representing the types of containers available in an AidBox.
 * Each type corresponds to a specific category of humanitarian supplies.
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public enum ContainerType {

    /** Perishable food items such as fruit or frozen goods. */
    PERISHABLE_FOOD("Perishable Food"),

    /** Non-perishable food items such as rice or canned goods. */
    NON_PERISHABLE_FOOD("Non-Perishable Food"),

    /** Clothing items. */
    CLOTHING("Clothing"),

    /** Medicines and pharmaceutical supplies. */
    MEDICINE("Medicine");

    /** Human-readable label for the container type. */
    private final String label;

    /**
     * Constructs a ContainerType with a descriptive label.
     *
     * @param label the human-readable name of this container type
     */
    ContainerType(String label) {
        this.label = label;
    }

    /**
     * Returns the human-readable label of this container type.
     *
     * @return the label string
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns whether this container type holds perishable food.
     *
     * @return true if this type is {@code PERISHABLE_FOOD}, false otherwise
     */
    public boolean isPerishable() {
        return this == PERISHABLE_FOOD;
    }

    /**
     * Parses a string into a {@code ContainerType}.
     * Accepts both the enum name and the label (case-insensitive).
     *
     * @param value the string to parse
     * @return the matching ContainerType, or null if not found
     */
    public static ContainerType fromString(String value) {
        if (value == null) return null;
        for (ContainerType ct : ContainerType.values()) {
            if (ct.name().equalsIgnoreCase(value) || ct.label.equalsIgnoreCase(value)) {
                return ct;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
