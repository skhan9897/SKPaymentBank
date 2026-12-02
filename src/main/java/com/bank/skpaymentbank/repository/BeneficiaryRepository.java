package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findByCustomerId(Long customerId);
    boolean existsByCustomerIdAndAccountNumberAndIfsc(Long customerId, String accountNumber, String ifsc);
}
