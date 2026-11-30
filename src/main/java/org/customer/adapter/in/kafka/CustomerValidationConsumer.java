package org.customer.adapter.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.customer.core.usecases.ValidateCustomerUseCase;
import org.customer.core.usecases.ValidateCustomerUseCase.CustomerValidationCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class CustomerValidationConsumer {

    private static final Logger log = LoggerFactory.getLogger(CustomerValidationConsumer.class);
    private final ValidateCustomerUseCase validateCustomerUseCase;
    private final ObjectMapper objectMapper;

    public CustomerValidationConsumer(ValidateCustomerUseCase validateCustomerUseCase, ObjectMapper objectMapper) {
        this.validateCustomerUseCase = validateCustomerUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "customer.validation.requested",
            groupId = "customer-service-group",
            concurrency = "6",
            containerFactory = "batchFactory"
    )
    public void consumeBatch(List<ConsumerRecord<String, String>> records) {
        List<CustomerValidationCommand> commands = new ArrayList<>(records.size());

        for (ConsumerRecord<String, String> record : records) {
            try {
                var header = record.headers().lastHeader("X-Correlation-ID");
                String correlationId = header != null
                        ? new String(header.value(), StandardCharsets.UTF_8)
                        : null;

                CustomerRequestPayload request = objectMapper.readValue(record.value(), CustomerRequestPayload.class);
                commands.add(new CustomerValidationCommand(
                        request.getOrderId(),
                        request.getCustomerId(),
                        correlationId
                ));
            } catch (Exception e) {
                log.error("Erro ao desserializar mensagem no lote (offset {}): {}", record.offset(), e.getMessage(), e);
            }
        }

        if (!commands.isEmpty()) {
            validateCustomerUseCase.executeBatch(commands);
        }
    }
}