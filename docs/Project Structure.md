# Project Structure

```text
pom.xml                         Maven build and dependencies
README.md                       Setup and feature summary
database/
  schema.sql                    Database definition
  seed.sql                      Initial data
docs/                           Obsidian documentation workspace
src/main/java/com/streetfood/
  Main.java                     Application entry point
  dao/                          JDBC operations
  exception/                    Validation exception
  model/                        Domain models
  service/                      Cart and order rules
  ui/                           Swing screens
  util/                         Database connection helper
src/main/resources/
  database.properties           JDBC configuration
```

Maven uses MySQL Connector/J and jBCrypt, targets Java 21, and starts `com.streetfood.Main`. See [[Architecture]] and [[Setup Guide]].
