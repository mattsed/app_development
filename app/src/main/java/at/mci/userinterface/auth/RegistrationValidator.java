package at.mci.userinterface.auth;

import java.util.EnumMap;
import java.util.Map;

/**
 * Checks the registration form. Returns one error per field that is not OK.
 * Plain Java (no Android classes), so it can be covered by local unit tests.
 */
public final class RegistrationValidator {

    public enum Field { FIRST_NAME, LAST_NAME, EMAIL, PASSWORD, PASSWORD_REPEAT, TERMS }

    public enum Error { EMPTY, TOO_SHORT, INVALID, MISMATCH, NOT_ACCEPTED }

    public static final int MIN_NAME_LENGTH = 2;

    private RegistrationValidator() {
    }

    /** @return the errors by field; an empty map means the form is valid. */
    public static Map<Field, Error> validate(String firstName, String lastName, String email,
                                             String password, String passwordRepeat,
                                             boolean termsAccepted) {
        Map<Field, Error> errors = new EnumMap<>(Field.class);

        checkName(Field.FIRST_NAME, firstName, errors);
        checkName(Field.LAST_NAME, lastName, errors);

        String mail = trim(email);
        if (mail.isEmpty()) {
            errors.put(Field.EMAIL, Error.EMPTY);
        } else if (!LoginValidator.isEmail(mail)) {
            errors.put(Field.EMAIL, Error.INVALID);
        }

        String pw = password == null ? "" : password;
        if (pw.isEmpty()) {
            errors.put(Field.PASSWORD, Error.EMPTY);
        } else if (pw.length() < LoginValidator.MIN_PASSWORD_LENGTH) {
            errors.put(Field.PASSWORD, Error.TOO_SHORT);
        }

        String repeat = passwordRepeat == null ? "" : passwordRepeat;
        if (repeat.isEmpty()) {
            errors.put(Field.PASSWORD_REPEAT, Error.EMPTY);
        } else if (!repeat.equals(pw)) {
            errors.put(Field.PASSWORD_REPEAT, Error.MISMATCH);
        }

        if (!termsAccepted) {
            errors.put(Field.TERMS, Error.NOT_ACCEPTED);
        }
        return errors;
    }

    private static void checkName(Field field, String value, Map<Field, Error> errors) {
        String name = trim(value);
        if (name.isEmpty()) {
            errors.put(field, Error.EMPTY);
        } else if (name.length() < MIN_NAME_LENGTH) {
            errors.put(field, Error.TOO_SHORT);
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
