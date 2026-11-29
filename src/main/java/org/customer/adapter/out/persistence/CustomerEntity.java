package org.customer.adapter.out.persistence;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "customers")
public class CustomerEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private boolean active;

    protected CustomerEntity() {}

    public UUID getId() { return id; }
    public String getName() { return name; }
    public boolean isActive() { return active; }
}