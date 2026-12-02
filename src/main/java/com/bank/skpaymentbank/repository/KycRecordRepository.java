package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.KycRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KycRecordRepository extends JpaRepository<KycRecord, Long> {
    List<KycRecord> findByCustomerId(Long customerId);
    List<KycRecord> findByStatus(String status);
}
