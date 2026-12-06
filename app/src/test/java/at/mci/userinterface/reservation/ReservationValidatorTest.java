package at.mci.userinterface.reservation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.Map;

import org.junit.Test;

import at.mci.userinterface.reservation.ReservationValidator.Error;
import at.mci.userinterface.reservation.ReservationValidator.Field;

public class ReservationValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 6, 1);

    @Test
    public void validForm_hasNoErrors() {
        Map<Field, Error> errors = ReservationValidator.validate(TODAY, TODAY.plusDays(2), 2,
                "Max Mustermann", "max@huettenfreunde.at", TODAY);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void emptyForm_reportsEveryField() {
        Map<Field, Error> errors = ReservationValidator.validate(null, null, 0, " ", "", TODAY);
        assertEquals(Error.EMPTY, errors.get(Field.DATES));
        assertEquals(Error.OUT_OF_RANGE, errors.get(Field.GUESTS));
        assertEquals(Error.EMPTY, errors.get(Field.NAME));
        assertEquals(Error.EMPTY, errors.get(Field.EMAIL));
    }

    @Test
    public void wrongDates_areReported() {
        assertEquals(Error.IN_PAST, ReservationValidator.validate(TODAY.minusDays(1), TODAY.plusDays(1),
                2, "Max", "max@a.at", TODAY).get(Field.DATES));
        assertEquals(Error.NOT_IN_ORDER, ReservationValidator.validate(TODAY.plusDays(3), TODAY.plusDays(3),
                2, "Max", "max@a.at", TODAY).get(Field.DATES));
        assertEquals(Error.TOO_LONG, ReservationValidator.validate(TODAY, TODAY.plusDays(15),
                2, "Max", "max@a.at", TODAY).get(Field.DATES));
    }

    @Test
    public void invalidValues_areReported() {
        Map<Field, Error> errors = ReservationValidator.validate(TODAY, TODAY.plusDays(1), 13,
                "M", "max@", TODAY);
        assertEquals(Error.OUT_OF_RANGE, errors.get(Field.GUESTS));
        assertEquals(Error.TOO_SHORT, errors.get(Field.NAME));
        assertEquals(Error.INVALID, errors.get(Field.EMAIL));
    }
}
