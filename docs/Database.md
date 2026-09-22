# Database

The application uses MySQL database `streetfood_db` through JDBC. Connection values are loaded from `src/main/resources/database.properties`.

## Initialization
1. Run `database/schema.sql` to create the database, tables, constraints, and indexes.
2. Run `database/seed.sql` for the initial administrator, categories, and sample products.
3. Set the local MySQL credentials in `database.properties`.

## Integrity
- Foreign keys protect category, order-item, and notification relationships.
- Checkout and cancellation are transactional.
- Indexes support category, status, name, student identifier, and date queries.
- Product references in historical order items are preserved.

See [[Database Tables]] and [[Setup Guide]].
