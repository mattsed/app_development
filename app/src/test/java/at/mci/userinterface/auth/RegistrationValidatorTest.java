package at.mci.userinterface.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.junit.Test;

import at.mci.userinterface.auth.RegistrationValidator.Error;
import at.mci.userinterface.auth.RegistrationValidator.Field;

public class RegistrationValidatorTest {

    @Test
    public void validForm_hasNoErrors() {
        Map<Field, Error> errors = RegistrationValidator.validate(
                "Lisa", "Huber", "lisa@example.at", "geheim123", "geheim123", true);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void emptyForm_reportsEveryField() {
        Map<Field, Error> errors = RegistrationValidator.validate("", " ", "", "", "", false);
        assertEquals(Error.EMPTY, errors.get(Field.FIRST_NAME));
        assertEquals(Error.EMPTY, errors.get(Field.LAST_NAME));
        assertEquals(Error.EMPTY, errors.get(Field.EMAIL));
        assertEquals(Error.EMPTY, errors.get(Field.PASSWORD));
        assertEquals(Error.EMPTY, errors.get(Field.PASSWORD_REPEAT));
        assertEquals(Error.NOT_ACCEPTED, errors.get(Field.TERMS));
    }

    @Test
    public void invalidValues_areReported() {
        Map<Field, Error> errors = RegistrationValidator.validate(
                "L", "Huber", "lisa@", "123", "1234", true);
        assertEquals(Error.TOO_SHORT, errors.get(Field.FIRST_NAME));
        assertEquals(Error.INVALID, errors.get(Field.EMAIL));
        assertEquals(Error.TOO_SHORT, errors.get(Field.PASSWORD));
        assertEquals(Error.MISMATCH, errors.get(Field.PASSWORD_REPEAT));
        assertEquals(4, errors.size());
    }
}
