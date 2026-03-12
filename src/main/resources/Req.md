Requirements:
- create product (productId, name, count)
- get inventory (product id) -> total available inventory (remove blocked and confirmed)
- createOrder(List<String> productIds, List<Integer> quantityOrdered, String orderld) -> blocking inventory
  - no partial orders (either all or none)
- confirmOrder(String orderld)
- releaseInventory within 5 minutes if not confirmed


Rules and edge cases:
- create product -> count means - current total inventory for that product
- if already blocked, never reduce inventory more than this while create product.


Entities and Relationships:
ProductInventory:
- productId
- totalCount -> atomic long
- blockedCount
- confirmedCount

InventoryIdempotency:
- id (orderId)
- metadata{[]{productId, quantity}}
- status (created, blocked, confirmed)

InventoryService:
- Map<productId, ProductInventory>
+ createProductInventory(productId, currentTotalCount)
  // total count += currentTotalCount
+ getInventory(productId) -> totalInventory - (blocked + confirmed)

+ createOrder([]productIds, []quantities, orderId)
  // check in idempotency table whether this count is already reduced
  // create idempotency entry for this order
  // take lock on all products
  // check whether inventory is available, if no then release lock and fail (deadlock - sort product Id)
  // block the inventory -> idempotency -> blocked
  // reduce the inventory
  // schedule event with 5 minute delay (orderId)
  // return yes we have blocked
- blockInventory(productId, quantity)
  
+ confirmedOrder(orderId)
  + mark confirmed
  + update all inventories as confirmed

+ releaseInventory(orderId)
  + check if order is in blocked state then revert and unblock inventory


ScheduleedThreadPool -> feed ReleaseInventoryTask, at 5 minute delay


ReleaseInventoryTask:
    - orderId
    + run()
        // release inventory