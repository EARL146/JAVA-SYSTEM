# Future Improvements

## Security and identity
- Add student authentication and protected order history.
- Externalize database secrets and add administrator roles or login throttling.

## Operations
- Render validated product images.
- Add stock-adjustment history, restocking, report ranges, exports, filtering, and paging.

## Quality
- Add unit tests for carts and status transitions.
- Add integration tests for checkout, cancellation, and constraints.
- Limit order-status choices to valid next states.
- Introduce database migration versioning.

These improvements should preserve the Java Swing, JDBC, MySQL, and Maven design documented in [[Architecture]].
