package humanitarian.service;

import humanitarian.model.*;

/**
 * Service class responsible for orchestrating collection operations.
 *
 * <p>This service determines which AidBoxes need collection, builds routes,
 * assigns vehicles, and records completed collections.</p>
 *
 * <p><strong>Collection criterion:</strong>
 * <ul>
 *   <li>Perishable food containers are always scheduled for collection.</li>
 *   <li>Other containers are collected when occupancy reaches or exceeds 80%.</li>
 * </ul>
 * </p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class CollectionService {

    /** Maximum number of collections stored in history. */
    private static final int MAX_COLLECTIONS = 500;

    /** All known AidBoxes. */
    private AidBox[] aidBoxes;
    private int aidBoxCount;

    /** All available vehicles. */
    private Vehicle[] vehicles;
    private int vehicleCount;

    /** The distance/duration matrix. */
    private DistanceMatrix distanceMatrix;

    /** History of completed collections. */
    private Collection[] collectionHistory;
    private int collectionCount;

    /**
     * Constructs the CollectionService with the provided data.
     *
     * @param aidBoxes       array of all AidBoxes
     * @param aidBoxCount    number of valid AidBoxes
     * @param vehicles       array of all vehicles
     * @param vehicleCount   number of valid vehicles
     * @param distanceMatrix the distance/duration matrix
     */
    public CollectionService(AidBox[] aidBoxes, int aidBoxCount,
                             Vehicle[] vehicles, int vehicleCount,
                             DistanceMatrix distanceMatrix) {
        this.aidBoxes = aidBoxes;
        this.aidBoxCount = aidBoxCount;
        this.vehicles = vehicles;
        this.vehicleCount = vehicleCount;
        this.distanceMatrix = distanceMatrix;
        this.collectionHistory = new Collection[MAX_COLLECTIONS];
        this.collectionCount = 0;
    }

    /**
     * Returns all AidBoxes that have at least one container requiring collection.
     *
     * @return array of AidBoxes needing collection
     */
    public AidBox[] getAidBoxesNeedingCollection() {
        int count = 0;
        for (int i = 0; i < aidBoxCount; i++) {
            if (aidBoxes[i].hasContainersToCollect()) count++;
        }
        AidBox[] result = new AidBox[count];
        int idx = 0;
        for (int i = 0; i < aidBoxCount; i++) {
            if (aidBoxes[i].hasContainersToCollect()) result[idx++] = aidBoxes[i];
        }
        return result;
    }

    /**
     * Finds the first available vehicle capable of collecting the given item type.
     *
     * @param itemType the item type to collect
     * @return a suitable {@link Vehicle}, or null if none available
     */
    public Vehicle findAvailableVehicle(ItemType itemType) {
        for (int i = 0; i < vehicleCount; i++) {
            if (vehicles[i].getItemType() == itemType && vehicles[i].isEmpty()) {
                return vehicles[i];
            }
        }
        return null;
    }

    /**
     * Builds a simple greedy {@link Route} for a given item type, visiting all AidBoxes
     * that need collection of that type, ordered by distance from Base (nearest-first).
     *
     * @param itemType the item type to collect
     * @return the constructed {@link Route}, or null if no stops are needed
     */
    public Route buildRoute(ItemType itemType) {
        ContainerType targetType = containerTypeForItemType(itemType);

        // Collect qualifying AidBoxes
        int count = 0;
        AidBox[] eligible = new AidBox[aidBoxCount];
        for (int i = 0; i < aidBoxCount; i++) {
            Container c = aidBoxes[i].getContainerByType(targetType);
            if (c != null && c.needsCollection()) {
                eligible[count++] = aidBoxes[i];
            }
        }
        if (count == 0) return null;

        // Sort by distance from Base (nearest first) — simple insertion sort
        for (int i = 1; i < count; i++) {
            AidBox key = eligible[i];
            double keyDist = distanceMatrix.getDistanceFromBase(key.getName());
            int j = i - 1;
            while (j >= 0) {
                double d = distanceMatrix.getDistanceFromBase(eligible[j].getName());
                if (d > keyDist) {
                    eligible[j + 1] = eligible[j];
                    j--;
                } else {
                    break;
                }
            }
            eligible[j + 1] = key;
        }

        String routeId = "ROUTE-" + itemType.name() + "-" + System.currentTimeMillis();
        Route route = new Route(routeId);
        double totalDist = 0;
        double totalDur = 0;

        // Base -> first stop
        if (count > 0) {
            double d = distanceMatrix.getDistanceFromBase(eligible[0].getName());
            double dur = distanceMatrix.getDuration(DistanceMatrix.BASE, eligible[0].getName());
            if (d >= 0) totalDist += d;
            if (dur >= 0) totalDur += dur;
        }

        for (int i = 0; i < count; i++) {
            route.addStop(eligible[i]);
            if (i < count - 1) {
                double d = distanceMatrix.getDistance(eligible[i].getName(), eligible[i + 1].getName());
                double dur = distanceMatrix.getDuration(eligible[i].getName(), eligible[i + 1].getName());
                if (d >= 0) totalDist += d;
                if (dur >= 0) totalDur += dur;
            }
        }

        // Last stop -> Base
        if (count > 0) {
            double d = distanceMatrix.getDistanceToBase(eligible[count - 1].getName());
            double dur = distanceMatrix.getDuration(eligible[count - 1].getName(), DistanceMatrix.BASE);
            if (d >= 0) totalDist += d;
            if (dur >= 0) totalDur += dur;
        }

        route.setTotalDistance(totalDist);
        route.setTotalDuration(totalDur);
        return route;
    }

    /**
     * Performs a full collection operation for a given item type:
     * builds the route, assigns a vehicle, loads containers, and records the collection.
     *
     * <p>If the vehicle fills up before finishing the route, it returns to base,
     * unloads, and continues (multiple trips allowed).</p>
     *
     * @param itemType the item type to collect
     * @return array of {@link Collection} records created, or empty if nothing was done
     */
    public Collection[] performCollection(ItemType itemType) {
        Route route = buildRoute(itemType);
        if (route == null) {
            System.out.println("No AidBoxes need collection for: " + itemType);
            return new Collection[0];
        }

        Vehicle vehicle = findAvailableVehicle(itemType);
        if (vehicle == null) {
            System.out.println("No vehicle available for: " + itemType);
            return new Collection[0];
        }

        Collection[] result = new Collection[10];
        int resultCount = 0;

        AidBox[] stops = route.getStops();
        Collection current = new Collection(vehicle, route);

        ContainerType targetType = containerTypeForItemType(itemType);

        for (AidBox stop : stops) {
            Container container = stop.getContainerByType(targetType);
            if (container == null || !container.needsCollection()) continue;

            double weightToCollect = container.getCurrentLoad();

            // Handle refrigerated vehicle distance constraint
            if (vehicle instanceof RefrigeratedVehicle) {
                RefrigeratedVehicle rv = (RefrigeratedVehicle) vehicle;
                double distToStop = distanceMatrix.getDistanceFromBase(stop.getName());
                if (!rv.canTravelWithLoad(distToStop)) {
                    // Return to base first
                    result[resultCount++] = current;
                    if (collectionCount < MAX_COLLECTIONS)
                        collectionHistory[collectionCount++] = current;
                    rv.unload();
                    current = new Collection(vehicle, route);
                }
            }

            // If vehicle is full, return to base and unload
            if (vehicle.isFull()) {
                result[resultCount++] = current;
                if (collectionCount < MAX_COLLECTIONS)
                    collectionHistory[collectionCount++] = current;
                vehicle.unload();
                current = new Collection(vehicle, route);
            }

            double loaded = vehicle.load(weightToCollect);
            current.addWeightCollected(loaded);

            if (vehicle instanceof RefrigeratedVehicle) {
                double dist = distanceMatrix.getDistanceFromBase(stop.getName());
                if (dist > 0) ((RefrigeratedVehicle) vehicle).addDistanceTraveledWithLoad(dist);
            }

            container.resetAfterCollection();
        }

        // Record final trip
        if (current.getTotalWeightCollected() > 0) {
            result[resultCount++] = current;
            if (collectionCount < MAX_COLLECTIONS)
                collectionHistory[collectionCount++] = current;
        }

        vehicle.unload();

        // Trim result array
        Collection[] finalResult = new Collection[resultCount];
        for (int i = 0; i < resultCount; i++) finalResult[i] = result[i];
        return finalResult;
    }

    /**
     * Returns all collection history records.
     *
     * @return array of {@link Collection} records
     */
    public Collection[] getCollectionHistory() {
        Collection[] result = new Collection[collectionCount];
        for (int i = 0; i < collectionCount; i++) result[i] = collectionHistory[i];
        return result;
    }

    /**
     * Returns collections filtered by item type.
     *
     * @param itemType the item type to filter by
     * @return filtered array of collections
     */
    public Collection[] getCollectionsByType(ItemType itemType) {
        int count = 0;
        for (int i = 0; i < collectionCount; i++) {
            if (collectionHistory[i].getItemType() == itemType) count++;
        }
        Collection[] result = new Collection[count];
        int idx = 0;
        for (int i = 0; i < collectionCount; i++) {
            if (collectionHistory[i].getItemType() == itemType) result[idx++] = collectionHistory[i];
        }
        return result;
    }

    /**
     * Simulates sensor readings on all AidBoxes.
     */
    public void simulateAllSensors() {
        for (int i = 0; i < aidBoxCount; i++) {
            aidBoxes[i].simulateAllSensors();
        }
    }

    /**
     * Returns all AidBoxes managed by this service.
     *
     * @return array of all {@link AidBox} instances
     */
    public AidBox[] getAllAidBoxes() {
        AidBox[] result = new AidBox[aidBoxCount];
        for (int i = 0; i < aidBoxCount; i++) result[i] = aidBoxes[i];
        return result;
    }

    /**
     * Returns all vehicles managed by this service.
     *
     * @return array of all {@link Vehicle} instances
     */
    public Vehicle[] getAllVehicles() {
        Vehicle[] result = new Vehicle[vehicleCount];
        for (int i = 0; i < vehicleCount; i++) result[i] = vehicles[i];
        return result;
    }

    /**
     * Maps an {@link ItemType} to its corresponding {@link ContainerType}.
     *
     * @param itemType the item type
     * @return the matching container type
     */
    private ContainerType containerTypeForItemType(ItemType itemType) {
        switch (itemType) {
            case PERISHABLE_FOOD:     return ContainerType.PERISHABLE_FOOD;
            case NON_PERISHABLE_FOOD: return ContainerType.NON_PERISHABLE_FOOD;
            case CLOTHING:            return ContainerType.CLOTHING;
            case MEDICINE:            return ContainerType.MEDICINE;
            default:                  return null;
        }
    }
}
