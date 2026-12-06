package at.mci.userinterface.reservation;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

import at.mci.userinterface.auth.LoginValidator;

/** Checks the reservation form. Returns one error per field; an empty map means the form is valid. */
public final class ReservationValidator {

    public static final int MIN_GUESTS = 1;
    public static final int MAX_GUESTS = 12;
    public static final int MAX_NIGHTS = 14;
    public static final int MIN_NAME_LENGTH = 2;

    public enum Field { DATES, GUESTS, NAME, EMAIL }

    public enum Error { EMPTY, IN_PAST, NOT_IN_ORDER, TOO_LONG, OUT_OF_RANGE, TOO_SHORT, INVALID }

    private ReservationValidator() {
    }

    public static Map<Field, Error> validate(LocalDate arrival, LocalDate departure, int guests,
                                             String name, String email, LocalDate today) {
        Map<Field, Error> errors = new EnumMap<>(Field.class);

        if (arrival == null || departure == null) {
            errors.put(Field.DATES, Error.EMPTY);
        } else if (arrival.isBefore(today)) {
            errors.put(Field.DATES, Error.IN_PAST);
        } else if (!departure.isAfter(arrival)) {
            errors.put(Field.DATES, Error.NOT_IN_ORDER);
        } else if (PriceCalculator.nights(arrival, departure) > MAX_NIGHTS) {
            errors.put(Field.DATES, Error.TOO_LONG);
        }

        if (guests < MIN_GUESTS || guests > MAX_GUESTS) {
            errors.put(Field.GUESTS, Error.OUT_OF_RANGE);
        }

        String trimmedName = name == null ? "" : name.trim();
        if (trimmedName.isEmpty()) {
            errors.put(Field.NAME, Error.EMPTY);
        } else if (trimmedName.length() < MIN_NAME_LENGTH) {
            errors.put(Field.NAME, Error.TOO_SHORT);
        }

        String trimmedEmail = email == null ? "" : email.trim();
        if (trimmedEmail.isEmpty()) {
            errors.put(Field.EMAIL, Error.EMPTY);
        } else if (!LoginValidator.isEmail(trimmedEmail)) {
            errors.put(Field.EMAIL, Error.INVALID);
        }
        return errors;
    }
}
