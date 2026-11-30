package org.customer.adapter.out.persistence;

import org.customer.core.domain.Customer;
import org.customer.core.ports.out.CustomerRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    @Override
    public Map<UUID, Customer> findAllByIds(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }

        return jpaRepository.findAllById(ids).stream()
                .map(entity -> new Customer(entity.getId(), entity.getName(), entity.isActive()))
                .collect(Collectors.toMap(Customer::getId, Function.identity()));
    }
}