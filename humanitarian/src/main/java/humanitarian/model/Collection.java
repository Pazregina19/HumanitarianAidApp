package humanitarian.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a collection event — the act of a {@link Vehicle} traveling a {@link Route}
 * and retrieving items from containers in one or more {@link AidBox} stations.
 *
 * <p>Each collection records the vehicle involved, the route taken, the date/time,
 * and the total weight collected per item type.</p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class Collection {

    /** Auto-incrementing counter for generating unique IDs. */
    private static int nextId = 1;

    /** Unique identifier for this collection event. */
    private int id;

    /** The vehicle that performed this collection. */
    private Vehicle vehicle;

    /** The route followed during this collection. */
    private Route route;

    /** Date and time when this collection was performed. */
    private LocalDateTime collectionDate;

    /** Total weight collected in kg during this event. */
    private double totalWeightCollected;

    /** The item type collected in this event. */
    private ItemType itemType;

    /**
     * Constructs a Collection with the given vehicle and route, timestamped to now.
     *
     * @param vehicle the vehicle performing the collection
     * @param route   the route taken
     */
    public Collection(Vehicle vehicle, Route route) {
        this.id = nextId++;
        this.vehicle = vehicle;
        this.route = route;
        this.collectionDate = LocalDateTime.now();
        this.totalWeightCollected = 0.0;
        this.itemType = vehicle.getItemType();
    }

    /**
     * Returns the unique collection ID.
     *
     * @return collection ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the vehicle that performed this collection.
     *
     * @return the {@link Vehicle}
     */
    public Vehicle getVehicle() {
        return vehicle;
    }

    /**
     * Returns the route followed during this collection.
     *
     * @return the {@link Route}
     */
    public Route getRoute() {
        return route;
    }

    /**
     * Returns the date and time of this collection.
     *
     * @return collection date/time
     */
    public LocalDateTime getCollectionDate() {
        return collectionDate;
    }

    /**
     * Returns the total weight collected in kg.
     *
     * @return total weight (kg)
     */
    public double getTotalWeightCollected() {
        return totalWeightCollected;
    }

    /**
     * Adds to the total weight collected.
     *
     * @param weight additional weight in kg
     */
    public void addWeightCollected(double weight) {
        this.totalWeightCollected += weight;
    }

    /**
     * Returns the item type collected in this event.
     *
     * @return the {@link ItemType}
     */
    public ItemType getItemType() {
        return itemType;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format(
                "Collection[id=%d, vehicle=%s, route=%s, type=%s, weight=%.2f kg, date=%s]",
                id, vehicle.getId(), route.getId(),
                itemType, totalWeightCollected, collectionDate.format(fmt));
    }
}
