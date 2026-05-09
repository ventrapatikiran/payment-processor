package com.hackathon.payment_processor.repository;

import com.hackathon.payment_processor.entity.PaymentOutcomes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PaymentOutcomeRepository extends JpaRepository<PaymentOutcomes, Long> {
    @Query(
            value = "SELECT * FROM payment_outcomes po " +
                    "WHERE po.debit_account_id = :accountId OR po.credit_account_id = :accountId",
            nativeQuery = true
    )
    List<PaymentOutcomes> findByDebitAccountIdOrCreditAccountId(String accountId);
}
