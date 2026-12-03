package com.bank.skpaymentbank;

import com.bank.skpaymentbank.repository.CustomerRepository;
import com.bank.skpaymentbank.util.CustomerIdGenerator;
import com.bank.skpaymentbank.util.PasswordValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerIdAndAuthTest {

    @Test
    @DisplayName("Verify Centralized Customer ID Generation Format (SKB + 10-12 Digits)")
    public void testCustomerIdFormat() {
        CustomerRepository mockRepo = Mockito.mock(CustomerRepository.class);
        Mockito.when(mockRepo.existsByCustomerNumber(Mockito.anyString())).thenReturn(false);

        CustomerIdGenerator generator = new CustomerIdGenerator(mockRepo);
        String customerId = generator.generateUniqueCustomerId();

        assertNotNull(customerId);
        assertTrue(customerId.startsWith("SKB"), "Customer ID must start with SKB prefix");
        assertTrue(customerId.length() >= 13, "Customer ID must contain SKB + at least 10 digits");
    }

    @Test
    @DisplayName("Verify Password Complexity Validation Engine")
    public void testPasswordValidation() {
        assertTrue(PasswordValidator.isValid("Pass@12345"), "Pass@12345 must pass complexity check");
        assertTrue(PasswordValidator.isValid("Secure#2025"), "Secure#2025 must pass complexity check");

        assertFalse(PasswordValidator.isValid("weakpass"), "Plain lowercase pass must fail");
        assertFalse(PasswordValidator.isValid("12345678"), "Numeric only pass must fail");
        assertFalse(PasswordValidator.isValid("SHORT1!"), "Under 8 chars must fail");
    }
}
