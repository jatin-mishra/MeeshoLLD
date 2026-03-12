package org.example;

import org.example.entity.Inventory;
import org.example.service.InventoryService;

public class Main {
    static void main() {
        InventoryService inventoryService = new InventoryService();
        inventoryService.createProductInventory("p1", 10);
        print(inventoryService.getInventory("p1"));


    }

    static void print(Inventory inventory){
        if(inventory == null) {
            System.out.println("is null");
        }else
        System.out.println(inventory.getProductId() + "total: " + inventory.getTotalCount() + ", blocked: " + inventory.getBlockedCount() + ", confirmed: " + inventory.getConfirmedCount());
    }
}
