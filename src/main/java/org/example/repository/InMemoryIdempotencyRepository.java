package org.example.repository;

import org.example.constant.InventoryStatus;
import org.example.entity.InventoryIdempotency;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class InMemoryIdempotencyRepository implements IdempotencyRepository{
    private Map<String, InventoryIdempotency> idempotencyMap;
    private Map<String, ReadWriteLock> locks;

    public InMemoryIdempotencyRepository(){
        idempotencyMap = new ConcurrentHashMap<>();
        locks = new ConcurrentHashMap<>();
    }

    @Override
    public boolean addIdempotency(String idempotencyId, Map<String, Integer> inventories) {
        // handle concurrency
        Lock lock = locks.computeIfAbsent(idempotencyId, x -> new ReentrantReadWriteLock()).writeLock();
        lock.lock();
        try {
            InventoryIdempotency idempotency = idempotencyMap.get(idempotencyId);
            if (idempotency != null && !idempotency.getStatus().equals(InventoryStatus.REVERTED)) {
                // log
                return false;
            }
            idempotencyMap.put(idempotencyId, new InventoryIdempotency(idempotencyId, inventories));
            return true;
        }finally {
            lock.unlock();
        }
    }

    @Override
    public boolean confirmIdempotency(String idempotencyId) {
        return false;
    }

    @Override
    public boolean revertIdempotency(String idempotencyId) {
        Lock lock = locks.computeIfAbsent(idempotencyId, x -> new ReentrantReadWriteLock()).writeLock();
        lock.lock();
        try{
            InventoryIdempotency idempotency = idempotencyMap.get(idempotencyId);
            if(idempotency.getStatus().equals(InventoryStatus.BLOCKED)){
                idempotency.setStatus(InventoryStatus.REVERTED);
            }else return false;
            return true;
        }finally {
            lock.unlock();
        }
    }

    @Override
    public Map<String, Integer> getIdempotencyInventories(String idempotencyId) {
        return idempotencyMap.get(idempotencyId).getOrderInventory();
    }
}
