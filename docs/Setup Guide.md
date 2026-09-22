# Setup Guide

## Prerequisites
- Java 21
- Maven
- MySQL 8 or later

## Database setup
1. Start MySQL.
2. Execute `database/schema.sql`.
3. Execute `database/seed.sql`.
4. Update `src/main/resources/database.properties` with local MySQL credentials.

## Build and run
From the project root:

    mvn clean compile exec:java

## Initial administrator
| Field | Value |
| --- | --- |
| Username | `admin` |
| Password | `admin12345` |

Change this password from the Profile screen after first login.

Open the `docs` directory as an Obsidian vault to follow its `[[internal links]]`. See [[Testing]] and [[Home]].
