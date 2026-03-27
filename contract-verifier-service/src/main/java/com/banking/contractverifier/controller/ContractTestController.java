package com.banking.contractverifier.controller;

import com.banking.contractverifier.service.ApiContractTestService;
import com.banking.contractverifier.service.KafkaContractTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contract-tests")
@RequiredArgsConstructor
public class ContractTestController {

    private final ApiContractTestService apiContractTestService;
    private final KafkaContractTestService kafkaContractTestService;

    @PostMapping("/all")
    public ResponseEntity<String> triggerAllTests() {
        apiContractTestService.runAllApiContractTests();
        kafkaContractTestService.runAllKafkaContractTests();
        return ResponseEntity.ok("✅ All contract tests triggered successfully!");
    }

    @PostMapping("/api")
    public ResponseEntity<String> triggerApiTests() {
        apiContractTestService.runAllApiContractTests();
        return ResponseEntity.ok("✅ API contract tests triggered!");
    }

    @PostMapping("/kafka")
    public ResponseEntity<String> triggerKafkaTests() {
        kafkaContractTestService.runAllKafkaContractTests();
        return ResponseEntity.ok("✅ Kafka contract tests triggered!");
    }
}
