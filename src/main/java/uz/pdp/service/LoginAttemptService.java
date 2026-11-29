package uz.pdp.service;

import org.springframework.stereotype.Service;
import uz.pdp.exception.TooManyAttemptsException;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;


@Service
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 3;
    public static final Duration LOCK_TIME = Duration.ofMinutes(30);

    private static final int PURGE_THRESHOLD = 5000;

    private static final class Entry {
        int failures;
        Instant lastFailure;
        Instant lockedUntil;
    }

    private final ConcurrentHashMap<String, Entry> attempts = new ConcurrentHashMap<>();


    protected Instant now() {
        return Instant.now();
    }


    public void checkNotLocked(String key) {
        Entry e = attempts.get(key);
        if (e == null) {
            return;
        }
        synchronized (e) {
            Instant now = now();
            if (e.lockedUntil != null) {
                if (e.lockedUntil.isAfter(now)) {
                    throw new TooManyAttemptsException(lockedMessage(now, e.lockedUntil));
                }
                attempts.remove(key, e);
            }
        }
    }


    public int recordFailure(String key) {
        Instant now = now();
        if (attempts.size() > PURGE_THRESHOLD) {
            purge(now);
        }
        Entry e = attempts.computeIfAbsent(key, k -> new Entry());
        synchronized (e) {
            if (e.lastFailure != null && e.lastFailure.plus(LOCK_TIME).isBefore(now)) {
                e.failures = 0;
                e.lockedUntil = null;
            }
            e.failures++;
            e.lastFailure = now;
            if (e.failures >= MAX_ATTEMPTS) {
                e.lockedUntil = now.plus(LOCK_TIME);
                throw new TooManyAttemptsException(
                        MAX_ATTEMPTS + " marta noto'g'ri kiritdingiz. "
                                + LOCK_TIME.toMinutes() + " daqiqadan keyin qayta urinib ko'ring");
            }
            return MAX_ATTEMPTS - e.failures;
        }
    }

    public void recordSuccess(String key) {
        attempts.remove(key);
    }

    private String lockedMessage(Instant now, Instant lockedUntil) {
        long seconds = Duration.between(now, lockedUntil).getSeconds();
        long minutes = Math.max(1, (seconds + 59) / 60);
        return "Juda ko'p noto'g'ri urinish. " + minutes + " daqiqadan keyin qayta urinib ko'ring";
    }

    private void purge(Instant now) {
        attempts.entrySet().removeIf(en -> {
            Entry v = en.getValue();
            synchronized (v) {
                Instant last = v.lastFailure;
                boolean lockOver = v.lockedUntil == null || !v.lockedUntil.isAfter(now);
                return lockOver && (last == null || last.plus(LOCK_TIME).isBefore(now));
            }
        });
    }
}
