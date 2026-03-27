package com.banking.contractverifier.service;

import com.banking.contractverifier.config.ContractTestingProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaContractTestService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ContractTestingProperties properties;
    private final ObjectMapper objectMapper;

    public void runAllKafkaContractTests() {
        log.info("🚀 Starting Kafka Event Contract Tests...");
        properties.getKafka().getContracts().forEach(this::executeTest);
        log.info("✅ All Kafka contract tests completed.");
    }

    private void executeTest(ContractTestingProperties.KafkaContract contract) {
        try {
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(contract.getValueJsonSchema());

            var payloadNode = objectMapper.readTree(contract.getSamplePayload());
            Set<ValidationMessage> errors = schema.validate(payloadNode);

            if (!errors.isEmpty()) {
                log.error("❌ Kafka Schema FAILED [{}]: {}", contract.getName(), errors);
                return;
            }

            if ("producer".equalsIgnoreCase(contract.getEventType())) {
                ProducerRecord<String, Object> record = new ProducerRecord<>(
                        contract.getTopic(),
                        contract.getSampleKey(),
                        objectMapper.readValue(contract.getSamplePayload(), Object.class)
                );

                var result = kafkaTemplate.send(record).get(10, TimeUnit.SECONDS);
                log.info("✅ Kafka Producer PASSED [{}] → Topic: {} (Offset: {})", 
                        contract.getName(), contract.getTopic(), result.getRecordMetadata().offset());
            }

        } catch (Exception e) {
            log.error("❌ Kafka FAILED [{}]: {}", contract.getName(), e.getMessage());
        }
    }
}
