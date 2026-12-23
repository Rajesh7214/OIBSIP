import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class CancelPanel extends JPanel {
    private final JTextField pnrField = new JTextField(16);
    private final JTextArea detailsArea = new JTextArea(10, 40);
    private final JButton cancelButton = UiStyle.dangerButton("Confirm Cancellation");
    private String loadedPnr;

    public CancelPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UiStyle.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 6, 6, 6));

        UiStyle.styleField(pnrField);
        UiStyle.styleArea(detailsArea);

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setBackground(UiStyle.CARD);
        searchRow.add(UiStyle.label("PNR Number"));
        searchRow.add(pnrField);
        JButton fetchButton = UiStyle.primaryButton("Fetch Booking");
        searchRow.add(fetchButton);

        detailsArea.setEditable(false);
        detailsArea.setText("Enter a PNR number and click Fetch Booking to view details.");

        JScrollPane scroll = new JScrollPane(detailsArea);
        scroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER, 1, true));

        card.add(searchRow, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomRow.setBackground(UiStyle.BG);
        cancelButton.setEnabled(false);
        bottomRow.add(cancelButton);

        add(card, BorderLayout.CENTER);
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
