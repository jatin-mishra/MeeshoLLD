package org.example.repository;

import org.example.entity.Inventory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class InMemoryInventoryRepository implements InventoryRepository{

    private Map<String, Inventory> inventoryMap;

    private Map<String, ReadWriteLock> locking;

    public InMemoryInventoryRepository(){
        super();
        inventoryMap = new ConcurrentHashMap<>();
        locking = new ConcurrentHashMap<>();
    }

    @Override
    public Inventory createInventory(String productId, Integer count) {
        ReadWriteLock readWriteLock = locking.computeIfAbsent(productId, x -> new ReentrantReadWriteLock());
        readWriteLock.writeLock().lock();
        try{
            Inventory inventory;
            if(inventoryMap.containsKey(productId)){
                inventory = inventoryMap.get(productId);
                inventory.setTotalCount(inventory.getTotalCount() + count);
            }else{
                inventory = new Inventory(productId, count);
                inventoryMap.put(productId, inventory);
            }
            return inventory;
        }finally {
            readWriteLock.writeLock().unlock();
        }
    }

    @Override
    public Inventory getInventory(String productId) {
        return this.inventoryMap.get(productId);
    }

    private List<Lock> takeLock(List<String> productIds){
        List<Lock> locks = new ArrayList<>();
        for(String productId : productIds){
            ReadWriteLock lock = locking.computeIfAbsent(productId, x -> new ReentrantReadWriteLock());
            lock.writeLock().lock(); // must add try lock
            locks.add(lock.writeLock());
        }
        return locks;
    }

    private boolean unLock(List<Lock> locks){
        for(Lock lock : locks){
            lock.unlock();
        }
        return true;
    }

    @Override
    public boolean blockInventory(Map<String, Integer> inventories) {
        List<String> productIds = inventories.keySet().stream().toList();
        Collections.sort(productIds);
        List<Lock> locks = takeLock(productIds);
        try{
            for(var productAndCount : inventories.entrySet()){
                 String productId = productAndCount.getKey();
                 Integer count = productAndCount.getValue();
                if(!inventoryMap.containsKey(productId) || inventoryMap.get(productId).getTotalCount() < (inventoryMap.get(productId).getBlockedCount() + count)){
                    System.out.println("inventory not available " + productId + " current available: " + getAvailableCount(productId));
                    return false;
                }
                Inventory inventory = inventoryMap.get(productId);
                inventory.setBlockedCount(inventory.getBlockedCount() + count);
            }
            return true;
        }finally {
            unLock(locks);
        }
    }

    public Integer getAvailableCount(String productId){
        return Optional.ofNullable(inventoryMap.get(productId)).stream().map(inventory  -> inventory.getTotalCount() - inventory.getBlockedCount()).findFirst().orElse(0);
    }

    @Override
    public boolean confirmInventory(Map<String, Integer> confirmInventory) {
        List<String> productIds = confirmInventory.keySet().stream().toList();
        Collections.sort(productIds);
        List<Lock> locks = takeLock(productIds);
        try{
            for(var productAndCount : confirmInventory.entrySet()){
                String productId = productAndCount.getKey();
                Integer count = productAndCount.getValue();
                Inventory inventory = inventoryMap.get(productId);
                inventory.setConfirmedCount(inventory.getConfirmedCount() + count);
            }
            return true;
        }finally {
            unLock(locks);
        }
    }

    @Override
    public boolean releaseInventory(Map<String, Integer> releaseInventory) {
        List<String> productIds = releaseInventory.keySet().stream().toList();
        Collections.sort(productIds);
        List<Lock> locks = takeLock(productIds);
        try{
            for(var productAndCount : releaseInventory.entrySet()){
                String productId = productAndCount.getKey();
                Integer count = productAndCount.getValue();
                Inventory inventory = inventoryMap.get(productId);
                inventory.setBlockedCount(inventory.getBlockedCount() - count);
            }
            return true;
        }finally {
            unLock(locks);
        }
    }
}
