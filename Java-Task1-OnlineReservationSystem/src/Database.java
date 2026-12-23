import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Random;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:reservation.db";
    private static final Random RANDOM = new Random();

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static boolean init() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        password TEXT NOT NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS trains (
                        train_number INTEGER PRIMARY KEY,
                        train_name TEXT NOT NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS reservations (
                        pnr TEXT PRIMARY KEY,
                        passenger_name TEXT NOT NULL,
                        train_number INTEGER NOT NULL,
                        train_name TEXT NOT NULL,
                        class_type TEXT NOT NULL,
                        journey_date TEXT NOT NULL,
                        source_station TEXT NOT NULL,
                        destination_station TEXT NOT NULL,
                        FOREIGN KEY (train_number) REFERENCES trains (train_number)
                    )
                    """);

            seedData(conn);
            return true;
        } catch (SQLException e) {
            System.err.println("Database setup failed: " + e.getMessage());
            return false;
        }
    }

    private static void seedData(Connection conn) throws SQLException {
        String insertUser = "INSERT OR IGNORE INTO users (username, password) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertUser)) {
            ps.setString(1, "admin");
            ps.setString(2, hashPassword("admin123"));
            ps.executeUpdate();
        }

        Object[][] trains = {
                {12301, "Howrah Rajdhani"},
                {12951, "Mumbai Rajdhani"},
                {12627, "Karnataka Express"},
                {12002, "Bhopal Shatabdi"},
                {12430, "Lucknow AC Superfast"}
        };

        String insertTrain = "INSERT OR IGNORE INTO trains (train_number, train_name) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertTrain)) {
            for (Object[] train : trains) {
                ps.setInt(1, (int) train[0]);
                ps.setString(2, (String) train[1]);
                ps.executeUpdate();
            }
        }
    }

    public static boolean authenticate(String username, String password) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static String findTrainName(int trainNumber) throws SQLException {
        String sql = "SELECT train_name FROM trains WHERE train_number = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("train_name") : null;
            }
        }
    }

    public static String createReservation(
            String passengerName,
            int trainNumber,
            String trainName,
            String classType,
            String journeyDate,
            String source,
            String destination) throws SQLException {

        String pnr = generateUniquePnr();
        String sql = """
                INSERT INTO reservations
                    (pnr, passenger_name, train_number, train_name, class_type,
                     journey_date, source_station, destination_station)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ps.setString(2, passengerName);
            ps.setInt(3, trainNumber);
            ps.setString(4, trainName);
            ps.setString(5, classType);
            ps.setString(6, journeyDate);
            ps.setString(7, source);
            ps.setString(8, destination);
            ps.executeUpdate();
            return pnr;
        }
    }

    public static Reservation findReservationByPnr(String pnr) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE pnr = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Reservation(
                        rs.getString("pnr"),
                        rs.getString("passenger_name"),
                        rs.getInt("train_number"),
                        rs.getString("train_name"),
                        rs.getString("class_type"),
                        rs.getString("journey_date"),
                        rs.getString("source_station"),
                        rs.getString("destination_station")
                );
            }
        }
    }

    public static boolean cancelReservation(String pnr) throws SQLException {
        String sql = "DELETE FROM reservations WHERE pnr = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            return ps.executeUpdate() > 0;
        }
    }

    private static String generateUniquePnr() throws SQLException {
        while (true) {
            String candidate = "PNR" + (100000 + RANDOM.nextInt(900000));
            if (findReservationByPnr(candidate) == null) {
                return candidate;
            }
        }
    }

    private static String hashPassword(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
