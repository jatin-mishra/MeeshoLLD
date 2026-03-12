package org.example.entity;

import org.example.constant.InventoryStatus;

import java.util.Map;

public class InventoryIdempotency {
    private String idempotencyId;
    private Map<String, Integer> orderInventory;
    private InventoryStatus status;

    public InventoryIdempotency(String idempotencyId, Map<String, Integer> orderInventory) {
        this.idempotencyId = idempotencyId;
        this.orderInventory = orderInventory;
        this.status = InventoryStatus.BLOCKED;
    }

    public String getIdempotencyId() {
        return idempotencyId;
    }

    public Map<String, Integer> getOrderInventory() {
        return orderInventory;
    }

    public InventoryStatus getStatus() {
        return status;
    }

    public void setIdempotencyId(String idempotencyId) {
        this.idempotencyId = idempotencyId;
    }

    public void setOrderInventory(Map<String, Integer> orderInventory) {
        this.orderInventory = orderInventory;
    }

    public void setStatus(InventoryStatus status) {
        this.status = status;
    }
}
