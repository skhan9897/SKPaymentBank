package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.ProviderIntegration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProviderIntegrationRepository extends JpaRepository<ProviderIntegration, Long> {
    Optional<ProviderIntegration> findByProviderName(String providerName);
}
