USE streetfood_db;

-- Initial administrator credentials:
-- Username: admin
-- Password: Admin@123 (BCrypt hash below; change via Profile in Admin Portal)
DELETE FROM admins;
INSERT INTO admins(full_name, username, email, password_hash) VALUES
('System Administrator', 'admin', 'admin@streetfood.local', '$2a$10$SJ56beKUOPSC7xcsq/jyAO.RvdrQzvjAsZlZJ6HFjQHwTbhHGpgKq');

-- Clean and seed categories
DELETE FROM order_items;
DELETE FROM notifications;
DELETE FROM orders;
DELETE FROM products;
DELETE FROM categories;

INSERT INTO categories(id, name, description, status) VALUES 
(1, 'Grilled', 'Freshly grilled charcoal street favorites', 'ACTIVE'),
(2, 'Snacks', 'Crispy fried bites and golden treats', 'ACTIVE'),
(3, 'Meals', 'Hearty rice meals and filling combos', 'ACTIVE'),
(4, 'Drinks', 'Refreshing chilled refreshments and native juices', 'ACTIVE'),
(5, 'Desserts', 'Sweet street delicacies and after-meal desserts', 'ACTIVE');

-- Seed diverse products
INSERT INTO products(category_id, name, description, price, stock_quantity, low_stock_threshold, status) VALUES
-- Grilled
(1, 'Pork BBQ Skewer', 'Tender marinated pork grilled with sweet savory glaze', 15.00, 45, 10, 'ACTIVE'),
(1, 'Chicken Inasal Skewer', 'Bacolod-style charbroiled chicken skewer with annatto oil', 35.00, 25, 5, 'ACTIVE'),
(1, 'Grilled Isaw (Pork)', 'Seasoned and crisped pork intestines on a skewer', 12.00, 30, 8, 'ACTIVE'),
(1, 'Betamax Skewer', 'Grilled coagulated chicken blood squares, mildly spiced', 10.00, 20, 5, 'ACTIVE'),

-- Snacks
(2, 'Kwek-Kwek (4 pcs)', 'Deep-fried battered quail eggs served with spicy sweet vinegar', 25.00, 40, 10, 'ACTIVE'),
(2, 'Crispy Fishballs (10 pcs)', 'Classic golden street fishballs with homemade sweet & spicy dip', 20.00, 50, 15, 'ACTIVE'),
(2, 'Fried Kikiam (5 pcs)', 'Savory spiced sausage rolls fried golden brown with sweet gravy', 25.00, 35, 8, 'ACTIVE'),
(2, 'Crispy Calamares', 'Crunchy battered squid rings with creamy garlic dip', 45.00, 18, 5, 'ACTIVE'),
(2, 'French Fries', 'Crisp seasoned potato fries with cheese or sour cream flavor', 30.00, 25, 5, 'ACTIVE'),
(2, 'Jumbo Street Hotdog', 'Classic red hotdog grilled and skewered with sweet sauce', 20.00, 30, 8, 'ACTIVE'),

-- Meals
(3, 'Pork BBQ Rice Bowl', '2 pcs Pork BBQ skewers served with steaming garlic rice and atchara', 65.00, 25, 5, 'ACTIVE'),
(3, 'Siomai Rice Meal', '4 pcs steamed pork and shrimp siomai with rice and chili garlic', 45.00, 30, 6, 'ACTIVE'),
(3, 'Inasal Rice Combo', 'Grilled Chicken Inasal with savory chicken oil on fragrant white rice', 75.00, 20, 4, 'ACTIVE'),

-- Drinks
(4, 'Sago''t Gulaman', 'Chilled brown sugar refreshment with tender tapioca pearls and jelly', 20.00, 40, 10, 'ACTIVE'),
(4, 'Fresh Buko Juice', '100% natural young coconut water served cold in a cup', 25.00, 30, 8, 'ACTIVE'),
(4, 'Iced Calamansi Juice', 'Tangy and vitamin C rich native citrus honey cooler', 20.00, 25, 6, 'ACTIVE'),
(4, 'Chilled Softdrinks', 'Ice-cold canned soda (Coke, Sprite, or Royal)', 25.00, 35, 10, 'ACTIVE'),

-- Desserts
(5, 'Warm Sweet Taho', 'Silken tofu with warm sweet arnibal syrup and chewy sago', 25.00, 25, 5, 'ACTIVE'),
(5, 'Special Halo-Halo', 'Crushed ice with milk, sweet beans, ube halaya, flan, and pinipig', 45.00, 15, 4, 'ACTIVE'),
(5, 'Turon with Langka (2 pcs)', 'Crisp caramelized banana spring rolls infused with jackfruit', 20.00, 30, 8, 'ACTIVE'),
(5, 'Banana Cue (2 pcs)', 'Deep-fried saba bananas glazed with crunchy brown sugar', 20.00, 25, 6, 'ACTIVE');
