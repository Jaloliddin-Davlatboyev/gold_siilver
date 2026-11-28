package uz.pdp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Qarzdor to'lagan pul. Oylik hisobotda "kassaga tushgan pul" to'g'ri chiqishi uchun
 * har bir to'lov sanasi bilan saqlanadi. Qarzdor o'chirilsa ham to'lov tarixi qoladi,
 * shuning uchun debtorId oddiy Long (foreign key emas).
 */
@Entity
@Table(name = "debt_payment")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DebtPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Bu yozuv qaysi foydalanuvchiga (do'konga) tegishli */
    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "debtor_id")
    private Long debtorId;

    @Column(name = "debtor_name", nullable = false)
    private String debtorName;

    @Column(name = "debtor_phone", nullable = false)
    private String debtorPhone;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "note")
    private String note;
}
