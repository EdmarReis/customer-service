package org.customer.adapter.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.customer.core.usecases.ValidateCustomerUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class CustomerValidationConsumer {

    private static final Logger log = LoggerFactory.getLogger(CustomerValidationConsumer.class);
    private final ValidateCustomerUseCase validateCustomerUseCase;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CustomerValidationConsumer(ValidateCustomerUseCase validateCustomerUseCase, KafkaTemplate<String, String> kafkaTemplate) {
        this.validateCustomerUseCase = validateCustomerUseCase;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "customer.validation.requested", groupId = "customer-service-group")
    public void consume(
            String messagePayload,
            @Header(value = "X-Correlation-ID", required = false) String correlationId) {

        if (correlationId != null && !correlationId.isBlank()) {
            MDC.put("correlationId", correlationId);
        }

        try {
            log.info("Mensagem recebida no Customer Service: {}", messagePayload);
            CustomerRequestPayload request = objectMapper.readValue(messagePayload, CustomerRequestPayload.class);

            // Chama o caso de uso
            validateCustomerUseCase.execute(request.getOrderId(), request.getCustomerId(), correlationId);

        } catch (Exception e) {
            log.error("Erro ao processar mensagem do Kafka: {}", e.getMessage(), e);
        } finally {
            MDC.clear();
        }
    }
}