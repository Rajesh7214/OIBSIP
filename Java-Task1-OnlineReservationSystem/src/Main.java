import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel.
        }

        SwingUtilities.invokeLater(() -> {
            if (!Database.init()) {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not initialize SQLite database.\nMake sure sqlite-jdbc.jar is inside the lib/ folder.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }
}
