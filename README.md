# StreetFood Ordering & Inventory Management System

A Java 21 desktop application using Swing, JDBC, MySQL 8+, and Maven.

## Setup

1. Install Java 21, Maven, and MySQL 8+.
2. Update MySQL credentials in [src/main/resources/database.properties](src/main/resources/database.properties).
3. Run [database/schema.sql](database/schema.sql), then [database/seed.sql](database/seed.sql) in MySQL Workbench or the MySQL client.
4. Run `mvn clean compile exec:java` from the project folder.

The seeded administrator is **admin**. The seed SQL documents its initial password; change it immediately from **Profile** after login.

## Included functionality

- Student product search and category filter, cart controls, transaction-safe checkout, and order history.
- Admin login with BCrypt password checks; product and category management; stock dashboard; low-stock and out-of-stock alerts; order workflow; notifications; report; and password change.
- Prepared statements for user-supplied values, database constraints/indexes, and transaction rollback on checkout/status changes.
