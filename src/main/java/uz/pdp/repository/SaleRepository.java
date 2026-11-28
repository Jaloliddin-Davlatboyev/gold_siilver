package uz.pdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.entity.Sale;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findByOwnerIdAndSaleDateBetween(Long ownerId, LocalDate from, LocalDate to);

    Optional<Sale> findByIdAndOwnerId(Long id, Long ownerId);

    @Query("""
            select s from Sale s
            where s.ownerId = :ownerId
              and s.saleDate between :from and :to
              and (lower(s.customerName) like lower(concat('%', :q, '%'))
                   or s.customerPhone like concat('%', :q, '%'))
            order by s.saleDate desc, s.id desc
            """)
    List<Sale> search(@Param("ownerId") Long ownerId,
                      @Param("from") LocalDate from,
                      @Param("to") LocalDate to,
                      @Param("q") String q);
}
