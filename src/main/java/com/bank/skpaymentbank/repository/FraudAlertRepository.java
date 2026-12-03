package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {
    List<FraudAlert> findByCustomerId(Long customerId);
    List<FraudAlert> findByStatus(String status);
}
