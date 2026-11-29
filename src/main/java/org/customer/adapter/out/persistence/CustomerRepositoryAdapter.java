package org.customer.adapter.out.persistence;

import org.customer.core.domain.Customer;
import org.customer.core.ports.out.CustomerRepositoryPort;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.UUID;

@Component
public class CustomerRepositoryAdapter implements CustomerRepositoryPort {

    private final CustomerSpringJpaRepository jpaRepository;

    public CustomerRepositoryAdapter(CustomerSpringJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(entity -> new Customer(entity.getId(), entity.getName(), entity.isActive()));
    }
}
