package com.banking.contractverifier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ContractVerifierApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContractVerifierApplication.class, args);
    }
}
