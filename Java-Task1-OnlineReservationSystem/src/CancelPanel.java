import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class CancelPanel extends JPanel {
    private final JTextField pnrField = new JTextField(16);
    private final JTextArea detailsArea = new JTextArea(8, 36);
    private final JButton cancelButton = new JButton("Confirm Cancellation");
    private String loadedPnr;

    public CancelPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("PNR Number:"));
        searchRow.add(pnrField);
        JButton fetchButton = new JButton("Fetch");
        searchRow.add(fetchButton);

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detailsArea.setText("Enter a PNR number and click Fetch to view booking details.");

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        cancelButton.setEnabled(false);
        bottomRow.add(cancelButton);

        add(searchRow, BorderLayout.NORTH);
        add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        add(bottomRow, BorderLayout.SOUTH);

        fetchButton.addActionListener(e -> fetchBooking());
        pnrField.addActionListener(e -> fetchBooking());
        cancelButton.addActionListener(e -> confirmCancellation());
    }

    private void fetchBooking() {
        String pnr = pnrField.getText().trim().toUpperCase();
        loadedPnr = null;
        cancelButton.setEnabled(false);

        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a PNR number first.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Reservation r = Database.findReservationByPnr(pnr);
            if (r == null) {
                detailsArea.setText("No booking found for PNR: " + pnr);
                return;
            }
            loadedPnr = r.pnr;
            detailsArea.setText(r.toSummary());
            cancelButton.setEnabled(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmCancellation() {
        if (loadedPnr == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel booking " + loadedPnr + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (Database.cancelReservation(loadedPnr)) {
                JOptionPane.showMessageDialog(this, "Booking " + loadedPnr + " has been cancelled.",
                        "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                detailsArea.setText("Booking " + loadedPnr + " cancelled.");
                pnrField.setText("");
                loadedPnr = null;
                cancelButton.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "Booking was already removed.",
                        "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not cancel booking: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
