package com.bank.skpaymentbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SkPaymentBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(SkPaymentBankApplication.class, args);
    }
}
