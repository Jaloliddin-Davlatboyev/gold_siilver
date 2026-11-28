package uz.pdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.entity.Debtor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DebtorRepository extends JpaRepository<Debtor, Long> {

    Optional<Debtor> findFirstByOwnerIdAndPhoneOrderByIdDesc(Long ownerId, String phone);

    List<Debtor> findByOwnerIdAndPhone(Long ownerId, String phone);

    Optional<Debtor> findByIdAndOwnerId(Long id, Long ownerId);

    @Query("""
            select d from Debtor d
            where d.ownerId = :ownerId
              and (:includePaid = true or d.debtAmount > 0)
              and (lower(d.fullName) like lower(concat('%', :q, '%'))
                   or d.phone like concat('%', :q, '%'))
            order by d.debtAmount desc, d.id desc
            """)
    List<Debtor> search(@Param("ownerId") Long ownerId,
                        @Param("q") String q,
                        @Param("includePaid") boolean includePaid);

    @Query("select coalesce(sum(d.debtAmount), 0) from Debtor d where d.ownerId = :ownerId")
    BigDecimal totalDebt(@Param("ownerId") Long ownerId);
}