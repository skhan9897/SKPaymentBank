package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.AtmRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AtmRequestRepository extends JpaRepository<AtmRequest, Long> {
    List<AtmRequest> findByCustomerId(Long customerId);
    List<AtmRequest> findByStatus(String status);
}
