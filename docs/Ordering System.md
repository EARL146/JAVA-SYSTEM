# Ordering System

## Checkout flow
1. Student adds active, in-stock products to an in-memory cart.
2. `OrderService` requires a nonblank name, ID, and nonempty cart.
3. `OrderDao` starts a transaction and re-reads every product.
4. It rejects missing, inactive, or insufficient-stock products.
5. It creates the order and items, deducts stock, and creates notifications.
6. It commits or rolls back all changes on error.

## Lifecycle
```text
PENDING -> CONFIRMED -> PREPARING -> READY FOR PICKUP -> COMPLETED
```

An order can be `CANCELLED` from any non-completed state. Cancellation restores stock. Other invalid transitions are rejected.

See [[Database Tables]], [[Inventory Management]], and [[Sales Reports]].
