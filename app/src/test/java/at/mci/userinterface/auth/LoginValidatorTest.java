package at.mci.userinterface.auth;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import at.mci.userinterface.auth.LoginValidator.Result;

public class LoginValidatorTest {

    @Test
    public void identifier_emptyOrBlank_isEmpty() {
        assertEquals(Result.EMPTY, LoginValidator.validateIdentifier(""));
        assertEquals(Result.EMPTY, LoginValidator.validateIdentifier("   "));
        assertEquals(Result.EMPTY, LoginValidator.validateIdentifier(null));
    }

    @Test
    public void identifier_emailOrMemberNumber_isOk() {
        assertEquals(Result.OK, LoginValidator.validateIdentifier("max@huettenfreunde.at"));
        assertEquals(Result.OK, LoginValidator.validateIdentifier("  max@huettenfreunde.at  "));
        assertEquals(Result.OK, LoginValidator.validateIdentifier("1001"));
        assertEquals(Result.OK, LoginValidator.validateIdentifier("12345678"));
    }

    @Test
    public void identifier_otherInput_isInvalid() {
        assertEquals(Result.INVALID, LoginValidator.validateIdentifier("max"));
        assertEquals(Result.INVALID, LoginValidator.validateIdentifier("max@huettenfreunde"));
        assertEquals(Result.INVALID, LoginValidator.validateIdentifier("123"));
        assertEquals(Result.INVALID, LoginValidator.validateIdentifier("123456789"));
    }

    @Test
    public void password_checksEmptyAndMinLength() {
        assertEquals(Result.EMPTY, LoginValidator.validatePassword(""));
        assertEquals(Result.EMPTY, LoginValidator.validatePassword(null));
        assertEquals(Result.INVALID, LoginValidator.validatePassword("12345"));
        assertEquals(Result.OK, LoginValidator.validatePassword("123456"));
    }
}
