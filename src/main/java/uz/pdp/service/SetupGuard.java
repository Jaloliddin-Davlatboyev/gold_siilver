package uz.pdp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import uz.pdp.exception.ForbiddenException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Birinchi adminni yaratishni himoyalaydi.
 * Server egasi SETUP_KEY muhit o'zgaruvchisini beradi; faqat shu kalitni bilgan odam admin yarata oladi.
 * Kalit berilmagan yoki juda qisqa bo'lsa, admin yaratish butunlay o'chiq turadi.
 */
@Component
public class SetupGuard {

    static final int MIN_KEY_LENGTH = 16;

    /** Login urinishlari bilan adashmasligi uchun telefon raqamga o'xshamaydigan kalit */
    private static final String ATTEMPT_KEY = "__setup__";

    private final byte[] expectedHash;
    private final LoginAttemptService attempts;

    public SetupGuard(@Value("${app.setup-key:}") String setupKey, LoginAttemptService attempts) {
        String key = setupKey == null ? "" : setupKey.trim();
        this.expectedHash = key.length() >= MIN_KEY_LENGTH ? sha256(key) : null;
        this.attempts = attempts;
    }

    public boolean isEnabled() {
        return expectedHash != null;
    }

    /** Kalit to'g'ri bo'lmasa xato tashlaydi. 3 marta xato qilinsa 30 daqiqaga bloklanadi. */
    public void verify(String provided) {
        if (!isEnabled()) {
            throw new ForbiddenException(
                    "Admin yaratish o'chiq: serverda SETUP_KEY (kamida " + MIN_KEY_LENGTH + " belgi) sozlanmagan");
        }
        attempts.checkNotLocked(ATTEMPT_KEY);

        byte[] actual = sha256(provided == null ? "" : provided.trim());
        // Doimiy vaqtda solishtiriladi (hash orqali), kalit uzunligi ham sezdirilmaydi
        if (!MessageDigest.isEqual(expectedHash, actual)) {
            attempts.recordFailure(ATTEMPT_KEY);
            throw new ForbiddenException("Sozlash kaliti noto'g'ri");
        }
        attempts.recordSuccess(ATTEMPT_KEY);
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
