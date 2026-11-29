package uz.pdp.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;


public record SaleRequest(

        @NotBlank(message = "Mijoz ismi bo'sh bo'lmasin")
        @Size(max = 100, message = "Mijoz ismi 100 ta belgidan oshmasin")
        String customerName,

        @NotBlank(message = "Mijoz telefon raqami bo'sh bo'lmasin")
        @Size(max = 30, message = "Telefon raqam noto'g'ri")
        String customerPhone,

        LocalDate saleDate,

        @NotNull(message = "Proba kiritilishi shart")
        @Min(value = 1, message = "Proba noto'g'ri")
        @Max(value = 999, message = "Proba noto'g'ri")
        Integer proba,

        @NotNull(message = "Gram kiritilishi shart")
        @DecimalMin(value = "0.001", message = "Gram 0 dan katta bo'lishi kerak")
        @DecimalMax(value = "100000", message = "Gram juda katta (100 000 dan oshmasin)")
        BigDecimal gram,

        @NotNull(message = "1 gramm narxi kiritilishi shart")
        @DecimalMin(value = "0.01", message = "Narx 0 dan katta bo'lishi kerak")
        BigDecimal pricePerGram,

        @NotNull(message = "Tannarx (1 gramm) kiritilishi shart")
        @DecimalMin(value = "0", message = "Tannarx manfiy bo'lmasin")
        BigDecimal costPerGram,

        @DecimalMin(value = "0", message = "To'langan summa manfiy bo'lmasin")
        BigDecimal paidAmount
) {
}
