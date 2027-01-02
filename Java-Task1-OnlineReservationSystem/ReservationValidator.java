import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Pure input validation helpers shared by the reservation Swing UI and unit tests.
 */
public class ReservationValidator {

    private static final DateTimeFormatter STRICT_DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public static String validateBooking(
            String passengerName,
            String trainNumber,
            String journeyDate,
            String source,
            String destination
    ) {
        if (isBlank(passengerName)) {
            return "Passenger name is required.";
        }
        if (isBlank(trainNumber) || !trainNumber.trim().matches("\\d+")) {
            return "Train number must contain digits only.";
        }
        if (TrainCatalog.lookupTrainName(trainNumber) == null) {
            return "Unknown train number. Pick one from the listed trains.";
        }
        if (!isValidDate(journeyDate)) {
            return "Date of journey must be a valid date in YYYY-MM-DD format.";
        }
        if (isBlank(source)) {
            return "Source station is required.";
        }
        if (isBlank(destination)) {
            return "Destination station is required.";
        }
        if (source.trim().equalsIgnoreCase(destination.trim())) {
            return "Source and destination stations cannot be the same.";
        }
        return null;
    }

    public static boolean isValidDate(String rawDate) {
        if (isBlank(rawDate)) {
            return false;
        }
        try {
            LocalDate.parse(rawDate.trim(), STRICT_DATE);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
