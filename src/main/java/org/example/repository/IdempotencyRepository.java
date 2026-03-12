package org.example.repository;

import java.util.Map;

public interface IdempotencyRepository {
    boolean addIdempotency(String idempotencyId, Map<String, Integer> inventories);
    boolean confirmIdempotency(String idempotencyId);
    boolean revertIdempotency(String idempotencyId);
    Map<String, Integer> getIdempotencyInventories(String idempotencyId);
}
