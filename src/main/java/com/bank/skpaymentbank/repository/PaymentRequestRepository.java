package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.PaymentRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {
    Optional<PaymentRequest> findByRequestRef(String requestRef);
    List<PaymentRequest> findByPayerVpaAndStatus(String payerVpa, String status);
}
