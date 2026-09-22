USE streetfood_db;
-- Initial login: username admin / password admin12345 (replace after first login)
INSERT INTO admins(full_name, username, email, password_hash) VALUES
('System Administrator', 'admin', 'admin@streetfood.local', '$2a$12$sUuFLgLXx.Odd0yYzRdDxuuSPDHj9lzzD5X2l5aBDk3QKLFlLs5oK');
INSERT INTO categories(name,description) VALUES ('Grilled','Freshly grilled favorites'),('Snacks','Quick bites'),('Drinks','Cold beverages'),('Meals','Filling meals'),('Desserts','Sweet treats');
INSERT INTO products(category_id,name,description,price,stock_quantity,low_stock_threshold,status)
SELECT id,'BBQ','Grilled pork barbecue',15.00,30,5,'ACTIVE' FROM categories WHERE name='Grilled';
INSERT INTO products(category_id,name,description,price,stock_quantity,low_stock_threshold,status)
SELECT id,'Hotdog','Classic street-style hotdog',20.00,25,5,'ACTIVE' FROM categories WHERE name='Snacks';
INSERT INTO products(category_id,name,description,price,stock_quantity,low_stock_threshold,status)
SELECT id,'Fries','Crispy potato fries',30.00,20,5,'ACTIVE' FROM categories WHERE name='Snacks';
INSERT INTO products(category_id,name,description,price,stock_quantity,low_stock_threshold,status)
SELECT id,'Softdrinks','Chilled softdrink',25.00,25,5,'ACTIVE' FROM categories WHERE name='Drinks';
