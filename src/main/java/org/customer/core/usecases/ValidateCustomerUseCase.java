package org.customer.core.usecases;

import org.customer.core.domain.Customer;
import org.customer.core.ports.out.CustomerEventPublisherPort;
import org.customer.core.ports.out.CustomerRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class ValidateCustomerUseCase {

    private static final Logger log = LoggerFactory.getLogger(ValidateCustomerUseCase.class);

    private final CustomerRepositoryPort customerRepository;
    private final CustomerEventPublisherPort eventPublisher;

    public ValidateCustomerUseCase(CustomerRepositoryPort customerRepository, CustomerEventPublisherPort eventPublisher) {
        this.customerRepository = customerRepository;
        this.eventPublisher = eventPublisher;
    }

    public void execute(UUID orderId, UUID customerId, String correlationId) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        boolean isValid = customerOpt.isPresent() && customerOpt.get().isActive();
        eventPublisher.publishValidationResult(orderId, customerId, isValid, correlationId);
    }

    public void executeBatch(List<CustomerValidationCommand> commands) {
        // Extrai apenas os IDs distintos do lote para fazer 1 única query SELECT ... WHERE id IN (...)
        Set<UUID> uniqueCustomerIds = commands.stream()
                .map(CustomerValidationCommand::customerId)
                .collect(Collectors.toSet());

        Map<UUID, Customer> customersById = customerRepository.findAllByIds(uniqueCustomerIds);

        for (CustomerValidationCommand cmd : commands) {
            Customer customer = customersById.get(cmd.customerId());
            boolean isValid = customer != null && customer.isActive();

            if (!isValid && log.isDebugEnabled()) {
                log.debug("Cliente {} inválido ou inativo.", cmd.customerId());
            }

            eventPublisher.publishValidationResult(
                    cmd.orderId(),
                    cmd.customerId(),
                    isValid,
                    cmd.correlationId()
            );
        }
    }

    public record CustomerValidationCommand(
            UUID orderId,
            UUID customerId,
            String correlationId
    ) {}
}