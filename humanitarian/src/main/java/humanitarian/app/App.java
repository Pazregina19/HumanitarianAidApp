package humanitarian.app;

import humanitarian.model.*;
import humanitarian.service.CollectionService;

import java.util.Scanner;

/**
 * Main application entry point for the Humanitarian Aid Collection System.
 *
 * <p>Provides a console-based menu allowing users to:
 * <ul>
 *   <li>View all AidBoxes and their containers</li>
 *   <li>Simulate sensor readings</li>
 *   <li>View AidBoxes needing collection</li>
 *   <li>Perform collections by item type</li>
 *   <li>View vehicle status</li>
 *   <li>View collection history</li>
 * </ul>
 * </p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class App {

    /** Path to the AidBoxes JSON data file. */
    private static final String AIDBOXES_FILE = "data/AidBoxes.json";

    /** Path to the Distances JSON data file. */
    private static final String DISTANCES_FILE = "data/Distances.json";

    /** The collection service orchestrating all operations. */
    private static CollectionService service;

    /**
     * Application entry point.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  Humanitarian Aid Collection System v1.0   ");
        System.out.println("==============================================");

        // Initialize with demo data (in production: load from JSON files)
        initializeDemoData();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Select option: ");

            String input = scanner.nextLine().trim();
            System.out.println();

            switch (input) {
                case "1":
                    showAllAidBoxes();
                    break;
                case "2":
                    simulateSensors();
                    break;
                case "3":
                    showAidBoxesNeedingCollection();
                    break;
                case "4":
                    performCollectionMenu(scanner);
                    break;
                case "5":
                    showVehicleStatus();
                    break;
                case "6":
                    showCollectionHistory();
                    break;
                case "7":
                    showDistanceInfo(scanner);
                    break;
                case "0":
                    running = false;
                    System.out.println("Exiting system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }
        scanner.close();
    }

    /**
     * Prints the main menu.
     */
    private static void printMenu() {
        System.out.println("----------------------------------------------");
        System.out.println(" MAIN MENU");
        System.out.println("----------------------------------------------");
        System.out.println(" 1. View all AidBoxes");
        System.out.println(" 2. Simulate sensor readings");
        System.out.println(" 3. View AidBoxes needing collection");
        System.out.println(" 4. Perform collection");
        System.out.println(" 5. View vehicle status");
        System.out.println(" 6. View collection history");
        System.out.println(" 7. Query distance between locations");
        System.out.println(" 0. Exit");
        System.out.println("----------------------------------------------");
    }

    /**
     * Displays all AidBoxes and their container details.
     */
    private static void showAllAidBoxes() {
        System.out.println("=== ALL AID BOXES ===");
        AidBox[] boxes = service.getAllAidBoxes();
        if (boxes.length == 0) {
            System.out.println("No AidBoxes registered.");
            return;
        }
        for (AidBox box : boxes) {
            System.out.println(box);
            Container[] containers = box.getContainers();
            for (Container c : containers) {
                System.out.println("  " + c);
                Measurement m = c.getLatestMeasurement();
                if (m != null) {
                    System.out.println("    Latest: " + m);
                }
            }
        }
    }

    /**
     * Runs sensor simulation on all AidBoxes.
     */
    private static void simulateSensors() {
        System.out.println("=== SIMULATING SENSOR READINGS ===");
        service.simulateAllSensors();
        AidBox[] boxes = service.getAllAidBoxes();
        for (AidBox box : boxes) {
            System.out.println(box.getName() + ":");
            for (Container c : box.getContainers()) {
                Measurement m = c.getLatestMeasurement();
                System.out.printf("  %-25s %s%n", c.getType().getLabel() + ":", m);
            }
        }
        System.out.println("Sensor simulation complete.");
    }

    /**
     * Shows which AidBoxes currently need collection and why.
     */
    private static void showAidBoxesNeedingCollection() {
        System.out.println("=== AID BOXES NEEDING COLLECTION ===");
        AidBox[] needed = service.getAidBoxesNeedingCollection();
        if (needed.length == 0) {
            System.out.println("No AidBoxes currently need collection.");
            return;
        }
        for (AidBox box : needed) {
            System.out.println(box.getName() + " (" + box.getId() + "):");
            for (Container c : box.getContainersToCollect()) {
                String reason = c.getType().isPerishable()
                        ? "PERISHABLE (always collect)"
                        : String.format("%.1f%% full", c.getOccupancyRatio() * 100);
                System.out.printf("  [%s] %s — %s%n", c.getType().getLabel(),
                        c, reason);
            }
        }
    }

    /**
     * Interactive menu to perform a collection for a chosen item type.
     *
     * @param scanner the input scanner
     */
    private static void performCollectionMenu(Scanner scanner) {
        System.out.println("=== PERFORM COLLECTION ===");
        System.out.println("Select item type:");
        System.out.println(" 1. Perishable Food (refrigerated vehicle required)");
        System.out.println(" 2. Non-Perishable Food");
        System.out.println(" 3. Clothing");
        System.out.println(" 4. Medicine");
        System.out.println(" 0. Cancel");
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();

        ItemType itemType = null;
        switch (choice) {
            case "1": itemType = ItemType.PERISHABLE_FOOD;     break;
            case "2": itemType = ItemType.NON_PERISHABLE_FOOD; break;
            case "3": itemType = ItemType.CLOTHING;             break;
            case "4": itemType = ItemType.MEDICINE;             break;
            case "0": return;
            default:
                System.out.println("Invalid choice.");
                return;
        }

        System.out.println("Performing collection for: " + itemType.getLabel());
        Collection[] collections = service.performCollection(itemType);

        if (collections.length == 0) {
            System.out.println("No collection performed.");
        } else {
            System.out.println("Collection complete. Trips made: " + collections.length);
            for (Collection c : collections) {
                System.out.println("  " + c);
            }
        }
    }

    /**
     * Displays the current status of all vehicles.
     */
    private static void showVehicleStatus() {
        System.out.println("=== VEHICLE STATUS ===");
        Vehicle[] vehicles = service.getAllVehicles();
        if (vehicles.length == 0) {
            System.out.println("No vehicles registered.");
            return;
        }
        for (Vehicle v : vehicles) {
            System.out.println(v);
            if (v instanceof RefrigeratedVehicle) {
                RefrigeratedVehicle rv = (RefrigeratedVehicle) v;
                System.out.printf("  Refrigerated | Max km loaded: %.1f | Remaining: %.1f km%n",
                        rv.getMaxKmWithLoad(), rv.getRemainingKmWithLoad());
            }
        }
    }

    /**
     * Shows all past collection records.
     */
    private static void showCollectionHistory() {
        System.out.println("=== COLLECTION HISTORY ===");
        Collection[] history = service.getCollectionHistory();
        if (history.length == 0) {
            System.out.println("No collections recorded yet.");
            return;
        }
        for (Collection c : history) {
            System.out.println(c);
        }
    }

    /**
     * Allows querying the distance between two locations.
     *
     * @param scanner the input scanner
     */
    private static void showDistanceInfo(Scanner scanner) {
        System.out.println("=== DISTANCE QUERY ===");
        System.out.print("From (e.g. 'Base' or AidBox name): ");
        String from = scanner.nextLine().trim();
        System.out.print("To: ");
        String to = scanner.nextLine().trim();

        // We need access to the distance matrix — this would normally be injected.
        // For simplicity, we show available vehicle routes by building a test route.
        System.out.println("(Distance query requires direct DistanceMatrix access — see CollectionService.buildRoute)");
        System.out.printf("Query: %s -> %s%n", from, to);
    }

    // =========================================================================
    //  Demo Data Initialization
    // =========================================================================

    /**
     * Initializes the system with demonstration data.
     * In production, this would load from {@code AidBoxes.json} and {@code Distances.json}.
     */
    private static void initializeDemoData() {
        System.out.println("Loading demo data...");

        // Create AidBoxes
        AidBox[] aidBoxes = new AidBox[5];
        aidBoxes[0] = new AidBox("AB001", "Matosinhos Centro", 41.1837, -8.6967);
        aidBoxes[1] = new AidBox("AB002", "Porto Campanhã",    41.1497, -8.5849);
        aidBoxes[2] = new AidBox("AB003", "Vila Nova de Gaia", 41.1239, -8.6120);
        aidBoxes[3] = new AidBox("AB004", "Maia Centro",       41.2308, -8.6200);
        aidBoxes[4] = new AidBox("AB005", "Gondomar",          41.1434, -8.5319);

        aidBoxes[0].addContainer(new Container(ContainerType.PERISHABLE_FOOD,     200));
        aidBoxes[0].addContainer(new Container(ContainerType.NON_PERISHABLE_FOOD, 400));
        aidBoxes[0].addContainer(new Container(ContainerType.CLOTHING,            300));

        aidBoxes[1].addContainer(new Container(ContainerType.PERISHABLE_FOOD,     150));
        aidBoxes[1].addContainer(new Container(ContainerType.MEDICINE,            100));

        aidBoxes[2].addContainer(new Container(ContainerType.NON_PERISHABLE_FOOD, 500));
        aidBoxes[2].addContainer(new Container(ContainerType.CLOTHING,            350));

        aidBoxes[3].addContainer(new Container(ContainerType.PERISHABLE_FOOD,     180));
        aidBoxes[3].addContainer(new Container(ContainerType.MEDICINE,            120));
        aidBoxes[3].addContainer(new Container(ContainerType.CLOTHING,            250));

        aidBoxes[4].addContainer(new Container(ContainerType.NON_PERISHABLE_FOOD, 450));
        aidBoxes[4].addContainer(new Container(ContainerType.MEDICINE,            200));

        // Create vehicles
        Vehicle[] vehicles = new Vehicle[4];
        vehicles[0] = new RefrigeratedVehicle("RV-01", 500.0, 50.0); // 50 km max with load
        vehicles[1] = new Vehicle("V-01", ItemType.NON_PERISHABLE_FOOD, 1000.0);
        vehicles[2] = new Vehicle("V-02", ItemType.CLOTHING,             800.0);
        vehicles[3] = new Vehicle("V-03", ItemType.MEDICINE,             400.0);

        // Create distance matrix (distances in meters, durations in seconds)
        DistanceMatrix matrix = new DistanceMatrix();
        String base = DistanceMatrix.BASE;
        matrix.addEntry(base,                    "Matosinhos Centro", 5000, 600);
        matrix.addEntry("Matosinhos Centro",     base,                5000, 600);
        matrix.addEntry(base,                    "Porto Campanhã",    8000, 900);
        matrix.addEntry("Porto Campanhã",        base,                8000, 900);
        matrix.addEntry(base,                    "Vila Nova de Gaia", 10000, 1200);
        matrix.addEntry("Vila Nova de Gaia",     base,                10000, 1200);
        matrix.addEntry(base,                    "Maia Centro",       12000, 1400);
        matrix.addEntry("Maia Centro",           base,                12000, 1400);
        matrix.addEntry(base,                    "Gondomar",          15000, 1800);
        matrix.addEntry("Gondomar",              base,                15000, 1800);

        // Cross-distances between AidBoxes
        matrix.addEntry("Matosinhos Centro", "Porto Campanhã",    7000, 800);
        matrix.addEntry("Porto Campanhã",    "Matosinhos Centro", 7000, 800);
        matrix.addEntry("Porto Campanhã",    "Vila Nova de Gaia", 4000, 500);
        matrix.addEntry("Vila Nova de Gaia", "Porto Campanhã",    4000, 500);
        matrix.addEntry("Matosinhos Centro", "Maia Centro",       9000, 1000);
        matrix.addEntry("Maia Centro",       "Matosinhos Centro", 9000, 1000);
        matrix.addEntry("Porto Campanhã",    "Gondomar",          6000, 700);
        matrix.addEntry("Gondomar",          "Porto Campanhã",    6000, 700);
        matrix.addEntry("Vila Nova de Gaia", "Gondomar",          8000, 900);
        matrix.addEntry("Gondomar",          "Vila Nova de Gaia", 8000, 900);

        service = new CollectionService(aidBoxes, 5, vehicles, 4, matrix);

        // Run initial sensor simulation so containers have some data
        service.simulateAllSensors();

        System.out.println("Demo data loaded: 5 AidBoxes, 4 Vehicles.");
        System.out.println();
    }
}
