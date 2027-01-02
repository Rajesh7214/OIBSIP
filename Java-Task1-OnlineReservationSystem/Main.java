import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Java Online Reservation System (Swing GUI + JDBC/SQLite).
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }

        ReservationRepository repository = createRepository();
        SwingUtilities.invokeLater(() -> new LoginFrame(repository).setVisible(true));
    }

    private static ReservationRepository createRepository() {
        try {
            return new SqliteReservationRepository();
        } catch (Exception ex) {
            System.out.println("[Info] SQLite JDBC driver not found on classpath; using in-memory store.");
            System.out.println("[Info] Add sqlite-jdbc.jar to enable persistent SQLite storage.");
            return new InMemoryReservationRepository();
        }
    }
}
