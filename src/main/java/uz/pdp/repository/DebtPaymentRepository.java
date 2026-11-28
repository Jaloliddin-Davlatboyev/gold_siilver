package uz.pdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.entity.DebtPayment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DebtPaymentRepository extends JpaRepository<DebtPayment, Long> {

    List<DebtPayment> findByDebtorIdAndOwnerIdOrderByPaymentDateDescIdDesc(Long debtorId, Long ownerId);

    @Query("select coalesce(sum(p.amount), 0) from DebtPayment p "
            + "where p.ownerId = :ownerId and p.paymentDate between :from and :to")
    BigDecimal sumBetween(@Param("ownerId") Long ownerId,
                          @Param("from") LocalDate from,
                          @Param("to") LocalDate to);
}
