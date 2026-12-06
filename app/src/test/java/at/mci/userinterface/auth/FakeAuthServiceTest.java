package at.mci.userinterface.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class FakeAuthServiceTest {

    private final FakeAuthService service = new FakeAuthService();

    @Test
    public void login_withEmail_ignoresCaseAndSpaces() {
        User user = service.login("  MAX@huettenfreunde.at ", "huette123");
        assertNotNull(user);
        assertEquals("1001", user.getMemberNumber());
    }

    @Test
    public void login_withMemberNumber_works() {
        User user = service.login("1002", "laengental");
        assertNotNull(user);
        assertEquals("Anna Berger", user.getName());
    }

    @Test
    public void login_wrongPasswordOrUnknownUser_fails() {
        assertNull(service.login("1001", "falsch123"));
        assertNull(service.login("1001", "HUETTE123"));
        assertNull(service.login("9999", "huette123"));
        assertNull(service.login(null, "huette123"));
    }
}
