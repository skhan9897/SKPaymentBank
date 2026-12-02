package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
    Optional<CustomerProfile> findByCustomerId(Long customerId);
    Optional<CustomerProfile> findByPanNumber(String panNumber);
}
