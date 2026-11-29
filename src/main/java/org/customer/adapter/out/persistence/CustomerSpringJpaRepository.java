package org.customer.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CustomerSpringJpaRepository extends JpaRepository<CustomerEntity, UUID> {
}