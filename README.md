# StreetFood Ordering & Inventory Management System
This project is open-source and free to use under the MIT License.

A production-grade Java 21 desktop application built with **FlatLaf Modern Swing**, **JDBC**, **MySQL 8+**, and **Maven**.

---

## Highlights & Features

### 1. Modern Visual Design & Theme System
* **FlatLaf Integration**: Sleek modern look and feel with rounded corners, subtle shadows, clean font rendering, and custom color tokens.
* **Refined Design Tokens ([`Theme.java`](src/main/java/com/streetfood/ui/Theme.java))**: Warm street-food flame accents (`#EA580C`), deep slate navigation (`#0F172A`), soft background surfaces, and semantic badge palettes.
* **Component Architecture**: Modular presentation layer divided into clean, decoupled panels:
  * [`LandingPanel`](src/main/java/com/streetfood/ui/LandingPanel.java): Clean dual-persona portal entrance (Student Kiosk vs Admin).
  * [`LoginPanel`](src/main/java/com/streetfood/ui/LoginPanel.java): Secure admin authentication card with password visibility toggle.
  * [`StudentPanel`](src/main/java/com/streetfood/ui/StudentPanel.java): Visual menu card catalog, interactive cart tray, sticky checkout bar, order tracking, sales report submissions, and store updates.
  * [`AdminPanel`](src/main/java/com/streetfood/ui/AdminPanel.java): Full-featured management portal with sidebar navigation, orders, student sales report reviews, and audit logs.
  * [`FoodCard`](src/main/java/com/streetfood/ui/FoodCard.java): Dynamic food item cards with category pills, live stock badges, and "+ Add" controls.
  * [`BadgeRenderer`](src/main/java/com/streetfood/ui/BadgeRenderer.java): Custom JTable pill badge renderer for statuses and inventory states.

### 2. Student Features & Ordering Experience
* **Visual Card Grid**: Responsive food cards for 21 authentic Filipino street foods across 5 categories (`Grilled`, `Snacks`, `Meals`, `Drinks`, `Desserts`).
* **Real-time Database Auto-Save**: Selected items are automatically saved in MySQL (`student_cart`), surviving app crashes and power-offs.
* **Student Sales Reports & Remittances**:
  * Students can submit daily sales reports (title, items sold, sales amount, payment mode, remarks) to Admin.
  * Stored in MySQL (`student_sales_reports`).
  * Students can view official **Admin Verification and Responses** directly from their account!
* **📢 Store Updates & What's New**:
  * Students can view all product changes, price adjustments, new items, and restocks made by the Admin in real-time.
* **Tray & Cart Management**: Real-time quantity adjustments (`+` / `−`), live subtotal/tax calculations, and item removals.
* **Order History & Receipts**: Look up orders by Student ID and generate clean itemized receipts.

### 3. Management & Admin Operations
* **Live KPI Dashboard & Price Aggregation**:
  * Real-time metrics for Today's Total Sales, Grand Total Revenue, Orders Revenue, Verified Student Sales, Total Orders, Pending Orders, and Pending Sales Reports.
  * Accurately aggregates all prices with `BigDecimal`.
* **Student Sales Report Review & Response**:
  * Admin can inspect student sales reports, update verification status (`VERIFIED`, `REJECTED`, `PENDING`), and send official feedback directly to the student.
* **Immutable Activity & Audit Log (`product_audit_log`)**:
  * Every product addition, price change, description update, stock restock, and deletion is recorded in MySQL with timestamp and admin username.
* **Inventory Control & Quick Restock**: Monitor stock health and restock any item in one click directly from the inventory table.
* **Transactional Concurrency Protection**: High-concurrency atomic stock reduction (`UPDATE products SET stock_quantity = stock_quantity - ? WHERE id = ? AND stock_quantity >= ?`) ensures zero inventory overselling.
* **Order Workflow & Automatic Restoration**: Validates state progression (`PENDING` → `CONFIRMED` → `PREPARING` → `READY_FOR_PICKUP` → `COMPLETED`). Cancelling an order automatically restores inventory via batch SQL execution.
* **System Notifications**: Automated alerts triggered when items dip below low-stock thresholds, run out of stock, or when students submit orders/reports.
* **Security**: Salted BCrypt password hashing for credentials.

---

## Setup & Running

### Requirements
* **Java 21 LTS** or higher
* **MySQL 8+** (listening on `localhost:3306`, AMPPS/XAMPP supported)

### Running the Application

#### Option A: Direct Java Execution (PowerShell / Terminal)
```powershell
$cp = "target/classes;lib\flatlaf-3.5.4.jar;C:\Users\shizu\.m2\repository\com\mysql\mysql-connector-j\9.2.0\mysql-connector-j-9.2.0.jar;C:\Users\shizu\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar"
java -cp $cp com.streetfood.Main
```

#### Option B: Using Maven (if `mvn` is installed in PATH)
```bash
mvn clean compile exec:java
```

### Initial Credentials
* **Username**: `admin`
* **Password**: `Admin@123` *(change upon first login via **Profile & Security**)*

---

## Obsidian Documentation Vault
The project documentation is available as an Obsidian vault in [`docs/`](docs/). Open the project or `docs` folder in Obsidian to view design specs, architecture diagrams, and testing guides.
