package uz.pdp.dto;

import uz.pdp.entity.Sale;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record SaleResponse(
        Long id,
        String customerName,
        String customerPhone,
        LocalDate saleDate,
        Integer proba,
        BigDecimal gram,
        BigDecimal pricePerGram,
        BigDecimal totalPrice,
        BigDecimal paidAmount,
        BigDecimal debt,
        BigDecimal profit
) {

    public static SaleResponse from(Sale s) {
        BigDecimal debt = s.getTotalPrice().subtract(s.getPaidAmount());
        BigDecimal profit = s.getTotalPrice()
                .subtract(s.getCostPerGram().multiply(s.getGram()))
                .setScale(2, RoundingMode.HALF_UP);

        return new SaleResponse(
                s.getId(),
                s.getCustomerName(),
                s.getCustomerPhone(),
                s.getSaleDate(),
                s.getProba(),
                s.getGram(),
                s.getPricePerGram(),
                s.getTotalPrice(),
                s.getPaidAmount(),
                debt,
                profit
        );
    }
}
