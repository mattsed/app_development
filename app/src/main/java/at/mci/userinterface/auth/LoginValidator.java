package at.mci.userinterface.auth;

import java.util.regex.Pattern;

/**
 * Checks the login form input before anything is sent to the auth service.
 * Plain Java (no Android classes), so it can be covered by local unit tests.
 */
public final class LoginValidator {

    public enum Result { OK, EMPTY, INVALID }

    public static final int MIN_PASSWORD_LENGTH = 6;

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Member numbers are 4 to 8 digits. */
    private static final Pattern MEMBER_NUMBER = Pattern.compile("^\\d{4,8}$");

    private LoginValidator() {
    }

    /** The first field accepts either an e-mail address or a member number. */
    public static Result validateIdentifier(String input) {
        String value = input == null ? "" : input.trim();
        if (value.isEmpty()) {
            return Result.EMPTY;
        }
        return isEmail(value) || isMemberNumber(value) ? Result.OK : Result.INVALID;
    }

    public static Result validatePassword(String input) {
        if (input == null || input.isEmpty()) {
            return Result.EMPTY;
        }
        return input.length() >= MIN_PASSWORD_LENGTH ? Result.OK : Result.INVALID;
    }

    public static boolean isEmail(String value) {
        return value != null && EMAIL.matcher(value.trim()).matches();
    }

    public static boolean isMemberNumber(String value) {
        return value != null && MEMBER_NUMBER.matcher(value.trim()).matches();
    }
}
