package uz.pdp.dto;

import uz.pdp.entity.Debtor;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DebtorResponse(
        Long id,
        String fullName,
        String phone,
        BigDecimal debtAmount,
        String note,
        LocalDate createdDate
) {

    public static DebtorResponse from(Debtor d) {
        return new DebtorResponse(d.getId(), d.getFullName(), d.getPhone(),
                d.getDebtAmount(), d.getNote(), d.getCreatedDate());
    }
}
