package humanitarian.model;

/**
 * Represents a collection vehicle used to retrieve supplies from {@link AidBox} containers.
 *
 * <p>A vehicle can only collect one {@link ItemType} at a time and has a fixed maximum
 * load capacity (in kg).</p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class Vehicle {

    /** Unique identifier for this vehicle. */
    private String id;

    /** The type of item this vehicle is authorized to collect. */
    private ItemType itemType;

    /** Maximum load capacity in kilograms. */
    private double maxLoad;

    /** Current load being carried in kilograms. */
    private double currentLoad;

    /**
     * Constructs a Vehicle with a given ID, item type, and maximum load.
     *
     * @param id       unique vehicle identifier
     * @param itemType the type of item this vehicle collects
     * @param maxLoad  the maximum weight capacity in kg
     * @throws IllegalArgumentException if maxLoad is not positive
     */
    public Vehicle(String id, ItemType itemType, double maxLoad) {
        if (maxLoad <= 0) throw new IllegalArgumentException("Max load must be positive.");
        this.id = id;
        this.itemType = itemType;
        this.maxLoad = maxLoad;
        this.currentLoad = 0.0;
    }

    /**
     * Returns the vehicle ID.
     *
     * @return the ID string
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the item type this vehicle collects.
     *
     * @return the {@link ItemType}
     */
    public ItemType getItemType() {
        return itemType;
    }

    /**
     * Returns the maximum load capacity in kg.
     *
     * @return maximum load (kg)
     */
    public double getMaxLoad() {
        return maxLoad;
    }

    /**
     * Returns the current load being carried.
     *
     * @return current load (kg)
     */
    public double getCurrentLoad() {
        return currentLoad;
    }

    /**
     * Returns the remaining available capacity in kg.
     *
     * @return available space (kg)
     */
    public double getAvailableCapacity() {
        return maxLoad - currentLoad;
    }

    /**
     * Loads a given weight onto this vehicle, up to the maximum capacity.
     *
     * @param weight the weight to load in kg
     * @return the actual weight loaded (may be less if near capacity)
     */
    public double load(double weight) {
        double available = getAvailableCapacity();
        double loaded = Math.min(weight, available);
        currentLoad += loaded;
        return loaded;
    }

    /**
     * Unloads all cargo, resetting the current load to zero.
     */
    public void unload() {
        currentLoad = 0.0;
    }

    /**
     * Returns whether this vehicle is suitable for collecting from the given container.
     * The vehicle's item type must match the container's type.
     *
     * @param container the container to evaluate
     * @return true if compatible, false otherwise
     */
    public boolean canCollect(Container container) {
        if (container == null) return false;
        ItemType required = ItemType.fromContainerType(container.getType());
        return itemType == required;
    }

    /**
     * Returns whether the vehicle is currently empty.
     *
     * @return true if current load is zero
     */
    public boolean isEmpty() {
        return currentLoad == 0.0;
    }

    /**
     * Returns whether the vehicle is full.
     *
     * @return true if no remaining capacity
     */
    public boolean isFull() {
        return currentLoad >= maxLoad;
    }

    @Override
    public String toString() {
        return String.format("Vehicle[id=%s, type=%s, load=%.2f/%.2f kg]",
                id, itemType, currentLoad, maxLoad);
    }
}
