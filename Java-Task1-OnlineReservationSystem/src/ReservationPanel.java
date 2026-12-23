import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ReservationPanel extends JPanel {
    private final JTextField passengerField = new JTextField(22);
    private final JTextField trainNumberField = new JTextField(10);
    private final JTextField trainNameField = new JTextField(22);
    private final JComboBox<String> classBox = new JComboBox<>(
            new String[]{"Sleeper (SL)", "AC 3 Tier (3A)", "AC 2 Tier (2A)", "AC First Class (1A)"});
    private final JTextField dateField = new JTextField(12);
    private final JTextField sourceField = new JTextField(20);
    private final JTextField destinationField = new JTextField(20);

    public ReservationPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UiStyle.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 6, 6, 6));

        UiStyle.styleField(passengerField);
        UiStyle.styleField(trainNumberField);
        UiStyle.styleField(trainNameField);
        UiStyle.styleField(dateField);
        UiStyle.styleField(sourceField);
        UiStyle.styleField(destinationField);
        classBox.setFont(UiStyle.BODY_FONT);
        classBox.setBackground(Color.WHITE);

        trainNameField.setEditable(false);
        trainNameField.setBackground(new Color(241, 245, 249));
        dateField.setText(LocalDate.now().plusDays(1).toString());

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addRow(card, gbc, 0, "Passenger Name", passengerField);

        JPanel trainRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        trainRow.setBackground(UiStyle.CARD);
        trainRow.add(trainNumberField);
        JButton lookupButton = UiStyle.secondaryButton("Find Train");
        trainRow.add(new JLabel("   "));
        trainRow.add(lookupButton);
        addRow(card, gbc, 1, "Train Number", trainRow);

        JLabel hint = UiStyle.mutedLabel("Available train numbers: 12301, 12951, 12627, 12002, 12430");
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 6, 6, 6);
        card.add(hint, gbc);
        gbc.insets = new Insets(6, 6, 6, 6);

        addRow(card, gbc, 3, "Train Name (auto)", trainNameField);
        addRow(card, gbc, 4, "Class Type", classBox);
        addRow(card, gbc, 5, "Journey Date (YYYY-MM-DD)", dateField);
        addRow(card, gbc, 6, "Source Station", sourceField);
        addRow(card, gbc, 7, "Destination Station", destinationField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(UiStyle.BG);
        JButton clearButton = UiStyle.secondaryButton("Clear Form");
        JButton bookButton = UiStyle.accentButton("Book Ticket");
        actions.add(clearButton);
        actions.add(bookButton);

        add(card, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        lookupButton.addActionListener(e -> lookupTrainName());
        trainNumberField.addActionListener(e -> lookupTrainName());
        trainNumberField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (!trainNumberField.getText().trim().isEmpty()) {
                    lookupTrainName();
                }
            }
        });
        clearButton.addActionListener(e -> clearForm());
        bookButton.addActionListener(e -> handleBooking());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(UiStyle.label(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private String lookupTrainName() {
        String text = trainNumberField.getText().trim();
        trainNameField.setText("");

        int trainNumber;
        try {
            trainNumber = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }

        try {
            String name = Database.findTrainName(trainNumber);
            if (name != null) {
                trainNameField.setText(name);
            }
            return name;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void handleBooking() {
        String passenger = passengerField.getText().trim();
        String trainNoText = trainNumberField.getText().trim();
        String classType = (String) classBox.getSelectedItem();
        String dateText = dateField.getText().trim();
        String source = sourceField.getText().trim();
        String destination = destinationField.getText().trim();

        if (passenger.isEmpty() || trainNoText.isEmpty() || dateText.isEmpty()
                || source.isEmpty() || destination.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (source.equalsIgnoreCase(destination)) {
            JOptionPane.showMessageDialog(this, "Source and destination stations must be different.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int trainNumber;
        try {
            trainNumber = Integer.parseInt(trainNoText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Train number must be numeric.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Use YYYY-MM-DD format for the journey date.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String trainName = lookupTrainName();
        if (trainName == null) {
            JOptionPane.showMessageDialog(this, "Train number not found. Try 12301, 12951, 12627, 12002, or 12430.",
                    "Invalid Train", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String pnr = Database.createReservation(
                    passenger, trainNumber, trainName, classType, dateText, source, destination);
            Reservation saved = new Reservation(
                    pnr, passenger, trainNumber, trainName, classType, dateText, source, destination);

            JOptionPane.showMessageDialog(this,
                    "Booking confirmed!\n\n" + saved.toSummary(),
                    "Reservation Confirmed", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not save booking: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        passengerField.setText("");
        trainNumberField.setText("");
        trainNameField.setText("");
        classBox.setSelectedIndex(0);
        dateField.setText(LocalDate.now().plusDays(1).toString());
        sourceField.setText("");
        destinationField.setText("");
    }
}
