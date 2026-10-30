# Project Structure

```text
pom.xml                         Maven build and dependencies (Java 21, FlatLaf, MySQL, jBCrypt)
README.md                       Setup, run options, and feature summary
lib/
  flatlaf-3.5.4.jar             Modern Swing Look & Feel library
database/
  schema.sql                    Database definition & constraints
  seed.sql                      Enriched menu data (21 products, 5 categories)
docs/                           Obsidian documentation workspace
src/main/java/com/streetfood/
  Main.java                     Application entry point with FlatLaf setup
  dao/                          JDBC operations
    AdminDao.java               BCrypt authentication & password updates
    AuditDao.java               Records and loads admin product/menu audit logs
    CatalogDao.java             Product & category CRUD with audit tracking
    DashboardDao.java           KPI metrics, sales report, notifications, price aggregation
    OrderDao.java               Atomic checkout & order status transactions
    SalesReportDao.java         Student sales reports submission and admin responses
  exception/
    ValidationException.java    Input and business rule exceptions
  model/                        Domain models (records)
    AuditLog.java               Immutable log of admin actions (adds, edits, restocks, deletes)
    CartItem.java               Cart item with quantity and subtotal
    Category.java               Category metadata
    Notification.java           Operational notification
    Order.java                  Customer order with items summary
    OrderItem.java              Itemized order line
    OrderStatus.java            State machine status enum
    Product.java                Food catalog product
    SalesReport.java            Student sales report with admin response and verification status
  service/
    CartService.java            In-memory & database synchronized shopping tray
    OrderService.java           Order processing & state machine transitions
  ui/                           Decoupled modern Swing UI
    Theme.java                  Design tokens, colors, typography, component factory
    BadgeRenderer.java          JTable status pill renderer
    FoodCard.java               Interactive food menu card component
    LandingPanel.java           Landing & persona selection view
    LoginPanel.java             Admin authentication view
    StudentPanel.java           Food menu, cart, orders, sales report, and store updates
    AdminPanel.java             Dashboard, products, categories, stock, orders, sales reports, audit log
    AppFrame.java               Main window orchestrator
  util/
    Database.java               JDBC connection manager with smart credential fallback
src/main/resources/
  database.properties           MySQL JDBC configuration
```

Maven uses MySQL Connector/J, jBCrypt, and FlatLaf, targeting Java 21 LTS. See [[Architecture]] and [[Setup Guide]].
