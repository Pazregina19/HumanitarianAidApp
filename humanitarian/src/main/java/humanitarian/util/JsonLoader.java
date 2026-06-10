package humanitarian.util;

import humanitarian.model.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileReader;
import java.io.IOException;

/**
 * Utility class responsible for loading and parsing the JSON data files
 * ({@code AidBoxes.json} and {@code Distances.json}) into model objects.
 *
 * <p>Uses the {@code json-simple} library for JSON parsing.</p>
 *
 * @author Humanitarian Aid Project
 * @version 1.0
 */
public class JsonLoader {

    /**
     * Private constructor — this is a static utility class.
     */
    private JsonLoader() {}

    /**
     * Loads AidBox data from a JSON file and returns an array of {@link AidBox} objects.
     *
     * <p>Expected JSON structure:
     * <pre>
     * [
     *   {
     *     "id": "AB001",
     *     "name": "Location A",
     *     "latitude": 41.1234,
     *     "longitude": -8.5678,
     *     "containers": [
     *       { "type": "PERISHABLE_FOOD", "maxCapacity": 200.0 },
     *       { "type": "CLOTHING", "maxCapacity": 300.0 }
     *     ]
     *   }
     * ]
     * </pre>
     * </p>
     *
     * @param filePath path to the AidBoxes.json file
     * @return array of {@link AidBox} instances
     * @throws IOException    if the file cannot be read
     * @throws ParseException if the JSON is malformed
     */
    public static AidBox[] loadAidBoxes(String filePath) throws IOException, ParseException {
        JSONParser parser = new JSONParser();
        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        AidBox[] aidBoxes = new AidBox[jsonArray.size()];
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject obj = (JSONObject) jsonArray.get(i);

            String id   = (String) obj.get("id");
            String name = (String) obj.get("name");
            double lat  = toDouble(obj.get("latitude"));
            double lon  = toDouble(obj.get("longitude"));

            AidBox aidBox = new AidBox(id, name, lat, lon);

            JSONArray containers = (JSONArray) obj.get("containers");
            if (containers != null) {
                for (Object cObj : containers) {
                    JSONObject cJson = (JSONObject) cObj;
                    String typeStr    = (String) cJson.get("type");
                    double maxCap     = toDouble(cJson.get("maxCapacity"));

                    ContainerType cType = ContainerType.fromString(typeStr);
                    if (cType != null) {
                        aidBox.addContainer(new Container(cType, maxCap));
                    }
                }
            }
            aidBoxes[i] = aidBox;
        }
        return aidBoxes;
    }

    /**
     * Loads distance data from a JSON file and returns a populated {@link DistanceMatrix}.
     *
     * <p>Expected JSON structure:
     * <pre>
     * [
     *   {
     *     "from": "Base",
     *     "to": "AB001",
     *     "distance": 1500.0,
     *     "duration": 300.0
     *   }
     * ]
     * </pre>
     * </p>
     *
     * @param filePath path to the Distances.json file
     * @return a {@link DistanceMatrix} with all loaded entries
     * @throws IOException    if the file cannot be read
     * @throws ParseException if the JSON is malformed
     */
    public static DistanceMatrix loadDistances(String filePath) throws IOException, ParseException {
        JSONParser parser = new JSONParser();
        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        DistanceMatrix matrix = new DistanceMatrix();
        for (Object item : jsonArray) {
            JSONObject obj = (JSONObject) item;
            String from    = (String) obj.get("from");
            String to      = (String) obj.get("to");
            double dist    = toDouble(obj.get("distance"));
            double duration = toDouble(obj.get("duration"));
            matrix.addEntry(from, to, dist, duration);
        }
        return matrix;
    }

    /**
     * Converts a JSON numeric value (Long or Double) to a primitive double.
     *
     * @param value the JSON value object
     * @return the double representation
     */
    private static double toDouble(Object value) {
        if (value instanceof Long)   return ((Long) value).doubleValue();
        if (value instanceof Double) return (Double) value;
        return 0.0;
    }
}
