package com.hackathon.payment_processor.service;

import com.hackathon.payment_processor.entity.PaymentOutcomes;
import com.hackathon.payment_processor.repository.PaymentOutcomeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class PaymentHistoryService {

    @Autowired
    PaymentOutcomeRepository paymentOutcomeRepository;

    public List<PaymentOutcomes> getPaymentHistory(String accountId) {
       List<PaymentOutcomes>  list = paymentOutcomeRepository.findByDebitAccountIdOrCreditAccountId(accountId);
        //list.stream().sorted(Comparator.comparing(PaymentOutcomes::getProcessedAt).reversed());
       return list;
    }
}
