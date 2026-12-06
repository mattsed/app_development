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
    public void register_newMember_canLogInAfterwards() {
        User user = service.register(" Lisa ", "Huber", "Lisa.Register@Example.at", "geheim123");
        assertNotNull(user);
        assertEquals("Lisa Huber", user.getName());
        assertEquals("lisa.register@example.at", user.getEmail());

        User loggedIn = service.login("lisa.register@example.at", "geheim123");
        assertNotNull(loggedIn);
        assertEquals(user.getMemberNumber(), loggedIn.getMemberNumber());
        assertNotNull(service.login(user.getMemberNumber(), "geheim123"));
    }

    @Test
    public void register_existingEmail_fails() {
        assertNull(service.register("Max", "Zweiter", "MAX@huettenfreunde.at", "andersPW1"));
    }

    @Test
    public void login_wrongPasswordOrUnknownUser_fails() {
        assertNull(service.login("1001", "falsch123"));
        assertNull(service.login("1001", "HUETTE123"));
        assertNull(service.login("9999", "huette123"));
        assertNull(service.login(null, "huette123"));
    }
}
