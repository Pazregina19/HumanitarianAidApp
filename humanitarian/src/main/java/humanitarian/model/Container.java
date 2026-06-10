package humanitarian.model;

import java.util.Random;

/**
 * Represents a container within an {@link AidBox}.
 * Each container is associated with a specific {@link ContainerType} and has a maximum
 * capacity (in kg). Containers are equipped with sensors that report their current load.
 *
 * <p>The current load is simulated via the {@link #simulateSensorReading()} method,
 * which generates a random value within the container's capacity bounds.</p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class Container {

    /** Maximum number of measurements stored per container. */
    private static final int MAX_MEASUREMENTS = 100;

    /** The type of items this container holds. */
    private ContainerType type;

    /** The maximum storage capacity in kilograms. */
    private double maxCapacity;

    /** The current load in kilograms (last sensor reading). */
    private double currentLoad;

    /** Array of stored measurements (sensor readings). */
    private Measurement[] measurements;

    /** Number of measurements currently stored. */
    private int measurementCount;

    /** Random number generator used for sensor simulation. */
    private final Random random;

    /**
     * Constructs a Container with a specified type and maximum capacity.
     *
     * @param type        the type of items this container stores
     * @param maxCapacity the maximum capacity in kilograms (must be &gt; 0)
     * @throws IllegalArgumentException if maxCapacity is not positive
     */
    public Container(ContainerType type, double maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity must be positive.");
        }
        this.type = type;
        this.maxCapacity = maxCapacity;
        this.currentLoad = 0.0;
        this.measurements = new Measurement[MAX_MEASUREMENTS];
        this.measurementCount = 0;
        this.random = new Random();
    }

    /**
     * Returns the type of this container.
     *
     * @return the {@link ContainerType}
     */
    public ContainerType getType() {
        return type;
    }

    /**
     * Returns the maximum capacity of this container in kg.
     *
     * @return the maximum capacity (kg)
     */
    public double getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Returns the current load of this container in kg.
     *
     * @return the current load (kg)
     */
    public double getCurrentLoad() {
        return currentLoad;
    }

    /**
     * Sets the current load of this container manually.
     *
     * @param currentLoad the new load value in kg
     */
    public void setCurrentLoad(double currentLoad) {
        this.currentLoad = Math.max(0, Math.min(currentLoad, maxCapacity));
    }

    /**
     * Simulates a sensor reading by generating a random load value between 0 and
     * {@code maxCapacity}. The generated value is stored as a new {@link Measurement}.
     *
     * @return the generated {@link Measurement}
     */
    public Measurement simulateSensorReading() {
        // Generate a random load between 0 and maxCapacity
        double simulatedLoad = random.nextDouble() * maxCapacity;
        this.currentLoad = simulatedLoad;

        Measurement m = new Measurement(simulatedLoad, this);
        addMeasurement(m);
        return m;
    }

    /**
     * Adds a measurement to the internal measurement history.
     * If the array is full, older entries are shifted out (FIFO).
     *
     * @param m the measurement to add
     */
    public void addMeasurement(Measurement m) {
        if (measurementCount < MAX_MEASUREMENTS) {
            measurements[measurementCount++] = m;
        } else {
            // Shift left, discard oldest
            for (int i = 0; i < MAX_MEASUREMENTS - 1; i++) {
                measurements[i] = measurements[i + 1];
            }
            measurements[MAX_MEASUREMENTS - 1] = m;
        }
    }

    /**
     * Returns the most recent measurement, or null if none exist.
     *
     * @return the latest {@link Measurement}, or null
     */
    public Measurement getLatestMeasurement() {
        if (measurementCount == 0) return null;
        return measurements[measurementCount - 1];
    }

    /**
     * Returns a copy of all stored measurements.
     *
     * @return array of {@link Measurement} objects
     */
    public Measurement[] getMeasurements() {
        Measurement[] result = new Measurement[measurementCount];
        for (int i = 0; i < measurementCount; i++) {
            result[i] = measurements[i];
        }
        return result;
    }

    /**
     * Returns the number of measurements stored.
     *
     * @return the measurement count
     */
    public int getMeasurementCount() {
        return measurementCount;
    }

    /**
     * Returns the occupancy ratio of the container (currentLoad / maxCapacity).
     *
     * @return a value between 0.0 (empty) and 1.0 (full)
     */
    public double getOccupancyRatio() {
        return maxCapacity > 0 ? currentLoad / maxCapacity : 0.0;
    }

    /**
     * Determines whether this container needs collection.
     *
     * <p>Collection criteria:
     * <ul>
     *   <li>Perishable food: always collect regardless of load.</li>
     *   <li>All other types: collect when occupancy reaches or exceeds 80%.</li>
     * </ul>
     * </p>
     *
     * @return true if the container should be collected, false otherwise
     */
    public boolean needsCollection() {
        if (type.isPerishable()) {
            return true; // Perishables must always be collected quickly
        }
        return getOccupancyRatio() >= 0.80;
    }

    /**
     * Resets the container load to zero after collection.
     */
    public void resetAfterCollection() {
        this.currentLoad = 0.0;
    }

    @Override
    public String toString() {
        return String.format("Container[type=%s, load=%.2f/%.2f kg (%.1f%%)]",
                type, currentLoad, maxCapacity, getOccupancyRatio() * 100);
    }
}
