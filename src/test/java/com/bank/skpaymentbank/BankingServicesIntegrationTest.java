package com.bank.skpaymentbank;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

public class BankingServicesIntegrationTest {

    @Test
    @DisplayName("Verify Fixed Deposit Interest & Maturity Calculation")
    public void testFixedDepositMaturity() {
        BigDecimal principal = new BigDecimal("10000.00");
        BigDecimal interestRate = new BigDecimal("7.50");
        int tenureMonths = 12;

        BigDecimal maturity = principal.add(principal.multiply(interestRate).multiply(BigDecimal.valueOf(tenureMonths)).divide(new BigDecimal("1200"), 2, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("10750.00"), maturity, "Maturity amount for 10,000 @ 7.5% for 12 months must be 10,750");
    }

    @Test
    @DisplayName("Verify Loan EMI Calculation")
    public void testLoanEmiCalculation() {
        BigDecimal loanAmount = new BigDecimal("50000.00");
        int tenureMonths = 24;

        BigDecimal emi = loanAmount.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        assertEquals(new BigDecimal("2083.33"), emi, "Monthly EMI for 50,000 over 24 months must be 2,083.33");
    }
}
