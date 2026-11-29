package uz.pdp.util;

import uz.pdp.entity.Profile;
import uz.pdp.exception.BadRequestException;

import java.math.BigDecimal;
import java.time.LocalDate;


public final class Rules {

    public static final BigDecimal MIN_AMOUNT = new BigDecimal("10000");

    public static final BigDecimal MAX_AMOUNT = new BigDecimal("100000000000");

    private static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);

    private Rules() {
    }

    public static void checkAmount(BigDecimal amount, String label) {
        if (amount.compareTo(MIN_AMOUNT) < 0) {
            throw new BadRequestException(label + " kamida 10 000 so'm bo'lishi kerak");
        }
        checkMax(amount, label);
    }

    public static void checkMax(BigDecimal amount, String label) {
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new BadRequestException(label + " juda katta (100 mlrd so'mdan oshmasin)");
        }
    }

    public static LocalDate checkDate(LocalDate date) {
        if (date.isBefore(MIN_DATE)) {
            throw new BadRequestException("Sana noto'g'ri: " + date);
        }
        if (date.isAfter(Profile.today())) {
            throw new BadRequestException("Sana kelajakda bo'lishi mumkin emas: " + date);
        }
        return date;
    }
}
