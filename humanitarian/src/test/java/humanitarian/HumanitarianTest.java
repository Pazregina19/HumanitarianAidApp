package humanitarian;

import humanitarian.model.*;
import humanitarian.service.CollectionService;

/**
 * Manual test suite for the Humanitarian Aid Collection System.
 *
 * <p>Each test method prints PASS or FAIL with relevant details.
 * Tests cover all major classes and business rules.</p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class HumanitarianTest {

    /** Pass counter. */
    private static int passed = 0;
    /** Fail counter. */
    private static int failed = 0;

    /**
     * Runs all tests.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Humanitarian Aid System — Test Suite  ");
        System.out.println("========================================");

        testContainerType();
        testItemType();
        testContainer();
        testContainerPerishable();
        testContainerSimulateSensor();
        testAidBox();
        testAidBoxContainerLimit();
        testVehicle();
        testVehicleLoad();
        testRefrigeratedVehicle();
        testRefrigeratedVehicleDistanceLimit();
        testRoute();
        testDistanceMatrix();
        testMeasurement();
        testCollection();
        testCollectionService();
        testCollectionServiceNoVehicle();
        testCollectionServicePerishable();

        System.out.println("========================================");
        System.out.printf(" Results: %d PASSED, %d FAILED%n", passed, failed);
        System.out.println("========================================");
    }

    // =========================================================================
    //  ContainerType tests
    // =========================================================================

    private static void testContainerType() {
        assertTrue("ContainerType.PERISHABLE_FOOD is perishable",
                ContainerType.PERISHABLE_FOOD.isPerishable());
        assertFalse("ContainerType.CLOTHING is not perishable",
                ContainerType.CLOTHING.isPerishable());
        assertEquals("ContainerType fromString CLOTHING",
                ContainerType.CLOTHING, ContainerType.fromString("Clothing"));
        assertNull("ContainerType fromString invalid returns null",
                ContainerType.fromString("UNKNOWN"));
    }

    // =========================================================================
    //  ItemType tests
    // =========================================================================

    private static void testItemType() {
        ItemType it = ItemType.fromContainerType(ContainerType.MEDICINE);
        assertEquals("ItemType from MEDICINE ContainerType", ItemType.MEDICINE, it);
        assertTrue("ItemType.PERISHABLE_FOOD is perishable",
                ItemType.PERISHABLE_FOOD.isPerishable());
        assertFalse("ItemType.MEDICINE is not perishable",
                ItemType.MEDICINE.isPerishable());
    }

    // =========================================================================
    //  Container tests
    // =========================================================================

    private static void testContainer() {
        Container c = new Container(ContainerType.CLOTHING, 300);
        assertEquals("Container maxCapacity", 300.0, c.getMaxCapacity(), 0.01);
        assertEquals("Container initial load 0", 0.0, c.getCurrentLoad(), 0.01);
        assertEquals("Container type", ContainerType.CLOTHING, c.getType());
    }

    private static void testContainerPerishable() {
        Container perishable = new Container(ContainerType.PERISHABLE_FOOD, 200);
        perishable.setCurrentLoad(1); // even at 1 kg → needsCollection (perishable)
        assertTrue("Perishable container always needs collection", perishable.needsCollection());

        Container clothing = new Container(ContainerType.CLOTHING, 300);
        clothing.setCurrentLoad(100); // 33% full → does NOT need collection
        assertFalse("Clothing at 33% does not need collection", clothing.needsCollection());

        clothing.setCurrentLoad(250); // 83% full → NEEDS collection
        assertTrue("Clothing at 83% needs collection", clothing.needsCollection());
    }

    private static void testContainerSimulateSensor() {
        Container c = new Container(ContainerType.MEDICINE, 100);
        Measurement m = c.simulateSensorReading();
        assertNotNull("Sensor simulation returns measurement", m);
        assertTrue("Simulated load >= 0", m.getCurrentLoad() >= 0);
        assertTrue("Simulated load <= maxCapacity", m.getCurrentLoad() <= 100);
        assertEquals("Latest measurement matches", m, c.getLatestMeasurement());
    }

    // =========================================================================
    //  AidBox tests
    // =========================================================================

    private static void testAidBox() {
        AidBox box = new AidBox("AB001", "Test Location", 41.0, -8.5);
        assertEquals("AidBox ID", "AB001", box.getId());
        assertEquals("AidBox name", "Test Location", box.getName());

        Container c1 = new Container(ContainerType.CLOTHING, 200);
        assertTrue("Add container succeeds", box.addContainer(c1));
        assertEquals("Container count 1", 1, box.getContainerCount());

        Container found = box.getContainerByType(ContainerType.CLOTHING);
        assertNotNull("Container found by type", found);
        assertNull("Non-existent type returns null",
                box.getContainerByType(ContainerType.MEDICINE));
    }

    private static void testAidBoxContainerLimit() {
        AidBox box = new AidBox("AB002", "Dup Test", 41.0, -8.5);
        Container c1 = new Container(ContainerType.CLOTHING, 200);
        Container c2 = new Container(ContainerType.CLOTHING, 300); // duplicate type
        assertTrue("First add succeeds", box.addContainer(c1));
        assertFalse("Duplicate type rejected", box.addContainer(c2));
    }

    // =========================================================================
    //  Vehicle tests
    // =========================================================================

    private static void testVehicle() {
        Vehicle v = new Vehicle("V-01", ItemType.CLOTHING, 500);
        assertEquals("Vehicle ID", "V-01", v.getId());
        assertEquals("Vehicle ItemType", ItemType.CLOTHING, v.getItemType());
        assertEquals("Vehicle maxLoad", 500.0, v.getMaxLoad(), 0.01);
        assertTrue("Vehicle starts empty", v.isEmpty());

        Container clothing = new Container(ContainerType.CLOTHING, 200);
        assertTrue("Vehicle can collect CLOTHING", v.canCollect(clothing));

        Container food = new Container(ContainerType.PERISHABLE_FOOD, 200);
        assertFalse("Vehicle cannot collect PERISHABLE_FOOD", v.canCollect(food));
    }

    private static void testVehicleLoad() {
        Vehicle v = new Vehicle("V-02", ItemType.NON_PERISHABLE_FOOD, 100);
        double loaded = v.load(80);
        assertEquals("Loaded 80 kg", 80.0, loaded, 0.01);
        assertEquals("Available capacity 20", 20.0, v.getAvailableCapacity(), 0.01);
        assertFalse("Not empty after loading", v.isEmpty());
        assertFalse("Not full at 80/100", v.isFull());

        double loaded2 = v.load(50); // can only fit 20 more
        assertEquals("Overflow load capped at 20", 20.0, loaded2, 0.01);
        assertTrue("Vehicle full after overflow", v.isFull());

        v.unload();
        assertTrue("Vehicle empty after unload", v.isEmpty());
    }

    // =========================================================================
    //  RefrigeratedVehicle tests
    // =========================================================================

    private static void testRefrigeratedVehicle() {
        RefrigeratedVehicle rv = new RefrigeratedVehicle("RV-01", 500, 50);
        assertEquals("RefrigeratedVehicle always PERISHABLE_FOOD",
                ItemType.PERISHABLE_FOOD, rv.getItemType());
        assertEquals("maxKmWithLoad", 50.0, rv.getMaxKmWithLoad(), 0.01);
        assertEquals("No distance traveled yet", 0.0, rv.getDistanceTraveledWithLoad(), 0.01);
    }

    private static void testRefrigeratedVehicleDistanceLimit() {
        RefrigeratedVehicle rv = new RefrigeratedVehicle("RV-02", 500, 10); // 10 km max
        rv.load(100);
        rv.addDistanceTraveledWithLoad(8000); // 8 km
        assertFalse("Not exceeded at 8 km", rv.hasExceededMaxDistance());
        assertTrue("Can travel 1 km more", rv.canTravelWithLoad(1000));
        assertFalse("Cannot travel 3 km more (would exceed 10)", rv.canTravelWithLoad(3000));

        rv.addDistanceTraveledWithLoad(3000); // now 11 km
        assertTrue("Exceeded 10 km limit", rv.hasExceededMaxDistance());

        rv.unload();
        assertEquals("Distance reset after unload", 0.0, rv.getDistanceTraveledWithLoad(), 0.01);
    }

    // =========================================================================
    //  Route tests
    // =========================================================================

    private static void testRoute() {
        Route route = new Route("R001");
        assertEquals("Route ID", "R001", route.getId());
        assertEquals("Empty route has 0 stops", 0, route.getStopCount());

        AidBox box1 = new AidBox("AB1", "A", 41.0, -8.0);
        AidBox box2 = new AidBox("AB2", "B", 41.1, -8.1);
        route.addStop(box1);
        route.addStop(box2);
        assertEquals("Route has 2 stops", 2, route.getStopCount());
        assertTrue("Route contains AB1", route.containsStop(box1));

        route.setTotalDistance(5000);
        route.setTotalDuration(600);
        assertEquals("Route distance", 5000.0, route.getTotalDistance(), 0.01);
    }

    // =========================================================================
    //  DistanceMatrix tests
    // =========================================================================

    private static void testDistanceMatrix() {
        DistanceMatrix dm = new DistanceMatrix();
        dm.addEntry("Base", "A", 1000, 120);
        dm.addEntry("A", "B", 500, 60);
        dm.addEntry("B", "Base", 1200, 150);

        assertEquals("Distance Base->A", 1000.0, dm.getDistance("Base", "A"), 0.01);
        assertEquals("Duration A->B", 60.0, dm.getDuration("A", "B"), 0.01);
        assertEquals("Distance Base->A via helper", 1000.0, dm.getDistanceFromBase("A"), 0.01);
        assertEquals("Distance B->Base via helper", 1200.0, dm.getDistanceToBase("B"), 0.01);
        assertEquals("Unknown returns -1", -1.0, dm.getDistance("X", "Y"), 0.01);
    }

    // =========================================================================
    //  Measurement tests
    // =========================================================================

    private static void testMeasurement() {
        Container c = new Container(ContainerType.CLOTHING, 200);
        Measurement m = new Measurement(100, c);
        assertEquals("Measurement load", 100.0, m.getCurrentLoad(), 0.01);
        assertEquals("Measurement occupancy 50%", 50.0, m.getOccupancyPercentage(), 0.01);
        assertNotNull("Measurement timestamp", m.getTimestamp());
    }

    // =========================================================================
    //  Collection tests
    // =========================================================================

    private static void testCollection() {
        Vehicle v = new Vehicle("V-TEST", ItemType.MEDICINE, 300);
        Route r = new Route("R-TEST");
        Collection col = new Collection(v, r);
        assertEquals("Collection vehicle", v, col.getVehicle());
        assertEquals("Collection route", r, col.getRoute());
        assertEquals("Collection item type", ItemType.MEDICINE, col.getItemType());
        assertEquals("Collection weight 0 initially", 0.0, col.getTotalWeightCollected(), 0.01);
        col.addWeightCollected(50);
        assertEquals("Collection weight after add", 50.0, col.getTotalWeightCollected(), 0.01);
    }

    // =========================================================================
    //  CollectionService tests
    // =========================================================================

    private static void testCollectionService() {
        AidBox[] boxes = buildTestBoxes();
        Vehicle[] vehicles = buildTestVehicles();
        DistanceMatrix dm = buildTestMatrix();

        CollectionService svc = new CollectionService(boxes, boxes.length, vehicles, vehicles.length, dm);

        // Set high load so clothing containers trigger collection
        boxes[0].getContainerByType(ContainerType.CLOTHING).setCurrentLoad(250); // 83% of 300

        AidBox[] toCollect = svc.getAidBoxesNeedingCollection();
        // Should include AB001 (clothing 83%) and any perishable
        assertTrue("At least one AidBox needs collection", toCollect.length > 0);
    }

    private static void testCollectionServiceNoVehicle() {
        AidBox[] boxes = buildTestBoxes();
        Vehicle[] vehicles = new Vehicle[0]; // no vehicles
        DistanceMatrix dm = buildTestMatrix();
        CollectionService svc = new CollectionService(boxes, boxes.length, vehicles, 0, dm);

        Collection[] result = svc.performCollection(ItemType.CLOTHING);
        assertEquals("No collection without vehicle", 0, result.length);
    }

    private static void testCollectionServicePerishable() {
        AidBox[] boxes = buildTestBoxes();
        Vehicle[] vehicles = buildTestVehicles();
        DistanceMatrix dm = buildTestMatrix();
        CollectionService svc = new CollectionService(boxes, boxes.length, vehicles, vehicles.length, dm);

        // Simulate sensors to set random loads (perishables will always trigger)
        svc.simulateAllSensors();

        Collection[] result = svc.performCollection(ItemType.PERISHABLE_FOOD);
        // With perishable containers present, at least one collection should occur
        assertTrue("Perishable collection performed", result.length > 0);

        Collection[] history = svc.getCollectionHistory();
        assertTrue("History has records", history.length > 0);
    }

    // =========================================================================
    //  Helper builders
    // =========================================================================

    private static AidBox[] buildTestBoxes() {
        AidBox[] boxes = new AidBox[3];
        boxes[0] = new AidBox("AB001", "Location A", 41.0, -8.0);
        boxes[0].addContainer(new Container(ContainerType.PERISHABLE_FOOD, 200));
        boxes[0].addContainer(new Container(ContainerType.CLOTHING, 300));

        boxes[1] = new AidBox("AB002", "Location B", 41.1, -8.1);
        boxes[1].addContainer(new Container(ContainerType.PERISHABLE_FOOD, 150));

        boxes[2] = new AidBox("AB003", "Location C", 41.2, -8.2);
        boxes[2].addContainer(new Container(ContainerType.CLOTHING, 400));
        return boxes;
    }

    private static Vehicle[] buildTestVehicles() {
        return new Vehicle[]{
                new RefrigeratedVehicle("RV-01", 500, 100),
                new Vehicle("V-01", ItemType.CLOTHING, 800)
        };
    }

    private static DistanceMatrix buildTestMatrix() {
        DistanceMatrix dm = new DistanceMatrix();
        dm.addEntry("Base",       "Location A", 5000,  600);
        dm.addEntry("Location A", "Base",        5000,  600);
        dm.addEntry("Base",       "Location B", 8000,  900);
        dm.addEntry("Location B", "Base",        8000,  900);
        dm.addEntry("Base",       "Location C", 10000, 1200);
        dm.addEntry("Location C", "Base",        10000, 1200);
        dm.addEntry("Location A", "Location B", 4000,  480);
        dm.addEntry("Location B", "Location C", 3000,  360);
        dm.addEntry("Location A", "Location C", 6000,  720);
        return dm;
    }

    // =========================================================================
    //  Assertion helpers
    // =========================================================================

    private static void assertTrue(String msg, boolean condition) {
        if (condition) {
            System.out.println("  PASS: " + msg);
            passed++;
        } else {
            System.out.println("  FAIL: " + msg + " (expected true, got false)");
            failed++;
        }
    }

    private static void assertFalse(String msg, boolean condition) {
        assertTrue(msg, !condition);
    }

    private static void assertNotNull(String msg, Object obj) {
        assertTrue(msg + " (not null)", obj != null);
    }

    private static void assertNull(String msg, Object obj) {
        assertTrue(msg + " (is null)", obj == null);
    }

    private static void assertEquals(String msg, Object expected, Object actual) {
        boolean eq = (expected == null && actual == null)
                || (expected != null && expected.equals(actual));
        if (eq) {
            System.out.println("  PASS: " + msg);
            passed++;
        } else {
            System.out.printf("  FAIL: %s (expected=%s, actual=%s)%n", msg, expected, actual);
            failed++;
        }
    }

    private static void assertEquals(String msg, double expected, double actual, double delta) {
        if (Math.abs(expected - actual) <= delta) {
            System.out.println("  PASS: " + msg);
            passed++;
        } else {
            System.out.printf("  FAIL: %s (expected=%.4f, actual=%.4f)%n", msg, expected, actual);
            failed++;
        }
    }
}
