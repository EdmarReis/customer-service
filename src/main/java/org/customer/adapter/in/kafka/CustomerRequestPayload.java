package org.customer.adapter.in.kafka;

import java.util.UUID;

public class CustomerRequestPayload {
    private UUID orderId;
    private UUID customerId;

    public UUID getOrderId() { return orderId; }
    public void setOrderId(UUID orderId) { this.orderId = orderId; }

    public UUID getCustomerId() { return customerId; }
    public void setCustomerId(UUID customerId) { this.customerId = customerId; }
}
