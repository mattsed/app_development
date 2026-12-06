package at.mci.userinterface.auth;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * FAKE login for the prototype: the member accounts are hard-coded here.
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

    private static final List<Account> ACCOUNTS = Arrays.asList(
            new Account(new User("1001", "Max Mustermann", "max@huettenfreunde.at"), "huette123"),
            new Account(new User("1002", "Anna Berger", "anna@huettenfreunde.at"), "laengental")
    );

    /**
     * @param identifier e-mail address (case-insensitive) or member number
     * @return the matching user, or null if the identifier or password is wrong
     */
    public User login(String identifier, String password) {
        if (identifier == null || password == null) {
            return null;
        }
        String id = identifier.trim().toLowerCase(Locale.ROOT);
        for (Account account : ACCOUNTS) {
            boolean idMatches = id.equals(account.user.getEmail().toLowerCase(Locale.ROOT))
                    || id.equals(account.user.getMemberNumber());
            if (idMatches && account.password.equals(password)) {
                return account.user;
            }
        }
        return null;
    }
}
