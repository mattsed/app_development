package at.mci.userinterface.reservation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Nights and total price of a stay in the Matratzenlager (shared dormitory).
 * Demo prices in whole euros per person and night.
 */
public final class PriceCalculator {

    public static final int MEMBER_PRICE = 18;
    public static final int GUEST_PRICE = 28;

    private PriceCalculator() {
    }

    /** Number of nights between arrival and departure; 0 if the dates are missing or not in order. */
    public static int nights(LocalDate arrival, LocalDate departure) {
        if (arrival == null || departure == null || !departure.isAfter(arrival)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(arrival, departure);
    }

    public static int pricePerNight(boolean member) {
        return member ? MEMBER_PRICE : GUEST_PRICE;
    }

    public static int total(boolean member, int guests, int nights) {
        if (guests <= 0 || nights <= 0) {
            return 0;
        }
        return pricePerNight(member) * guests * nights;
    }
}
