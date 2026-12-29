CREATE DATABASE IF NOT EXISTS productdb;
USE productdb;

CREATE TABLE IF NOT EXISTS product (
    pid INT PRIMARY KEY,
    pname VARCHAR(100) NOT NULL,
    price DOUBLE NOT NULL,
    quantity INT NOT NULL
);

-- Optional sample data (uncomment once if your table is empty):
-- INSERT INTO product (pid, pname, price, quantity) VALUES
-- (101, 'Laptop', 45000, 5),
-- (102, 'Mouse', 500, 20),
-- (103, 'Keyboard', 1200, 10);

SELECT * FROM product;
