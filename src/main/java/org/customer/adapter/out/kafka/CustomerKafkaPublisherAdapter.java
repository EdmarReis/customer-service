package org.customer.adapter.out.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.customer.core.ports.out.CustomerEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CustomerKafkaPublisherAdapter implements CustomerEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(CustomerKafkaPublisherAdapter.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CustomerKafkaPublisherAdapter(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishValidationResult(UUID orderId, UUID customerId, boolean success, String correlationId) {
        try {
            ResponsePayload payload = new ResponsePayload(orderId, customerId, success);
            String payloadJson = objectMapper.writeValueAsString(payload);
            String targetTopic = success ? "customer.validated" : "customer.validation.failed";

            ProducerRecord<String, String> record = new ProducerRecord<>(targetTopic, orderId.toString(), payloadJson);
            if (correlationId != null) {
                record.headers().add("X-Correlation-ID", correlationId.getBytes());
            }

            kafkaTemplate.send(record);
            log.info("Evento de resposta [{}] publicado para o pedido {}", targetTopic, orderId);

        } catch (Exception e) {
            log.error("Erro ao publicar resultado da validação do cliente: {}", e.getMessage(), e);
        }
    }

    public static class ResponsePayload {
        private UUID orderId;
        private UUID customerId;
        private boolean success;

        public ResponsePayload(UUID orderId, UUID customerId, boolean success) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.success = success;
        }

        public UUID getOrderId() { return orderId; }
        public UUID getCustomerId() { return customerId; }
        public boolean isSuccess() { return success; }
    }
}