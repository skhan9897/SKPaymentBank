package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.UpiProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UpiProfileRepository extends JpaRepository<UpiProfile, Long> {
    Optional<UpiProfile> findByVpa(String vpa);
    List<UpiProfile> findByCustomerId(Long customerId);
    Optional<UpiProfile> findByCustomerIdAndIsDefaultTrue(Long customerId);
    boolean existsByVpa(String vpa);
}
