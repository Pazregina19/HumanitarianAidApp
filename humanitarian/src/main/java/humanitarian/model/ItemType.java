package humanitarian.model;

/**
 * Enum representing the types of items that a vehicle can collect.
 * A vehicle may only carry one item type per trip.
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public enum ItemType {

    /** Perishable food items. Requires refrigerated transport. */
    PERISHABLE_FOOD("Perishable Food"),

    /** Non-perishable food items. */
    NON_PERISHABLE_FOOD("Non-Perishable Food"),

    /** Clothing items. */
    CLOTHING("Clothing"),

    /** Medicines and pharmaceutical supplies. */
    MEDICINE("Medicine");

    /** Human-readable label for the item type. */
    private final String label;

    /**
     * Constructs an ItemType with a descriptive label.
     *
     * @param label the human-readable name of this item type
     */
    ItemType(String label) {
        this.label = label;
    }

    /**
     * Returns the human-readable label of this item type.
     *
     * @return the label string
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns whether this item type is perishable (requires refrigeration).
     *
     * @return true if this type is {@code PERISHABLE_FOOD}, false otherwise
     */
    public boolean isPerishable() {
        return this == PERISHABLE_FOOD;
    }

    /**
     * Returns the {@code ItemType} that corresponds to a given {@code ContainerType}.
     *
     * @param containerType the container type to convert
     * @return the matching ItemType, or null if no match
     */
    public static ItemType fromContainerType(ContainerType containerType) {
        if (containerType == null) return null;
        switch (containerType) {
            case PERISHABLE_FOOD:    return PERISHABLE_FOOD;
            case NON_PERISHABLE_FOOD: return NON_PERISHABLE_FOOD;
            case CLOTHING:           return CLOTHING;
            case MEDICINE:           return MEDICINE;
            default:                 return null;
        }
    }

    /**
     * Parses a string into an {@code ItemType}.
     *
     * @param value the string to parse
     * @return the matching ItemType, or null if not found
     */
    public static ItemType fromString(String value) {
        if (value == null) return null;
        for (ItemType it : ItemType.values()) {
            if (it.name().equalsIgnoreCase(value) || it.label.equalsIgnoreCase(value)) {
                return it;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
