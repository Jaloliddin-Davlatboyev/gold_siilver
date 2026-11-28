package uz.pdp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;


@Entity
@Table(name = "sale")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Bu yozuv qaysi foydalanuvchiga (do'konga) tegishli */
    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @Column(name = "sale_date", nullable = false)
    private LocalDate saleDate;

    @Column(name = "proba", nullable = false)
    private Integer proba;

    @Column(name = "gram", nullable = false, precision = 12, scale = 3)
    private BigDecimal gram;

    @Column(name = "price_per_gram", nullable = false, precision = 15, scale = 2)
    private BigDecimal pricePerGram;

    @Column(name = "cost_per_gram", nullable = false, precision = 15, scale = 2)
    private BigDecimal costPerGram;

    @Column(name = "total_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal paidAmount;
}
