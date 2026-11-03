CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(50),
    stock INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    address VARCHAR(300),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    UNIQUE KEY uk_customer_product (customer_id, product_id),
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    address VARCHAR(300) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT,
    product_name VARCHAR(120),
    unit_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);



INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Wireless Headphones' AS n, 'Over-ear Bluetooth headphones with 30h battery life and noise cancelling.' AS d, 89.99 AS p, 'Electronics' AS c, 25 AS s) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Wireless Headphones');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Smartphone 5G', '6.5" AMOLED display, 128GB storage, dual camera, fast charging.', 649.00, 'Electronics', 40) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Smartphone 5G');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Laptop Pro 14', '14-inch ultrabook, 16GB RAM, 512GB SSD, all-day battery.', 1199.00, 'Electronics', 15) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Laptop Pro 14');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Mechanical Keyboard', 'RGB backlit mechanical keyboard with blue switches.', 74.50, 'Electronics', 60) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Mechanical Keyboard');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Running Shoes', 'Lightweight breathable running shoes for daily training.', 59.95, 'Fashion', 80) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Running Shoes');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Denim Jacket', 'Classic blue denim jacket, unisex fit, premium cotton.', 45.00, 'Fashion', 50) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Denim Jacket');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Leather Wallet', 'Genuine leather bifold wallet with RFID protection.', 29.99, 'Fashion', 100) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Leather Wallet');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Backpack 25L', 'Water-resistant travel backpack with laptop compartment.', 49.99, 'Fashion', 45) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Backpack 25L');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Coffee Maker', '12-cup programmable drip coffee maker with thermal carafe.', 39.99, 'Home', 35) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Coffee Maker');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Robot Vacuum', 'Smart robot vacuum with app control and auto-charging.', 199.00, 'Home', 20) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Robot Vacuum');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Scented Candle Set', 'Set of 3 soy wax candles: vanilla, lavender, sandalwood.', 22.50, 'Home', 70) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Scented Candle Set');
INSERT INTO products (name, description, price, category, stock)
SELECT * FROM (SELECT 'Smart Watch', 'Fitness tracking, heart rate monitor, GPS, 7-day battery.', 129.00, 'Electronics', 30) t
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Smart Watch');
