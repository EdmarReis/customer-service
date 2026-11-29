package org.customer.core.usecases;

import org.customer.core.domain.Customer;
import org.customer.core.ports.out.CustomerEventPublisherPort;
import org.customer.core.ports.out.CustomerRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.UUID;

public class ValidateCustomerUseCase {

    private static final Logger log = LoggerFactory.getLogger(ValidateCustomerUseCase.class);

    private final CustomerRepositoryPort customerRepository;
    private final CustomerEventPublisherPort eventPublisher;

    public ValidateCustomerUseCase(CustomerRepositoryPort customerRepository, CustomerEventPublisherPort eventPublisher) {
        this.customerRepository = customerRepository;
        this.eventPublisher = eventPublisher;
    }

    public void execute(UUID orderId, UUID customerId, String correlationId) {
        log.info("Executando regra de validação para o cliente: {}", customerId);

        Optional<Customer> customerOpt = customerRepository.findById(customerId);

        boolean isValid = customerOpt.isPresent() && customerOpt.get().isActive();

        if (isValid) {
            log.info("Cliente {} está ativo e válido.", customerId);
        } else {
            log.warn("Cliente {} inválido ou inativo.", customerId);
        }

        // Publica o resultado pela porta de saída
        eventPublisher.publishValidationResult(orderId, customerId, isValid, correlationId);
    }
}