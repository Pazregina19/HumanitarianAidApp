package humanitarian.model;

/**
 * Stores the distance and duration matrix between AidBox locations and the Base.
 *
 * <p>Entries are stored by location name (String key). The special key {@code "Base"}
 * represents the vehicle depot — the starting and ending point of every route.</p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class DistanceMatrix {

    /** The identifier used for the depot/base location. */
    public static final String BASE = "Base";

    /** Maximum number of known locations (including Base). */
    private static final int MAX_LOCATIONS = 100;

    /** Maximum number of distance entries. */
    private static final int MAX_ENTRIES = MAX_LOCATIONS * MAX_LOCATIONS;

    /** Array storing "from" location names. */
    private String[] fromLocations;

    /** Array storing "to" location names. */
    private String[] toLocations;

    /** Corresponding distances in meters. */
    private double[] distances;

    /** Corresponding durations in seconds. */
    private double[] durations;

    /** Number of entries currently stored. */
    private int entryCount;

    /**
     * Constructs an empty DistanceMatrix.
     */
    public DistanceMatrix() {
        fromLocations = new String[MAX_ENTRIES];
        toLocations   = new String[MAX_ENTRIES];
        distances     = new double[MAX_ENTRIES];
        durations     = new double[MAX_ENTRIES];
        entryCount    = 0;
    }

    /**
     * Adds or updates a distance/duration entry between two locations.
     *
     * @param from     the origin location name
     * @param to       the destination location name
     * @param distance the distance in meters
     * @param duration the duration in seconds
     */
    public void addEntry(String from, String to, double distance, double duration) {
        // Check if entry already exists
        for (int i = 0; i < entryCount; i++) {
            if (fromLocations[i].equals(from) && toLocations[i].equals(to)) {
                distances[i] = distance;
                durations[i] = duration;
                return;
            }
        }
        if (entryCount < MAX_ENTRIES) {
            fromLocations[entryCount] = from;
            toLocations[entryCount]   = to;
            distances[entryCount]     = distance;
            durations[entryCount]     = duration;
            entryCount++;
        }
    }

    /**
     * Returns the distance in meters between two locations.
     *
     * @param from the origin location name
     * @param to   the destination location name
     * @return the distance in meters, or -1 if not found
     */
    public double getDistance(String from, String to) {
        for (int i = 0; i < entryCount; i++) {
            if (fromLocations[i].equals(from) && toLocations[i].equals(to)) {
                return distances[i];
            }
        }
        return -1;
    }

    /**
     * Returns the duration in seconds between two locations.
     *
     * @param from the origin location name
     * @param to   the destination location name
     * @return the duration in seconds, or -1 if not found
     */
    public double getDuration(String from, String to) {
        for (int i = 0; i < entryCount; i++) {
            if (fromLocations[i].equals(from) && toLocations[i].equals(to)) {
                return durations[i];
            }
        }
        return -1;
    }

    /**
     * Returns the distance from the Base to a given location.
     *
     * @param locationName the name of the destination
     * @return distance in meters, or -1 if unknown
     */
    public double getDistanceFromBase(String locationName) {
        return getDistance(BASE, locationName);
    }

    /**
     * Returns the distance from a given location back to the Base.
     *
     * @param locationName the name of the origin
     * @return distance in meters, or -1 if unknown
     */
    public double getDistanceToBase(String locationName) {
        return getDistance(locationName, BASE);
    }

    /**
     * Returns the number of entries stored in this matrix.
     *
     * @return number of distance entries
     */
    public int getEntryCount() {
        return entryCount;
    }

    /**
     * Returns all distinct location names (excluding Base) known in this matrix.
     *
     * @return array of location name strings
     */
    public String[] getLocationNames() {
        String[] temp = new String[MAX_LOCATIONS];
        int count = 0;
        for (int i = 0; i < entryCount; i++) {
            String from = fromLocations[i];
            String to   = toLocations[i];
            if (!from.equals(BASE) && !contains(temp, count, from)) temp[count++] = from;
            if (!to.equals(BASE)   && !contains(temp, count, to))   temp[count++] = to;
        }
        String[] result = new String[count];
        for (int i = 0; i < count; i++) result[i] = temp[i];
        return result;
    }

    /**
     * Helper to check if a value exists in an array up to a given length.
     */
    private boolean contains(String[] arr, int len, String value) {
        for (int i = 0; i < len; i++) {
            if (arr[i].equals(value)) return true;
        }
        return false;
    }
}
