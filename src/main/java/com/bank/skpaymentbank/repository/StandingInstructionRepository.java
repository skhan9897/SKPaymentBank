package com.bank.skpaymentbank.repository;

import com.bank.skpaymentbank.entity.StandingInstruction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StandingInstructionRepository extends JpaRepository<StandingInstruction, Long> {
    List<StandingInstruction> findByCustomerId(Long customerId);
}
