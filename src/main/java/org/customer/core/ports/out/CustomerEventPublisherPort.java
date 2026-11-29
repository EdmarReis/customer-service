package org.customer.core.ports.out;

import java.util.UUID;

public interface CustomerEventPublisherPort {
    void publishValidationResult(UUID orderId, UUID customerId, boolean success, String correlationId);
}
