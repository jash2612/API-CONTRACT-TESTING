package com.banking.contractverifier.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "contract-testing")
public class ContractTestingProperties {

    private Schedule schedule = new Schedule();
    private Api api = new Api();
    private Kafka kafka = new Kafka();

    @Data
    public static class Schedule {
        private String cron = "0 0 2 * * *";
    }

    @Data
    public static class Api {
        private List<ApiContract> contracts;
    }

    @Data
    public static class Kafka {
        private List<KafkaContract> contracts;
    }

    @Data
    public static class ApiContract {
        private String name;
        private String method;
        private String endpoint;
        private Map<String, String> pathVariables;
        private String body;
        private int expectedStatusCode;
        private String responseJsonSchema;
    }

    @Data
    public static class KafkaContract {
        private String name;
        private String topic;
        private String eventType;
        private String sampleKey;
        private String samplePayload;
        private String valueJsonSchema;
    }
}
