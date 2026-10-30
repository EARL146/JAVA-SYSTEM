CREATE DATABASE IF NOT EXISTS streetfood_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE streetfood_db;

CREATE TABLE IF NOT EXISTS admins (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(120) NOT NULL,
  username VARCHAR(60) NOT NULL UNIQUE,
  email VARCHAR(160) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL UNIQUE,
  description VARCHAR(255),
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  description TEXT,
  price DECIMAL(10,2) NOT NULL,
  stock_quantity INT NOT NULL DEFAULT 0,
  low_stock_threshold INT NOT NULL DEFAULT 5,
  image_path VARCHAR(255),
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_products_category FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE RESTRICT,
  INDEX idx_products_category(category_id),
  INDEX idx_products_status(status),
  INDEX idx_products_name(name)
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_name VARCHAR(120) NOT NULL,
  student_identifier VARCHAR(80) NOT NULL,
  items_summary TEXT,
  total_amount DECIMAL(10,2) NOT NULL,
  order_status ENUM('PENDING','CONFIRMED','PREPARING','READY_FOR_PICKUP','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  stock_restored BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_orders_student(student_identifier),
  INDEX idx_orders_status(order_status),
  INDEX idx_orders_created(created_at)
);

CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  product_name VARCHAR(120) NOT NULL,
  quantity INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_items_order FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_items_product FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE RESTRICT,
  INDEX idx_items_order(order_id),
  INDEX idx_items_product(product_id)
);

CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  type VARCHAR(30) NOT NULL,
  title VARCHAR(160) NOT NULL,
  message VARCHAR(500) NOT NULL,
  related_product_id BIGINT NULL,
  related_order_id BIGINT NULL,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notification_product FOREIGN KEY(related_product_id) REFERENCES products(id) ON DELETE SET NULL,
  CONSTRAINT fk_notification_order FOREIGN KEY(related_order_id) REFERENCES orders(id) ON DELETE SET NULL,
  INDEX idx_notifications_read(is_read),
  INDEX idx_notifications_product(related_product_id)
);

-- Registered Student Accounts
CREATE TABLE IF NOT EXISTS students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_identifier VARCHAR(80) NOT NULL UNIQUE,
  full_name VARCHAR(120) NOT NULL,
  course_year VARCHAR(80) DEFAULT '',
  contact_number VARCHAR(60) DEFAULT '',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_students_identifier(student_identifier),
  INDEX idx_students_name(full_name)
);

-- Active student product selections & persistent shopping tray
CREATE TABLE IF NOT EXISTS student_cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_identifier VARCHAR(80) NOT NULL,
  student_name VARCHAR(120),
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_cart_product FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE,
  UNIQUE KEY uq_student_product(student_identifier, product_id),
  INDEX idx_cart_student(student_identifier)
);

-- Student vendor sales reports & remittance submissions
CREATE TABLE IF NOT EXISTS student_sales_reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_identifier VARCHAR(80) NOT NULL,
  student_name VARCHAR(120) NOT NULL,
  report_title VARCHAR(180) NOT NULL,
  items_sold TEXT NOT NULL,
  total_sales DECIMAL(10,2) NOT NULL,
  payment_method VARCHAR(50) DEFAULT 'CASH',
  student_notes TEXT,
  status ENUM('PENDING', 'VERIFIED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
  admin_response TEXT,
  responded_by VARCHAR(60),
  responded_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_sales_rep_student(student_identifier),
  INDEX idx_sales_rep_status(status),
  INDEX idx_sales_rep_date(created_at)
);
