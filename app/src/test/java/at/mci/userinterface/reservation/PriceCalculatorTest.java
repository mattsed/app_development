package at.mci.userinterface.reservation;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;

import org.junit.Test;

public class PriceCalculatorTest {

    @Test
    public void nights_countsDaysBetweenDates() {
        assertEquals(3, PriceCalculator.nights(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 4)));
        assertEquals(0, PriceCalculator.nights(LocalDate.of(2027, 7, 4), LocalDate.of(2027, 7, 4)));
        assertEquals(0, PriceCalculator.nights(null, LocalDate.of(2027, 7, 4)));
    }

    @Test
    public void total_usesMemberOrGuestPrice() {
        // Member: 18 € x 2 people x 3 nights
        assertEquals(108, PriceCalculator.total(true, 2, 3));
        // Guest: 28 € x 1 person x 2 nights
        assertEquals(56, PriceCalculator.total(false, 1, 2));
    }

    @Test
    public void total_isZeroWithoutNightsOrGuests() {
        assertEquals(0, PriceCalculator.total(true, 0, 3));
        assertEquals(0, PriceCalculator.total(true, 2, 0));
    }
}
