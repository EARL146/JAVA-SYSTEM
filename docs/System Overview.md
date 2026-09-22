# System Overview

StreetFood Ordering & Inventory Management System is a local Java desktop application for browsing street-food products, creating student orders, and administering catalog, inventory, and order operations.

| Area | Implementation |
| --- | --- |
| Language | Java 21 |
| UI | Java Swing |
| Persistence | JDBC with MySQL 8+ |
| Build | Maven |
| Passwords | jBCrypt |

## Roles
- **Student:** searches and filters active products, manages a cart, checks out with a name and student ID, and views matching order history.
- **Administrator:** authenticates and manages products, categories, inventory, orders, notifications, reports, and their password.

See [[Architecture]], [[Features]], and [[Setup Guide]].
