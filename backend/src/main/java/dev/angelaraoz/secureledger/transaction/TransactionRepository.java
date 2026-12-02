package dev.angelaraoz.secureledger.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.Instant;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Page<Transaction> findByUserId(Long userId, Pageable pageable);
    
    @Query("""
        SELECT t FROM Transaction t
        WHERE t.user.id = :userId AND t.createdAt >= :startDate AND t.createdAt < :endDate
        """)
    Page<Transaction> findByUserIdAndDateRange(
        @Param ("userId") Long userId,
        @Param ("startDate") Instant startDate,
        @Param ("endDate") Instant endDate,
        Pageable pageable
    );
}
