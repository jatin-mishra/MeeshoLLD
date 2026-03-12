package org.example.service;

import org.example.dto.InventoryAvailabilityResponse;
import org.example.entity.Inventory;
import org.example.repository.IdempotencyRepository;
import org.example.repository.InMemoryIdempotencyRepository;
import org.example.repository.InMemoryInventoryRepository;
import org.example.repository.InventoryRepository;
import org.example.task.ReleaseTask;
import org.example.utils.MapUtils;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class InventoryService {

    private final InventoryRepository inventoryRepository;

    private final IdempotencyRepository idempotencyRepository;

    private ScheduledExecutorService executorService;

    private Integer releaseInMinutes;

    private  static InventoryService instance = new InventoryService();


    public InventoryService(){
        inventoryRepository = new InMemoryInventoryRepository();
        idempotencyRepository = new InMemoryIdempotencyRepository();
        executorService = Executors.newScheduledThreadPool(10);
        releaseInMinutes = 5;
    }

    public static InventoryService getInstance(){
        return instance;
    }

    public Inventory createProductInventory(String productId, Integer inventoryCount){
        return inventoryRepository.createInventory(productId, inventoryCount);
    }

    public Inventory getInventory(String product){
        return inventoryRepository.getInventory(product);
    }

    public InventoryAvailabilityResponse getAvailableInventory(String productId){
        Integer inventory = inventoryRepository.getAvailableCount(productId);
        return new InventoryAvailabilityResponse(productId, inventory);
    }

    public boolean createOrder(List<String> productIds, List<Integer> inventory, String idempotencyId){
        Map<String, Integer> orderInventory = MapUtils.prepareMapStringInt(productIds, inventory);
        if(idempotencyRepository.addIdempotency(idempotencyId, orderInventory)){
            if(inventoryRepository.blockInventory(orderInventory)){
                executorService.schedule(new ReleaseTask(idempotencyId), releaseInMinutes, TimeUnit.of(ChronoUnit.MINUTES));
                return true;
            }
        }
        return false;
    }

    public boolean releaseInventory(String orderId){
        if(idempotencyRepository.revertIdempotency(orderId)){
            if(inventoryRepository.releaseInventory(idempotencyRepository.getIdempotencyInventories(orderId))){
                return true;
            }else{
                // handle
            }
        }
        return false;
    }

    public boolean confirmInventory(String idempotencyId){
        if(idempotencyRepository.confirmIdempotency(idempotencyId)){
            if(inventoryRepository.releaseInventory(idempotencyRepository.getIdempotencyInventories(idempotencyId))){
                return true;
            }else{
                // handle
            }
        }
        return false;
    }

}
