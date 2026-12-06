package at.mci.userinterface.reservation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;

import org.junit.Before;
import org.junit.Test;

public class FakeReservationServiceTest {

    /** 2027-07-03 is a Saturday: only 4 beds left. */
    private static final LocalDate SATURDAY = LocalDate.of(2027, 7, 3);
    /** 2027-07-05 is a Monday. */
    private static final LocalDate MONDAY = LocalDate.of(2027, 7, 5);

    private final FakeReservationService service = new FakeReservationService();

    @Before
    public void setUp() {
        FakeReservationService.resetForTests();
    }

    @Test
    public void saturday_isAlmostFull() {
        assertEquals(4, service.freePlaces(SATURDAY, SATURDAY.plusDays(1)));
        assertNull(service.book(SATURDAY, SATURDAY.plusDays(1), 5, true,
                "Max Mustermann", "max@huettenfreunde.at"));
    }

    @Test
    public void booking_returnsNumberAndPrice() {
        Reservation r = service.book(MONDAY, MONDAY.plusDays(2), 2, true,
                " Max Mustermann ", "Max@Huettenfreunde.at");
        assertNotNull(r);
        assertEquals("LT-2027-0001", r.getNumber());
        assertEquals(2, r.getNights());
        assertEquals(72, r.getTotalPrice());
        assertEquals("Max Mustermann", r.getResponsibleName());
        assertEquals("max@huettenfreunde.at", r.getResponsibleEmail());
    }

    @Test
    public void booking_reducesFreePlaces() {
        int before = service.freePlaces(MONDAY, MONDAY.plusDays(1));
        assertNotNull(service.book(MONDAY, MONDAY.plusDays(1), 2, false,
                "Anna Berger", "anna@huettenfreunde.at"));
        assertEquals(before - 2, service.freePlaces(MONDAY, MONDAY.plusDays(1)));
    }

    @Test
    public void stayOverSaturday_isLimitedByTheFullestNight() {
        assertEquals(4, service.freePlaces(SATURDAY.minusDays(1), SATURDAY.plusDays(2)));
    }
}
