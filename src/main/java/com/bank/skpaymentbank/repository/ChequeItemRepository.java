package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.ChequeItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChequeItemRepository extends JpaRepository<ChequeItem, Long> {
    List<ChequeItem> findByAccountId(Long accountId);
}
