# Database Tables

## `admins`
Administrator profile, unique username/email, BCrypt hash, and timestamps.

## `categories`
Product grouping with name, description, and `ACTIVE`/`INACTIVE` status.

## `products`
Category-linked product data: name, description, price, stock, threshold, optional image path, and status.

## `orders`
Student name/identifier, total, status, stock-restoration marker, and timestamps. Statuses are `PENDING`, `CONFIRMED`, `PREPARING`, `READY_FOR_PICKUP`, `COMPLETED`, and `CANCELLED`.

## `order_items`
Order lines retaining product reference, name snapshot, quantity, unit price, and subtotal.

## `notifications`
Operational message, type, read flag, creation time, and optional related product/order references.

See [[Database]] and [[Ordering System]].
