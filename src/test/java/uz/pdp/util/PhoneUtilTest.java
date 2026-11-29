package uz.pdp.util;

import org.junit.jupiter.api.Test;
import uz.pdp.exception.BadRequestException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhoneUtilTest {

    @Test
    void normalizesDifferentFormatsToNineDigits() {
        assertEquals("901112233", PhoneUtil.normalize("901112233"));
        assertEquals("901112233", PhoneUtil.normalize("90 111 22 33"));
        assertEquals("901112233", PhoneUtil.normalize("+998 90 111 22 33"));
        assertEquals("901112233", PhoneUtil.normalize("998901112233"));
    }

    @Test
    void rejectsWrongLengthLettersAndBlank() {
        assertThrows(BadRequestException.class, () -> PhoneUtil.normalize("90111223"));
        assertThrows(BadRequestException.class, () -> PhoneUtil.normalize("9011122334"));
        assertThrows(BadRequestException.class, () -> PhoneUtil.normalize("90abc1122"));
        assertThrows(BadRequestException.class, () -> PhoneUtil.normalize("  "));
        assertThrows(BadRequestException.class, () -> PhoneUtil.normalize(null));
    }

    @Test
    void amountMustBeAtLeastTenThousand() {
        assertThrows(BadRequestException.class, () -> Rules.checkAmount(new BigDecimal("9999.99"), "Summa"));
        assertDoesNotThrow(() -> Rules.checkAmount(new BigDecimal("10000"), "Summa"));
        assertThrows(BadRequestException.class, () -> Rules.checkAmount(new BigDecimal("100000000001"), "Summa"));
    }

    @Test
    void dateCannotBeInTheFuture() {
        assertThrows(BadRequestException.class, () -> Rules.checkDate(LocalDate.now().plusDays(3)));
        assertThrows(BadRequestException.class, () -> Rules.checkDate(LocalDate.of(1999, 1, 1)));
        assertDoesNotThrow(() -> Rules.checkDate(LocalDate.now().minusDays(1)));
    }
}
