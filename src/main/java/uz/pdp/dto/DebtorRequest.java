package uz.pdp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DebtorRequest(

        @NotBlank(message = "Ism bo'sh bo'lmasin")
        @Size(max = 100, message = "Ism 100 ta belgidan oshmasin")
        String fullName,

        @NotBlank(message = "Telefon raqam bo'sh bo'lmasin")
        @Size(max = 30, message = "Telefon raqam noto'g'ri")
        String phone,

        @NotNull(message = "Qarz summasi kiritilishi shart")
        @DecimalMin(value = "0", message = "Qarz manfiy bo'lmasin")
        BigDecimal debtAmount,

        @Size(max = 255, message = "Izoh 255 ta belgidan oshmasin")
        String note,

        LocalDate createdDate
) {
}
