package at.mci.userinterface.reservation;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stand-in for the hut's booking system for the Matratzenlager. Everything lives in memory and is
 * lost when the app process ends. Other guests' bookings are simulated: Saturdays are almost full,
 * Fridays half full, the other days a little occupied. Later this can be replaced by a real backend.
 */
public final class FakeReservationService {

    /** Beds in the Matratzenlager. */
    public static final int CAPACITY = 24;

    private static final List<Reservation> RESERVATIONS = new ArrayList<>();
    private static int nextNumber = 1;

    /** Beds that are free in every night of the stay. */
    public synchronized int freePlaces(LocalDate arrival, LocalDate departure) {
        int nights = PriceCalculator.nights(arrival, departure);
        if (nights == 0) {
            return 0;
        }
        int free = CAPACITY;
        for (int i = 0; i < nights; i++) {
            LocalDate night = arrival.plusDays(i);
            free = Math.min(free, CAPACITY - simulatedOccupancy(night) - bookedInApp(night));
        }
        return Math.max(free, 0);
    }

    /**
     * Books the stay if enough beds are free.
     *
     * @return the accepted reservation with its number, or null if there are not enough beds
     */
    public synchronized Reservation book(LocalDate arrival, LocalDate departure, int guests,
                                         boolean member, String responsibleName, String responsibleEmail) {
        if (guests <= 0 || freePlaces(arrival, departure) < guests) {
            return null;
        }
        int nights = PriceCalculator.nights(arrival, departure);
        String number = String.format(Locale.ROOT, "LT-%d-%04d", arrival.getYear(), nextNumber++);
        Reservation reservation = new Reservation(number, arrival, departure, guests,
                responsibleName.trim(), responsibleEmail.trim().toLowerCase(Locale.ROOT),
                PriceCalculator.total(member, guests, nights));
        RESERVATIONS.add(reservation);
        return reservation;
    }

    /** Beds already taken by other (made-up) guests in the given night. Deterministic. */
    static int simulatedOccupancy(LocalDate night) {
        DayOfWeek day = night.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY) {
            return CAPACITY - 4;
        }
        if (day == DayOfWeek.FRIDAY) {
            return CAPACITY / 2;
        }
        return (night.getDayOfYear() * 7) % (CAPACITY / 3);
    }

    private static int bookedInApp(LocalDate night) {
        int booked = 0;
        for (Reservation r : RESERVATIONS) {
            if (!night.isBefore(r.getArrival()) && night.isBefore(r.getDeparture())) {
                booked += r.getGuests();
            }
        }
        return booked;
    }

    /** Only for unit tests: forget all bookings made in the app. */
    static synchronized void resetForTests() {
        RESERVATIONS.clear();
        nextNumber = 1;
    }
}
