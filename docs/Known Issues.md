# Known Issues

Current limitations observed from the existing implementation:

- Students are not authenticated; anyone entering an identifier can view orders saved with that identifier.
- Product image paths are stored but are not rendered in the Swing UI.
- The order update dialog lists all statuses; invalid transitions are rejected after selection instead of being hidden.
- Dashboard, tables, and reports refresh only on their screen actions; they do not update in real time.
- The supplied connection-properties file has an empty sample database password and must be secured for protected databases.
- Automated tests are not included.

See [[Future Improvements]], [[Security]], and [[Testing]].
