/**
 * Persistence contract for user authentication and ticket reservations.
 */
public interface ReservationRepository {

    String getStorageMode();

    boolean authenticate(String username, String password);

    Reservation createReservation(
            String passengerName,
            String trainNumber,
            String trainName,
            String classType,
            String journeyDate,
            String sourceStation,
            String destinationStation
    );

    Reservation findByPnr(String pnr);

    boolean cancelByPnr(String pnr);
}
