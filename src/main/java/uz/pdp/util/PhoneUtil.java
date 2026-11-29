package uz.pdp.util;

import uz.pdp.exception.BadRequestException;


public final class PhoneUtil {

    private PhoneUtil() {
    }


    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BadRequestException("Telefon raqam kiritilishi shart");
        }
        if (!raw.matches("[0-9+()\\-\\s]+")) {
            throw new BadRequestException("Telefon raqamda faqat raqamlar bo'lishi kerak (masalan: 901112233)");
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 12 && digits.startsWith("998")) {
            digits = digits.substring(3);
        }
        if (digits.length() != 9) {
            throw new BadRequestException("Telefon raqam 9 ta raqamdan iborat bo'lishi kerak (masalan: 901112233)");
        }
        return digits;
    }
}
