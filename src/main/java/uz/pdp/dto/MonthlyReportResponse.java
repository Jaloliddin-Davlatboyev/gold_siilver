package uz.pdp.dto;

import java.math.BigDecimal;
import java.util.List;


public record MonthlyReportResponse(
        int year,
        int month,
        long salesCount,
        BigDecimal totalGram,
        BigDecimal turnover,
        BigDecimal paidOnSales,
        BigDecimal debtPaymentsReceived,
        BigDecimal cashReceived,
        BigDecimal newDebt,
        BigDecimal profit,
        BigDecimal currentTotalDebt,
        BigDecimal previousMonthTurnover,
        BigDecimal turnoverChangePercent,
        List<ProbaStat> byProba
) {
}
