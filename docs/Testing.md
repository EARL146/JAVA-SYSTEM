# Testing

## Current verification
The project has successfully passed:

    mvn clean compile

No automated test source set is currently present.

## Recommended manual checks
1. Launch after initializing the database.
2. Log in as the administrator and change the password.
3. Add, edit, filter, and deactivate a product.
4. Place a student order and confirm stock decreases.
5. Progress valid order statuses.
6. Cancel an eligible order and verify stock is restored once.
7. Trigger a stock alert and review notifications.
8. Complete an order and verify its sales reporting.

See [[Ordering System]], [[Inventory Management]], and [[Known Issues]].
