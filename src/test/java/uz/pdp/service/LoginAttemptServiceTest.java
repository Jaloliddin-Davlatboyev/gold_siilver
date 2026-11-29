package uz.pdp.service;

import org.junit.jupiter.api.Test;
import uz.pdp.exception.TooManyAttemptsException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptServiceTest {

    /** Vaqtni qo'lda boshqariladigan variant */
    static class TestClockService extends LoginAttemptService {
        Instant time = Instant.parse("2026-11-29T10:00:00Z");

        @Override
        protected Instant now() {
            return time;
        }
    }

    @Test
    void locksForThirtyMinutesAfterThreeFailures() {
        TestClockService s = new TestClockService();

        assertEquals(2, s.recordFailure("901112233"));
        assertEquals(1, s.recordFailure("901112233"));
        assertThrows(TooManyAttemptsException.class, () -> s.recordFailure("901112233"));

        TooManyAttemptsException locked =
                assertThrows(TooManyAttemptsException.class, () -> s.checkNotLocked("901112233"));
        assertTrue(locked.getMessage().contains("30 daqiqa"));

        s.time = s.time.plusSeconds(29 * 60);
        assertThrows(TooManyAttemptsException.class, () -> s.checkNotLocked("901112233"));

        s.time = s.time.plusSeconds(2 * 60);
        assertDoesNotThrow(() -> s.checkNotLocked("901112233"));
        assertEquals(2, s.recordFailure("901112233"));
    }

    @Test
    void successResetsCounterAndOtherPhonesAreIndependent() {
        TestClockService s = new TestClockService();

        s.recordFailure("901112233");
        s.recordFailure("901112233");
        s.recordSuccess("901112233");
        assertEquals(2, s.recordFailure("901112233"));
        assertEquals(2, s.recordFailure("909998877"));
    }

    @Test
    void oldFailuresAreForgottenAfterThirtyMinutes() {
        TestClockService s = new TestClockService();

        s.recordFailure("x");
        s.recordFailure("x");
        s.time = s.time.plusSeconds(31 * 60);
        assertEquals(2, s.recordFailure("x"));
    }
}
