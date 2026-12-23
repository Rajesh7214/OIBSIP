public class Reservation {
    public final String pnr;
    public final String passengerName;
    public final int trainNumber;
    public final String trainName;
    public final String classType;
    public final String journeyDate;
    public final String source;
    public final String destination;

    public Reservation(
            String pnr,
            String passengerName,
            int trainNumber,
            String trainName,
            String classType,
            String journeyDate,
            String source,
            String destination) {
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.classType = classType;
        this.journeyDate = journeyDate;
        this.source = source;
        this.destination = destination;
    }

    public String toSummary() {
        return "PNR: " + pnr + "\n"
                + "Passenger: " + passengerName + "\n"
                + "Train: " + trainNumber + " - " + trainName + "\n"
                + "Class: " + classType + "\n"
                + "Journey Date: " + journeyDate + "\n"
                + "Route: " + source + " to " + destination;
    }
}
