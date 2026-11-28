package uz.pdp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "debtor")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Debtor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Bu yozuv qaysi foydalanuvchiga (do'konga) tegishli */
    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "phone", nullable = false)
    private String phone;

    /** Hozir qolgan qarz summasi */
    @Column(name = "debt_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal debtAmount;

    @Column(name = "note")
    private String note;

    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    @PrePersist
    void prePersist() {
        if (createdDate == null) {
            createdDate = LocalDate.now();
        }
    }
}
