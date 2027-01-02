/**
 * Immutable reservation record representing a booked train ticket.
 */
public class Reservation {

    private final String pnr;
    private final String passengerName;
    private final String trainNumber;
    private final String trainName;
    private final String classType;
    private final String journeyDate;
    private final String sourceStation;
    private final String destinationStation;

    public Reservation(
            String pnr,
            String passengerName,
            String trainNumber,
            String trainName,
            String classType,
            String journeyDate,
            String sourceStation,
            String destinationStation
    ) {
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.classType = classType;
        this.journeyDate = journeyDate;
        this.sourceStation = sourceStation;
        this.destinationStation = destinationStation;
    }

    public String getPnr() {
        return pnr;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public String getTrainName() {
        return trainName;
    }

    public String getClassType() {
        return classType;
    }

    public String getJourneyDate() {
        return journeyDate;
    }

    public String getSourceStation() {
        return sourceStation;
    }

    public String getDestinationStation() {
        return destinationStation;
    }

    public String toFormattedDetails() {
        return String.format(
                "PNR Number      : %s%n"
                        + "Passenger Name  : %s%n"
                        + "Train           : %s - %s%n"
                        + "Class           : %s%n"
                        + "Journey Date    : %s%n"
                        + "Route           : %s -> %s",
                pnr,
                passengerName,
                trainNumber,
                trainName,
                classType,
                journeyDate,
                sourceStation,
                destinationStation
        );
    }
}
