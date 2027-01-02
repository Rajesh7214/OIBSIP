import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ThreadLocalRandom;

/**
 * SQLite JDBC repository using PreparedStatement for SQL-injection-safe queries.
 * Activated automatically when sqlite-jdbc is available on the runtime classpath.
 */
public class SqliteReservationRepository implements ReservationRepository {

    private static final String DEFAULT_DB_URL = "jdbc:sqlite:reservations.db";
    private final String dbUrl;

    public SqliteReservationRepository() throws ClassNotFoundException, SQLException {
        this(DEFAULT_DB_URL);
    }

    public SqliteReservationRepository(String dbUrl) throws ClassNotFoundException, SQLException {
        this.dbUrl = dbUrl;
        Class.forName("org.sqlite.JDBC");
        initializeSchema();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    private void initializeSchema() throws SQLException {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS users ("
                            + "username TEXT PRIMARY KEY, "
                            + "password TEXT NOT NULL)"
            );
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS reservations ("
                            + "pnr TEXT PRIMARY KEY, "
                            + "passenger_name TEXT NOT NULL, "
                            + "train_number TEXT NOT NULL, "
                            + "train_name TEXT NOT NULL, "
                            + "class_type TEXT NOT NULL, "
                            + "journey_date TEXT NOT NULL, "
                            + "source_station TEXT NOT NULL, "
                            + "destination_station TEXT NOT NULL)"
            );
        }
        seedDefaultUsers();
    }

    private void seedDefaultUsers() throws SQLException {
        String sql = "INSERT OR IGNORE INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, "admin123");
            ps.executeUpdate();

            ps.setString(1, "user");
            ps.setString(2, "pass123");
            ps.executeUpdate();
        }
    }

    @Override
    public String getStorageMode() {
        return "SQLite JDBC (" + dbUrl + ")";
    }

    @Override
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String sql = "SELECT password FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && password.equals(rs.getString("password"));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Authentication query failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Reservation createReservation(
            String passengerName,
            String trainNumber,
            String trainName,
            String classType,
            String journeyDate,
            String sourceStation,
            String destinationStation
    ) {
        String pnr = generateUniquePnr();
        String sql = "INSERT INTO reservations "
                + "(pnr, passenger_name, train_number, train_name, class_type, journey_date, source_station, destination_station) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ps.setString(2, passengerName);
            ps.setString(3, trainNumber);
            ps.setString(4, trainName);
            ps.setString(5, classType);
            ps.setString(6, journeyDate);
            ps.setString(7, sourceStation);
            ps.setString(8, destinationStation);
            ps.executeUpdate();
            return new Reservation(
                    pnr, passengerName, trainNumber, trainName,
                    classType, journeyDate, sourceStation, destinationStation
            );
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to save reservation: " + ex.getMessage(), ex);
        }
    }

    private String generateUniquePnr() {
        String pnr;
        do {
            int num = ThreadLocalRandom.current().nextInt(1_000_000, 9_999_999);
            pnr = "PNR" + num;
        } while (findByPnr(pnr) != null);
        return pnr;
    }

    @Override
    public Reservation findByPnr(String pnr) {
        if (pnr == null || pnr.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT pnr, passenger_name, train_number, train_name, class_type, "
                + "journey_date, source_station, destination_station "
                + "FROM reservations WHERE UPPER(pnr) = UPPER(?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Reservation(
                            rs.getString("pnr"),
                            rs.getString("passenger_name"),
                            rs.getString("train_number"),
                            rs.getString("train_name"),
                            rs.getString("class_type"),
                            rs.getString("journey_date"),
                            rs.getString("source_station"),
                            rs.getString("destination_station")
                    );
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to fetch reservation: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean cancelByPnr(String pnr) {
        if (pnr == null || pnr.trim().isEmpty()) {
            return false;
        }
        String sql = "DELETE FROM reservations WHERE UPPER(pnr) = UPPER(?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to cancel reservation: " + ex.getMessage(), ex);
        }
    }
}
