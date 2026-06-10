package humanitarian.model;

/**
 * Represents a collection route composed of a sequence of {@link AidBox} stops.
 * A route always starts and ends at the "Base" (depot).
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class Route {

    /** Maximum number of stops (excluding Base) in a single route. */
    private static final int MAX_STOPS = 50;

    /** Unique identifier for this route. */
    private String id;

    /** Ordered array of AidBox stops along this route. */
    private AidBox[] stops;

    /** Number of stops in the route. */
    private int stopCount;

    /** Total distance of the route in meters. */
    private double totalDistance;

    /** Total estimated duration of the route in seconds. */
    private double totalDuration;

    /**
     * Constructs a new empty Route with the given ID.
     *
     * @param id the unique route identifier
     */
    public Route(String id) {
        this.id = id;
        this.stops = new AidBox[MAX_STOPS];
        this.stopCount = 0;
        this.totalDistance = 0.0;
        this.totalDuration = 0.0;
    }

    /**
     * Returns the route ID.
     *
     * @return the ID string
     */
    public String getId() {
        return id;
    }

    /**
     * Adds an AidBox stop to this route.
     *
     * @param aidBox the stop to add
     * @return true if added successfully, false if full or null
     */
    public boolean addStop(AidBox aidBox) {
        if (aidBox == null || stopCount >= MAX_STOPS) return false;
        stops[stopCount++] = aidBox;
        return true;
    }

    /**
     * Returns all stops in this route, in order.
     *
     * @return array of {@link AidBox} stops
     */
    public AidBox[] getStops() {
        AidBox[] result = new AidBox[stopCount];
        for (int i = 0; i < stopCount; i++) result[i] = stops[i];
        return result;
    }

    /**
     * Returns the number of stops in this route.
     *
     * @return the stop count
     */
    public int getStopCount() {
        return stopCount;
    }

    /**
     * Sets the total distance of this route.
     *
     * @param totalDistance the total distance in meters
     */
    public void setTotalDistance(double totalDistance) {
        this.totalDistance = totalDistance;
    }

    /**
     * Returns the total distance of this route in meters.
     *
     * @return total distance (meters)
     */
    public double getTotalDistance() {
        return totalDistance;
    }

    /**
     * Sets the total duration of this route.
     *
     * @param totalDuration the total duration in seconds
     */
    public void setTotalDuration(double totalDuration) {
        this.totalDuration = totalDuration;
    }

    /**
     * Returns the total estimated duration of this route in seconds.
     *
     * @return total duration (seconds)
     */
    public double getTotalDuration() {
        return totalDuration;
    }

    /**
     * Returns whether this route contains a specific AidBox stop.
     *
     * @param aidBox the AidBox to search for
     * @return true if found, false otherwise
     */
    public boolean containsStop(AidBox aidBox) {
        for (int i = 0; i < stopCount; i++) {
            if (stops[i].getId().equals(aidBox.getId())) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Route[id=").append(id).append(", stops=[");
        for (int i = 0; i < stopCount; i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(stops[i].getName());
        }
        sb.append(String.format("], dist=%.0f m, duration=%.0f s]", totalDistance, totalDuration));
        return sb.toString();
    }
}
