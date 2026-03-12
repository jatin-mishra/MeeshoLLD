package org.example.repository;

import org.example.entity.Inventory;

import java.util.Map;

public interface InventoryRepository {
    Inventory createInventory(String productId, Integer count);
    Inventory getInventory(String productId);
    Integer getAvailableCount(String productId);
    boolean blockInventory(Map<String, Integer> inventories); // can be built like transaction
    boolean confirmInventory(Map<String, Integer> inventories); // can be built like transaction
    boolean releaseInventory(Map<String, Integer> releaseInventory); // can be built like transaction
}
