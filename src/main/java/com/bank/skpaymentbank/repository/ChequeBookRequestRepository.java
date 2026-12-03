package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.ChequeBookRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChequeBookRequestRepository extends JpaRepository<ChequeBookRequest, Long> {
    List<ChequeBookRequest> findByCustomerId(Long customerId);
    List<ChequeBookRequest> findByStatus(String status);
}
