import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lookup table mapping numeric train numbers to train names for auto-population.
 */
public class TrainCatalog {

    private static final Map<String, String> TRAINS;

    static {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("12301", "Rajdhani Express");
        map.put("12951", "Mumbai Rajdhani Express");
        map.put("12002", "Shatabdi Express");
        map.put("12627", "Karnataka Express");
        map.put("12860", "Gitanjali Express");
        map.put("12259", "Sealdah Duronto Express");
        map.put("12424", "Dibrugarh Rajdhani Express");
        map.put("12723", "Telangana Express");
        TRAINS = Collections.unmodifiableMap(map);
    }

    public static String lookupTrainName(String trainNumber) {
        if (trainNumber == null) {
            return null;
        }
        return TRAINS.get(trainNumber.trim());
    }

    public static Map<String, String> getAllTrains() {
        return TRAINS;
    }

    public static String[] getClassTypes() {
        return new String[]{
                "First AC (1A)",
                "Second AC (2A)",
                "Third AC (3A)",
                "AC Chair Car (CC)",
                "Sleeper (SL)"
        };
    }
}
