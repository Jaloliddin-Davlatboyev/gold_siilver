package uz.pdp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DebtorRequest(

        @NotBlank(message = "Ism bo'sh bo'lmasin")
        String fullName,

        @NotBlank(message = "Telefon raqam bo'sh bo'lmasin")
        String phone,

        @NotNull(message = "Qarz summasi kiritilishi shart")
        @DecimalMin(value = "0", message = "Qarz manfiy bo'lmasin")
        BigDecimal debtAmount,

        String note,

        LocalDate createdDate
) {
}
