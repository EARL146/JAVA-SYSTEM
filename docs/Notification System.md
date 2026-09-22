# Notification System

Notifications are administrator-facing events created while orders are processed.

| Type | Trigger |
| --- | --- |
| `NEW_ORDER` | Successful checkout. |
| `LOW_STOCK` | Checkout reaches a product threshold. |
| `OUT_OF_STOCK` | Checkout leaves zero stock. |
| `ORDER_STATUS` | Administrator changes status. |

The Notifications screen lists up to 100 newest records and can mark one or all as read. Low-stock and out-of-stock alerts for the same product and type are suppressed for 24 hours.

See [[Inventory Management]] and [[Admin Module]].
