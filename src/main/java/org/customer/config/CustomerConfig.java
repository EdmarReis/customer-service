package org.customer.config;

import org.customer.core.ports.out.CustomerEventPublisherPort;
import org.customer.core.ports.out.CustomerRepositoryPort;
import org.customer.core.usecases.ValidateCustomerUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomerConfig {

    @Bean
    public ValidateCustomerUseCase validateCustomerUseCase(
            CustomerRepositoryPort customerRepository,
            CustomerEventPublisherPort eventPublisher) {
        return new ValidateCustomerUseCase(customerRepository, eventPublisher);
    }
}
