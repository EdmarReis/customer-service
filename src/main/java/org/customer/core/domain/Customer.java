package org.customer.core.domain;

import java.util.UUID;

public class Customer {
    private UUID id;
    private String name;
    private boolean active;

    public Customer(UUID id, String name, boolean active) {
        this.id = id;
        this.name = name;
        this.active = active;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public boolean isActive() { return active; }
}
