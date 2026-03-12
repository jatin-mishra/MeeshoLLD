package org.example.consumer;

import org.example.queue.Queue;
import org.example.service.InventoryService;

public class ReleaseInventoryConsumer implements Consumer {

    private InventoryService inventoryService;

    public ReleaseInventoryConsumer(){
        this.inventoryService = InventoryService.getInstance();
    }

    @Override
    public void consume() {
            while (true) {
                try {
                    String orderId = Queue.releaseQueue.take();
                    this.inventoryService.releaseInventory(orderId);
                }catch (InterruptedException exception){
                    // log
                    throw new RuntimeException("has issue");
                }
            }
    }
}
