package com.hackathon.payment_processor.repository;

import com.hackathon.payment_processor.entity.PaymentOutcomes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface PaymentOutcomeRepository extends JpaRepository<PaymentOutcomes, Long> {
    interface PaymentStatusCountView {
        String getStatus();

        Long getTotalCount();
    }

    @Query(
            value = "SELECT * FROM payment_outcomes po " +
                    "WHERE po.debit_account_id = :accountId OR po.credit_account_id = :accountId",
            nativeQuery = true
    )
    List<PaymentOutcomes> findByDebitAccountIdOrCreditAccountId(String accountId);

    @Query(
            value = "SELECT po.status AS status, COUNT(*) AS totalCount " +
                    "FROM payment_outcomes po GROUP BY po.status",
            nativeQuery = true
    )
    List<PaymentStatusCountView> getStatusCounts();

    @Query(
            value = "SELECT COALESCE(SUM(po.amount), 0) FROM payment_outcomes po",
            nativeQuery = true
    )
    BigDecimal getTotalAmountProcessed();

    @Query(
            value = "SELECT MIN(po.processed_at) FROM payment_outcomes po",
            nativeQuery = true
    )
    OffsetDateTime getStartDate();

    @Query(
            value = "SELECT MAX(po.processed_at) FROM payment_outcomes po",
            nativeQuery = true
    )
    OffsetDateTime getEndDate();
}
