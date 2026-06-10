package humanitarian.model;

/**
 * Represents an AidBox — a supply station installed in a specific geographic location.
 * Each AidBox may contain multiple {@link Container} instances, each associated with
 * a different {@link ContainerType}.
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class AidBox {

    /** Maximum number of containers per AidBox. */
    private static final int MAX_CONTAINERS = 10;

    /** Unique identifier for this AidBox. */
    private String id;

    /** Human-readable name or label for this AidBox location. */
    private String name;

    /** Latitude of this AidBox location. */
    private double latitude;

    /** Longitude of this AidBox location. */
    private double longitude;

    /** Array of containers belonging to this AidBox. */
    private Container[] containers;

    /** Number of containers currently registered. */
    private int containerCount;

    /**
     * Constructs an AidBox with a given ID, name, and geographic coordinates.
     *
     * @param id        unique identifier
     * @param name      descriptive name of the location
     * @param latitude  geographic latitude
     * @param longitude geographic longitude
     */
    public AidBox(String id, String name, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.containers = new Container[MAX_CONTAINERS];
        this.containerCount = 0;
    }

    /**
     * Returns the unique ID of this AidBox.
     *
     * @return the ID string
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of this AidBox location.
     *
     * @return the name string
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the latitude of this AidBox.
     *
     * @return latitude in decimal degrees
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Returns the longitude of this AidBox.
     *
     * @return longitude in decimal degrees
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Adds a container to this AidBox.
     * An AidBox cannot hold two containers of the same type.
     *
     * @param container the container to add
     * @return true if successfully added, false if duplicate type or no space
     */
    public boolean addContainer(Container container) {
        if (container == null || containerCount >= MAX_CONTAINERS) return false;
        // Prevent duplicate types
        for (int i = 0; i < containerCount; i++) {
            if (containers[i].getType() == container.getType()) return false;
        }
        containers[containerCount++] = container;
        return true;
    }

    /**
     * Returns the container of a given type, or null if not present.
     *
     * @param type the desired container type
     * @return the matching {@link Container}, or null
     */
    public Container getContainerByType(ContainerType type) {
        for (int i = 0; i < containerCount; i++) {
            if (containers[i].getType() == type) return containers[i];
        }
        return null;
    }

    /**
     * Returns a copy of all containers in this AidBox.
     *
     * @return array of {@link Container} objects
     */
    public Container[] getContainers() {
        Container[] result = new Container[containerCount];
        for (int i = 0; i < containerCount; i++) {
            result[i] = containers[i];
        }
        return result;
    }

    /**
     * Returns the number of containers in this AidBox.
     *
     * @return container count
     */
    public int getContainerCount() {
        return containerCount;
    }

    /**
     * Checks whether this AidBox has any containers that need collection.
     *
     * @return true if at least one container requires collection
     */
    public boolean hasContainersToCollect() {
        for (int i = 0; i < containerCount; i++) {
            if (containers[i].needsCollection()) return true;
        }
        return false;
    }

    /**
     * Returns all containers in this AidBox that need collection.
     *
     * @return array of containers requiring collection
     */
    public Container[] getContainersToCollect() {
        int count = 0;
        for (int i = 0; i < containerCount; i++) {
            if (containers[i].needsCollection()) count++;
        }
        Container[] result = new Container[count];
        int idx = 0;
        for (int i = 0; i < containerCount; i++) {
            if (containers[i].needsCollection()) result[idx++] = containers[i];
        }
        return result;
    }

    /**
     * Simulates sensor readings on all containers in this AidBox.
     * Each container generates a random load measurement.
     */
    public void simulateAllSensors() {
        for (int i = 0; i < containerCount; i++) {
            containers[i].simulateSensorReading();
        }
    }

    @Override
    public String toString() {
        return String.format("AidBox[id=%s, name=%s, lat=%.6f, lon=%.6f, containers=%d]",
                id, name, latitude, longitude, containerCount);
    }
}
