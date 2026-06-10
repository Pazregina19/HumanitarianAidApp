package humanitarian.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a sensor measurement (reading) from a container at a specific point in time.
 * The measurement captures the current load (in kg) reported by the container's sensor.
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class Measurement {

    /** The current load measured in kilograms. */
    private double currentLoad;

    /** The date and time when this measurement was taken. */
    private LocalDateTime timestamp;

    /** Reference to the container this measurement belongs to. */
    private Container container;

    /**
     * Constructs a Measurement with a given load, timestamp, and container.
     *
     * @param currentLoad the measured load in kg
     * @param timestamp   the time of the measurement
     * @param container   the container this measurement is associated with
     */
    public Measurement(double currentLoad, LocalDateTime timestamp, Container container) {
        this.currentLoad = currentLoad;
        this.timestamp = timestamp;
        this.container = container;
    }

    /**
     * Constructs a Measurement for the current moment in time.
     *
     * @param currentLoad the measured load in kg
     * @param container   the container this measurement is associated with
     */
    public Measurement(double currentLoad, Container container) {
        this(currentLoad, LocalDateTime.now(), container);
    }

    /**
     * Returns the measured current load in kilograms.
     *
     * @return the current load (kg)
     */
    public double getCurrentLoad() {
        return currentLoad;
    }

    /**
     * Sets the current load value.
     *
     * @param currentLoad the new load value in kg
     */
    public void setCurrentLoad(double currentLoad) {
        this.currentLoad = currentLoad;
    }

    /**
     * Returns the timestamp of this measurement.
     *
     * @return the date and time of the measurement
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the container this measurement belongs to.
     *
     * @return the associated container
     */
    public Container getContainer() {
        return container;
    }

    /**
     * Calculates the occupancy ratio of the container at the time of measurement.
     * Returns a value between 0.0 (empty) and 1.0 (full).
     *
     * @return the occupancy ratio
     */
    public double getOccupancyRatio() {
        if (container == null || container.getMaxCapacity() <= 0) return 0.0;
        return currentLoad / container.getMaxCapacity();
    }

    /**
     * Returns the occupancy as a percentage (0–100).
     *
     * @return the occupancy percentage
     */
    public double getOccupancyPercentage() {
        return getOccupancyRatio() * 100.0;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("Measurement[load=%.2f kg, occupancy=%.1f%%, time=%s]",
                currentLoad, getOccupancyPercentage(), timestamp.format(fmt));
    }
}
