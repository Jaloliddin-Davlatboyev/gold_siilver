package uz.pdp.dto;

import java.math.BigDecimal;
import java.util.List;

public record DebtorListResponse(
        List<DebtorResponse> debtors,
        long count,
        BigDecimal totalDebt
) {
}
