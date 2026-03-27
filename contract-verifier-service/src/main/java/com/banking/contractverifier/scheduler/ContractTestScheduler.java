package com.banking.contractverifier.scheduler;

import com.banking.contractverifier.service.ApiContractTestService;
import com.banking.contractverifier.service.KafkaContractTestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContractTestScheduler {

    private final ApiContractTestService apiContractTestService;
    private final KafkaContractTestService kafkaContractTestService;

    @Scheduled(cron = "#{@contractTestingProperties.schedule.cron}")
    public void runContractTests() {
        log.info("📅 Starting scheduled contract verification at {}", java.time.Instant.now());
        apiContractTestService.runAllApiContractTests();
        kafkaContractTestService.runAllKafkaContractTests();
    }
}
