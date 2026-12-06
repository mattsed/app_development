package at.mci.userinterface.reservation;

import java.time.LocalDate;

/** A reservation request for the Matratzenlager that the (fake) hut accepted. Immutable. */
public final class Reservation {

    private final String number;
    private final LocalDate arrival;
    private final LocalDate departure;
    private final int guests;
    private final String responsibleName;
    private final String responsibleEmail;
    private final int totalPrice;

    public Reservation(String number, LocalDate arrival, LocalDate departure, int guests,
                       String responsibleName, String responsibleEmail, int totalPrice) {
        this.number = number;
        this.arrival = arrival;
        this.departure = departure;
        this.guests = guests;
        this.responsibleName = responsibleName;
        this.responsibleEmail = responsibleEmail;
        this.totalPrice = totalPrice;
    }

    public String getNumber() {
        return number;
    }

    public LocalDate getArrival() {
        return arrival;
    }

    public LocalDate getDeparture() {
        return departure;
    }

    public int getGuests() {
        return guests;
    }

    /** The person who made the request and is the contact on the hut. */
    public String getResponsibleName() {
        return responsibleName;
    }

    public String getResponsibleEmail() {
        return responsibleEmail;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public int getNights() {
        return PriceCalculator.nights(arrival, departure);
    }
}
