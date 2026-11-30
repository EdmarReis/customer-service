package org.customer.core.ports.out;

import org.customer.core.domain.Customer;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepositoryPort {
    Optional<Customer> findById(UUID id);
    Map<UUID, Customer> findAllByIds(Collection<UUID> ids);
}