package at.mci.userinterface.auth;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers the logged-in member across app starts ("Angemeldet bleiben").
 * Only stores name, e-mail and member number, never the password.
 */
public class SessionManager {

    private static final String PREFS_NAME = "session";
    private static final String KEY_MEMBER_NUMBER = "member_number";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void save(User user) {
        prefs.edit()
                .putString(KEY_MEMBER_NUMBER, user.getMemberNumber())
                .putString(KEY_NAME, user.getName())
                .putString(KEY_EMAIL, user.getEmail())
                .apply();
    }

    /** @return the remembered user, or null if nobody chose "Angemeldet bleiben". */
    public User getSavedUser() {
        String memberNumber = prefs.getString(KEY_MEMBER_NUMBER, null);
        if (memberNumber == null) {
            return null;
        }
        return new User(memberNumber, prefs.getString(KEY_NAME, ""), prefs.getString(KEY_EMAIL, ""));
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
