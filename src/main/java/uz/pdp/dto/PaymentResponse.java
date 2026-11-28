package uz.pdp.dto;

import uz.pdp.entity.DebtPayment;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        BigDecimal amount,
        LocalDate paymentDate,
        String note
) {

    public static PaymentResponse from(DebtPayment p) {
        return new PaymentResponse(p.getId(), p.getAmount(), p.getPaymentDate(), p.getNote());
    }
}
