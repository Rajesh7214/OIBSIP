import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * In-memory fallback repository used when the SQLite JDBC driver JAR is not on the classpath.
 */
public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<String, String> users = new HashMap<>();
    private final Map<String, Reservation> reservations = new HashMap<>();

    public InMemoryReservationRepository() {
        users.put("admin", "admin123");
        users.put("user", "pass123");
    }

    @Override
    public String getStorageMode() {
        return "In-Memory (add sqlite-jdbc JAR for SQLite persistence)";
    }

    @Override
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String expected = users.get(username.trim().toLowerCase());
        return expected != null && expected.equals(password);
    }

    @Override
    public synchronized Reservation createReservation(
            String passengerName,
            String trainNumber,
            String trainName,
            String classType,
            String journeyDate,
            String sourceStation,
            String destinationStation
    ) {
        String pnr;
        do {
            int num = ThreadLocalRandom.current().nextInt(1_000_000, 9_999_999);
            pnr = "PNR" + num;
        } while (reservations.containsKey(pnr));

        Reservation res = new Reservation(
                pnr,
                passengerName,
                trainNumber,
                trainName,
                classType,
                journeyDate,
                sourceStation,
                destinationStation
        );
        reservations.put(pnr, res);
        return res;
    }

    @Override
    public synchronized Reservation findByPnr(String pnr) {
        if (pnr == null) {
            return null;
        }
        return reservations.get(pnr.trim().toUpperCase());
    }

    @Override
    public synchronized boolean cancelByPnr(String pnr) {
        if (pnr == null) {
            return false;
        }
        return reservations.remove(pnr.trim().toUpperCase()) != null;
    }
}
