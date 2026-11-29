package uz.pdp.service;

import org.junit.jupiter.api.Test;
import uz.pdp.exception.ForbiddenException;
import uz.pdp.exception.TooManyAttemptsException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetupGuardTest {

    private static final String KEY = "a-very-long-secret-key-123";

    private SetupGuard guard(String key) {
        return new SetupGuard(key, new LoginAttemptService());
    }

    @Test
    void disabledWhenKeyMissingOrTooShort() {
        assertFalse(guard("").isEnabled());
        assertFalse(guard(null).isEnabled());
        assertFalse(guard("short-key").isEnabled());
        assertThrows(ForbiddenException.class, () -> guard("").verify("anything"));
        assertThrows(ForbiddenException.class, () -> guard("short-key").verify("short-key"));
    }

    @Test
    void acceptsCorrectKey() {
        SetupGuard g = guard(KEY);
        assertTrue(g.isEnabled());
        assertDoesNotThrow(() -> g.verify(KEY));
        assertDoesNotThrow(() -> g.verify("  " + KEY + "  "));
    }

    @Test
    void rejectsWrongOrEmptyKey() {
        SetupGuard g = guard(KEY);
        assertThrows(ForbiddenException.class, () -> g.verify("wrong"));
        assertThrows(ForbiddenException.class, () -> g.verify(null));
        assertThrows(ForbiddenException.class, () -> g.verify(""));
    }

    @Test
    void locksAfterThreeWrongAttempts() {
        SetupGuard g = guard(KEY);
        assertThrows(ForbiddenException.class, () -> g.verify("x1"));
        assertThrows(ForbiddenException.class, () -> g.verify("x2"));
        assertThrows(TooManyAttemptsException.class, () -> g.verify("x3"));
        // qulfdan keyin to'g'ri kalit ham o'tmaydi
        assertThrows(TooManyAttemptsException.class, () -> g.verify(KEY));
    }
}
