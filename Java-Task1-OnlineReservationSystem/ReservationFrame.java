import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.Map;

/**
 * Main tabbed Swing GUI with Reservation booking and PNR Cancellation forms.
 */
public class ReservationFrame extends JFrame {

    private final ReservationRepository repository;
    private final String loggedInUser;

    // Booking fields
    private final JTextField passengerField = new JTextField(20);
    private final JTextField trainNumberField = new JTextField(20);
    private final JTextField trainNameField = new JTextField(20);
    private final JComboBox<String> classCombo = new JComboBox<>(TrainCatalog.getClassTypes());
    private final JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString(), 20);
    private final JTextField sourceField = new JTextField(20);
    private final JTextField destField = new JTextField(20);

    // Cancellation fields
    private final JTextField pnrField = new JTextField(16);
    private final JTextArea cancelDetailsArea = new JTextArea(9, 36);
    private final JButton confirmCancelButton = new JButton("Confirm Cancellation");
    private Reservation fetchedReservation = null;

    public ReservationFrame(ReservationRepository repository, String loggedInUser) {
        this.repository = repository;
        this.loggedInUser = loggedInUser;

        setTitle("Online Reservation System — " + loggedInUser);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 500);
        setLocationRelativeTo(null);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());

        // Top bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 64, 175));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel heading = new JLabel("Online Reservation System");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginFrame(repository).setVisible(true);
            dispose();
        });

        header.add(heading, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book Ticket", buildBookingPanel());
        tabs.addTab("Cancel Ticket", buildCancellationPanel());

        // Footer showing active storage mode
        JLabel statusBar = new JLabel("User: " + loggedInUser + "   |   Storage: " + repository.getStorageMode());
        statusBar.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        statusBar.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusBar.setForeground(new Color(71, 85, 105));

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(statusBar, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel buildBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;

        trainNameField.setEditable(false);
        trainNameField.setBackground(new Color(241, 245, 249));

        // Auto-populate train name whenever train number changes
        trainNumberField.getDocument().addDocumentListener(new DocumentListener() {
            private void updateTrainName() {
                String name = TrainCatalog.lookupTrainName(trainNumberField.getText());
                trainNameField.setText(name == null ? "" : name);
            }

            @Override public void insertUpdate(DocumentEvent e) { updateTrainName(); }
            @Override public void removeUpdate(DocumentEvent e) { updateTrainName(); }
            @Override public void changedUpdate(DocumentEvent e) { updateTrainName(); }
        });

        addRow(form, gc, 0, "Passenger Name:", passengerField);
        addRow(form, gc, 1, "Train Number:", trainNumberField);
        addRow(form, gc, 2, "Train Name (Auto):", trainNameField);
        addRow(form, gc, 3, "Class Type:", classCombo);
        addRow(form, gc, 4, "Date (YYYY-MM-DD):", dateField);
        addRow(form, gc, 5, "Source Station:", sourceField);
        addRow(form, gc, 6, "Destination Station:", destField);

        JButton bookBtn = new JButton("Insert / Book Ticket");
        bookBtn.setBackground(new Color(16, 185, 129));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.addActionListener(e -> handleBook());

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> clearBookingForm());

        JButton listTrainsBtn = new JButton("View Train Numbers");
        listTrainsBtn.addActionListener(e -> showTrainList());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.add(listTrainsBtn);
        actions.add(clearBtn);
        actions.add(bookBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCancellationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("PNR Number:"));
        top.add(pnrField);

        JButton fetchBtn = new JButton("Fetch Booking");
        fetchBtn.addActionListener(e -> handleFetch());
        top.add(fetchBtn);

        cancelDetailsArea.setEditable(false);
        cancelDetailsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        cancelDetailsArea.setText("Enter a PNR number and click 'Fetch Booking' to view details.");

        confirmCancelButton.setEnabled(false);
        confirmCancelButton.setBackground(new Color(239, 68, 68));
        confirmCancelButton.setForeground(Color.WHITE);
        confirmCancelButton.addActionListener(e -> handleCancel());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(confirmCancelButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(cancelDetailsArea), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints gc, int row, String label, java.awt.Component comp) {
        gc.gridx = 0; gc.gridy = row; gc.fill = GridBagConstraints.NONE; gc.weightx = 0;
        panel.add(new JLabel(label), gc);
        gc.gridx = 1; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;
        panel.add(comp, gc);
    }

    private void handleBook() {
        String passenger = passengerField.getText().trim();
        String trainNo = trainNumberField.getText().trim();
        String classType = (String) classCombo.getSelectedItem();
        String journeyDate = dateField.getText().trim();
        String source = sourceField.getText().trim();
        String dest = destField.getText().trim();

        String error = ReservationValidator.validateBooking(passenger, trainNo, journeyDate, source, dest);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String trainName = TrainCatalog.lookupTrainName(trainNo);
        Reservation res = repository.createReservation(
                passenger, trainNo, trainName, classType, journeyDate, source, dest
        );

        pnrField.setText(res.getPnr());
        JOptionPane.showMessageDialog(
                this,
                "Ticket booked successfully!\n\n" + res.toFormattedDetails(),
                "Booking Confirmed — " + res.getPnr(),
                JOptionPane.INFORMATION_MESSAGE
        );
        clearBookingForm();
    }

    private void handleFetch() {
        String pnr = pnrField.getText().trim();
        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a PNR number.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reservation res = repository.findByPnr(pnr);
        if (res == null) {
            fetchedReservation = null;
            confirmCancelButton.setEnabled(false);
            cancelDetailsArea.setText("No booking found for PNR: " + pnr);
            return;
        }

        fetchedReservation = res;
        cancelDetailsArea.setText(res.toFormattedDetails());
        confirmCancelButton.setEnabled(true);
    }

    private void handleCancel() {
        if (fetchedReservation == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel booking " + fetchedReservation.getPnr() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean removed = repository.cancelByPnr(fetchedReservation.getPnr());
        if (removed) {
            JOptionPane.showMessageDialog(
                    this,
                    "Reservation " + fetchedReservation.getPnr() + " has been cancelled.",
                    "Cancelled",
                    JOptionPane.INFORMATION_MESSAGE
            );
            cancelDetailsArea.setText("Reservation " + fetchedReservation.getPnr() + " was cancelled and removed.");
            pnrField.setText("");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not cancel reservation. It may already have been removed.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        fetchedReservation = null;
        confirmCancelButton.setEnabled(false);
    }

    private void clearBookingForm() {
        passengerField.setText("");
        trainNumberField.setText("");
        trainNameField.setText("");
        sourceField.setText("");
        destField.setText("");
        classCombo.setSelectedIndex(0);
    }

    private void showTrainList() {
        StringBuilder sb = new StringBuilder("Available Trains (enter the number to auto-fill):\n\n");
        for (Map.Entry<String, String> entry : TrainCatalog.getAllTrains().entrySet()) {
            sb.append(entry.getKey()).append("  —  ").append(entry.getValue()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Train Directory", JOptionPane.INFORMATION_MESSAGE);
    }
}
