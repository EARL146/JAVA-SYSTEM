# Inventory Management

Products store `stock_quantity` and `low_stock_threshold`.

| Condition | State |
| --- | --- |
| Stock is `0` | Out of stock |
| Stock is above `0` and at or below threshold | Low stock |
| Stock exceeds threshold | Normal |

Checkout deducts stock inside its database transaction. Cancelling an eligible order restores its quantities. Administrators can directly edit product stock. Checkout generates low-stock or out-of-stock alerts, with duplicate alerts of a product/type limited to one per 24 hours.

See [[Ordering System]] and [[Notification System]].
