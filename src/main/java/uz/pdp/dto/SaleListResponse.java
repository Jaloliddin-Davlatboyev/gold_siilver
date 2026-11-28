package uz.pdp.dto;

import java.math.BigDecimal;
import java.util.List;

public record SaleListResponse(
        List<SaleResponse> sales,
        BigDecimal totalGram,
        BigDecimal totalPrice,
        BigDecimal totalPaid,
        BigDecimal totalDebt
) {
}
