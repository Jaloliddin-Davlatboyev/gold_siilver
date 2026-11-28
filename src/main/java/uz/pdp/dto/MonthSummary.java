package uz.pdp.dto;

import java.math.BigDecimal;

public record MonthSummary(
        int month,
        long salesCount,
        BigDecimal totalGram,
        BigDecimal turnover,
        BigDecimal profit
) {
}
