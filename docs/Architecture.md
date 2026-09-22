# Architecture

```text
Swing UI (AppFrame)
        |
Services (CartService, OrderService)
        |
DAOs (AdminDao, CatalogDao, OrderDao, DashboardDao)
        |
JDBC Database utility
        |
MySQL
```

| Layer | Responsibility |
| --- | --- |
| Entry | `Main` starts the Swing frame on the event dispatch thread. |
| UI | `AppFrame` provides landing, student, login, and administrator screens. |
| Services | Cart state, checkout validation, and order-transition rules. |
| DAOs | Prepared JDBC operations for application data. |
| Models | Categories, products, carts, orders, items, notifications, and statuses. |
| Database | Loads connection properties and opens JDBC connections. |

Checkout is transactional; catalog and dashboard operations persist through MySQL. See [[Ordering System]], [[Database]], and [[Project Structure]].
