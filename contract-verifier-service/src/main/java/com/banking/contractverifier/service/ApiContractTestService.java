package com.banking.contractverifier.service;

import com.banking.contractverifier.config.ContractTestingProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiContractTestService {

    private final WebClient.Builder webClientBuilder;
    private final ContractTestingProperties properties;

    public void runAllApiContractTests() {
        log.info("🚀 Starting API Contract Tests against API Hub...");
        properties.getApi().getContracts().forEach(this::executeTest);
        log.info("✅ All API contract tests completed.");
    }

    private void executeTest(ContractTestingProperties.ApiContract contract) {
        try {
            String baseUrl = "http://api-hub";
            String url = baseUrl + contract.getEndpoint();

            // Replace path variables
            if (contract.getPathVariables() != null) {
                for (var entry : contract.getPathVariables().entrySet()) {
                    url = url.replace("{" + entry.getKey() + "}", entry.getValue());
                }
            }

            WebClient webClient = webClientBuilder.baseUrl(baseUrl).build();

            var requestSpec = webClient.method(org.springframework.http.HttpMethod.valueOf(contract.getMethod())).uri(url);

            if (contract.getBody() != null && !contract.getBody().isBlank()) {
                requestSpec.bodyValue(contract.getBody());
            }

            var responseEntity = requestSpec.retrieve()
                    .toEntity(JsonNode.class)
                    .block();

            if (responseEntity == null || responseEntity.getStatusCode().value() != contract.getExpectedStatusCode()) {
                log.error("❌ API FAILED [{}] - Status: {}", contract.getName(), 
                        responseEntity != null ? responseEntity.getStatusCode() : "NULL");
                return;
            }

            // Schema Validation
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(contract.getResponseJsonSchema());
            Set<ValidationMessage> errors = schema.validate(responseEntity.getBody());

            if (errors.isEmpty()) {
                log.info("✅ API PASSED [{}]", contract.getName());
            } else {
                log.error("❌ API FAILED [{}] - Schema errors: {}", contract.getName(), errors);
            }

        } catch (Exception e) {
            log.error("❌ API FAILED [{}]: {}", contract.getName(), e.getMessage());
        }
    }
}
