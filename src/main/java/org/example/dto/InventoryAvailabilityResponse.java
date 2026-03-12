package org.example.dto;

public class InventoryAvailabilityResponse {
    private String productId;
    private Integer inventory;

    public InventoryAvailabilityResponse(String productId, Integer inventory) {
        this.productId = productId;
        this.inventory = inventory;
    }

    public String getProductId() {
        return productId;
    }

    public Integer getInventory() {
        return inventory;
    }
}
