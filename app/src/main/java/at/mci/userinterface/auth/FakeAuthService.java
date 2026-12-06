package at.mci.userinterface.auth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * FAKE login and registration for the prototype: the member accounts live in memory.
 * Accounts created with register() are lost when the app process ends.
 * Replace this class with a real backend call once the club's server exists.
 */
public class FakeAuthService {

    private static final class Account {
        final User user;
        final String password;

        Account(User user, String password) {
            this.user = user;
            this.password = password;
        }
    }

    // static: shared by all screens, so a member registered in RegisterActivity can log in on MainActivity.
    private static final List<Account> ACCOUNTS = new ArrayList<>(Arrays.asList(
            new Account(new User("1001", "Max Mustermann", "max@huettenfreunde.at"), "huette123"),
            new Account(new User("1002", "Anna Berger", "anna@huettenfreunde.at"), "laengental")
    ));

    private static int nextMemberNumber = 1003;

    /**
     * @param identifier e-mail address (case-insensitive) or member number
     * @return the matching user, or null if the identifier or password is wrong
     */
    public User login(String identifier, String password) {
        if (identifier == null || password == null) {
            return null;
        }
        String id = identifier.trim().toLowerCase(Locale.ROOT);
        synchronized (ACCOUNTS) {
            for (Account account : ACCOUNTS) {
                boolean idMatches = id.equals(account.user.getEmail().toLowerCase(Locale.ROOT))
                        || id.equals(account.user.getMemberNumber());
                if (idMatches && account.password.equals(password)) {
                    return account.user;
                }
            }
        }
        return null;
    }

    /**
     * Creates a new member account with the next free member number.
     * Expects input that already passed RegistrationValidator.
     *
     * @return the new user, or null if the e-mail address is already registered
     */
    public User register(String firstName, String lastName, String email, String password) {
        String mail = email.trim().toLowerCase(Locale.ROOT);
        synchronized (ACCOUNTS) {
            if (isEmailRegistered(mail)) {
                return null;
            }
            String name = firstName.trim() + " " + lastName.trim();
            User user = new User(String.valueOf(nextMemberNumber++), name, mail);
            ACCOUNTS.add(new Account(user, password));
            return user;
        }
    }

    public boolean isEmailRegistered(String email) {
        if (email == null) {
            return false;
        }
        String mail = email.trim().toLowerCase(Locale.ROOT);
        synchronized (ACCOUNTS) {
            for (Account account : ACCOUNTS) {
                if (account.user.getEmail().equalsIgnoreCase(mail)) {
                    return true;
                }
            }
        }
        return false;
    }
}
