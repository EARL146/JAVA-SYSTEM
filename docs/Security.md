# Security

## Existing controls
- Administrator passwords are stored and checked with BCrypt.
- Password changes require the current password.
- User-provided SQL values use prepared statements.
- Checkout and status updates roll back on database errors.
- Database foreign keys and constraints enforce core relationships.

## Operational requirements
- Change the seeded administrator password immediately.
- Do not commit real database passwords in shared source control.
- Restrict MySQL to trusted users and hosts.
- Back up data before destructive catalog changes.

Only the administrator area is authenticated. Student order history uses a manually entered identifier, not a student login. See [[Known Issues]] and [[Admin Module]].
