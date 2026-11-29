package uz.pdp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRequest(

        @NotNull(message = "To'lov summasi kiritilishi shart")
        @DecimalMin(value = "0.01", message = "To'lov 0 dan katta bo'lishi kerak")
        BigDecimal amount,

        LocalDate paymentDate,

        @Size(max = 255, message = "Izoh 255 ta belgidan oshmasin")
        String note
) {
}
