package uz.pdp.dto;

import java.math.BigDecimal;

public record ProbaStat(
        Integer proba,
        long salesCount,
        BigDecimal totalGram,
        BigDecimal turnover
) {
}
