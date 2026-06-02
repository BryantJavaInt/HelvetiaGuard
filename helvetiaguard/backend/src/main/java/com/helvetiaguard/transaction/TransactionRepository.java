package com.helvetiaguard.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    List<FinancialTransaction> findByAccountId(Long accountId);

    @Query("SELECT t FROM FinancialTransaction t WHERE t.occurredAt >= :since ORDER BY t.occurredAt DESC")
    List<FinancialTransaction> findRecentTransactions(@Param("since") LocalDateTime since);

    long countByCreatedAtAfter(LocalDateTime since);
}
