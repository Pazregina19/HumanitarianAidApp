package humanitarian.model;

/**
 * A specialized {@link Vehicle} equipped with refrigeration chambers for the safe
 * transport of perishable food items.
 *
 * <p>Refrigerated vehicles must not exceed a maximum number of kilometers while
 * carrying a load, to ensure food quality and safety.</p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class RefrigeratedVehicle extends Vehicle {

    /** Maximum distance (in km) this vehicle can travel with a loaded cargo. */
    private double maxKmWithLoad;

    /** Total distance traveled with cargo in the current trip (in meters). */
    private double distanceTraveledWithLoad;

    /**
     * Constructs a RefrigeratedVehicle with a given ID, max load, and max km with load.
     *
     * <p>The item type is fixed to {@link ItemType#PERISHABLE_FOOD} as refrigerated
     * vehicles are exclusively used for perishable goods.</p>
     *
     * @param id              unique vehicle identifier
     * @param maxLoad         maximum weight capacity in kg
     * @param maxKmWithLoad   maximum distance in km allowed when carrying a load
     * @throws IllegalArgumentException if maxKmWithLoad is not positive
     */
    public RefrigeratedVehicle(String id, double maxLoad, double maxKmWithLoad) {
        super(id, ItemType.PERISHABLE_FOOD, maxLoad);
        if (maxKmWithLoad <= 0) throw new IllegalArgumentException("maxKmWithLoad must be positive.");
        this.maxKmWithLoad = maxKmWithLoad;
        this.distanceTraveledWithLoad = 0.0;
    }

    /**
     * Returns the maximum distance in km that this vehicle may travel while loaded.
     *
     * @return maximum loaded distance (km)
     */
    public double getMaxKmWithLoad() {
        return maxKmWithLoad;
    }

    /**
     * Returns the total distance traveled with cargo in the current trip (in meters).
     *
     * @return distance traveled with load (meters)
     */
    public double getDistanceTraveledWithLoad() {
        return distanceTraveledWithLoad;
    }

    /**
     * Records additional distance traveled while carrying a load.
     *
     * @param meters the distance traveled in meters
     */
    public void addDistanceTraveledWithLoad(double meters) {
        if (getCurrentLoad() > 0) {
            distanceTraveledWithLoad += meters;
        }
    }

    /**
     * Checks whether this vehicle has exceeded or is about to exceed the maximum
     * allowed distance with load.
     *
     * @return true if the vehicle has exceeded the limit, false otherwise
     */
    public boolean hasExceededMaxDistance() {
        return (distanceTraveledWithLoad / 1000.0) >= maxKmWithLoad;
    }

    /**
     * Returns the remaining distance (in km) this vehicle can travel with its current load.
     *
     * @return remaining km with load, or 0 if already exceeded
     */
    public double getRemainingKmWithLoad() {
        double usedKm = distanceTraveledWithLoad / 1000.0;
        return Math.max(0, maxKmWithLoad - usedKm);
    }

    /**
     * Checks whether this vehicle can travel an additional distance without violating
     * the maximum loaded distance constraint.
     *
     * @param additionalMeters the distance in meters to check
     * @return true if the trip is within the allowed limit
     */
    public boolean canTravelWithLoad(double additionalMeters) {
        double totalKm = (distanceTraveledWithLoad + additionalMeters) / 1000.0;
        return totalKm <= maxKmWithLoad;
    }

    /**
     * Resets the distance traveled counter and unloads the vehicle.
     * Called after the vehicle returns to base and delivers its cargo.
     */
    @Override
    public void unload() {
        super.unload();
        distanceTraveledWithLoad = 0.0;
    }

    @Override
    public String toString() {
        return String.format(
                "RefrigeratedVehicle[id=%s, load=%.2f/%.2f kg, distWithLoad=%.0f m / max=%.1f km]",
                getId(), getCurrentLoad(), getMaxLoad(),
                distanceTraveledWithLoad, maxKmWithLoad);
    }
}
