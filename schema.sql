-- =====================================================================
--  Pixel & Play Cafe - Database setup
--  Run this whole file once in MySQL Workbench (or: mysql -u root -p < schema.sql)
--  It creates the database "cafe", all tables, sample data,
--  plus the view / function / procedure / trigger from the DB course.
-- =====================================================================

DROP DATABASE IF EXISTS cafe;
CREATE DATABASE cafe;
USE cafe;

-- ---------- Tables ----------

CREATE TABLE User (
  user_id  INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(50) NOT NULL
);

-- Customer "inherits" from User (same id)
CREATE TABLE Customer (
  customer_id INT PRIMARY KEY,
  FOREIGN KEY (customer_id) REFERENCES User(user_id) ON DELETE CASCADE
);

CREATE TABLE Wallet (
  wallet_id   INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT UNIQUE,
  balance     DECIMAL(10,2) DEFAULT 0,
  points      INT DEFAULT 0,
  FOREIGN KEY (customer_id) REFERENCES Customer(customer_id) ON DELETE CASCADE
);

CREATE TABLE MenuItem (
  item_id INT AUTO_INCREMENT PRIMARY KEY,
  name    VARCHAR(50) NOT NULL,
  price   DECIMAL(10,2)
);

CREATE TABLE TableReservation (
  reservation_id   INT AUTO_INCREMENT PRIMARY KEY,
  customer_id      INT,
  number_of_people INT NOT NULL,
  floor            VARCHAR(10) NOT NULL,          -- 'Upper' or 'Lower'
  total_price      DECIMAL(10,2) NOT NULL,
  reservation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  status           VARCHAR(30) DEFAULT 'Active',
  FOREIGN KEY (customer_id) REFERENCES Customer(customer_id) ON DELETE CASCADE
);

CREATE TABLE Game (
  game_id        INT AUTO_INCREMENT PRIMARY KEY,
  name           VARCHAR(50) NOT NULL,
  type           VARCHAR(50) NOT NULL,
  price_per_hour DECIMAL(10,2) NOT NULL,
  status         VARCHAR(20) DEFAULT 'Available'
);

CREATE TABLE GameReservation (
  reservation_id   INT AUTO_INCREMENT PRIMARY KEY,
  customer_id      INT,
  game_id          INT,
  reservation_date DATE NOT NULL,
  start_time       TIME NOT NULL,
  end_time         TIME NOT NULL,
  total_price      DECIMAL(10,2) NOT NULL,
  status           VARCHAR(30) DEFAULT 'Active',
  FOREIGN KEY (customer_id) REFERENCES Customer(customer_id) ON DELETE CASCADE,
  FOREIGN KEY (game_id) REFERENCES Game(game_id)
);

CREATE TABLE LoginHistory (
  login_id   INT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT,
  login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES User(user_id) ON DELETE CASCADE
);

CREATE TABLE WalletUpdateHistory (
  history_id  INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT,
  old_balance DECIMAL(10,2) NOT NULL,
  new_balance DECIMAL(10,2) NOT NULL,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (customer_id) REFERENCES Customer(customer_id) ON DELETE CASCADE
);

-- ---------- Sample data (User first, then tables that reference it) ----------

INSERT INTO User (username, password) VALUES
('john', '1234'), ('kadijha', '8241'), ('sara', '1234'), ('noora', '5678'),
('ahmed', '1111'), ('reem', '2222'), ('ali', '3333'), ('fatima', '4444'),
('saeed', '5555'), ('laila', '6666');

INSERT INTO Customer (customer_id) SELECT user_id FROM User;

INSERT INTO Wallet (customer_id, balance, points) VALUES
(1, 100.00, 50), (2, 150.00, 80), (3, 200.00, 120), (4, 130.00, 70),
(5, 90.00, 40),  (6, 110.00, 55), (7, 140.00, 60),  (8, 160.00, 100),
(9, 180.00, 150), (10, 170.00, 95);

INSERT INTO MenuItem (name, price) VALUES
('Americano', 15.00), ('Latte', 18.00), ('Cappuccino', 18.00), ('Flat White', 17.00),
('Hot Chocolate', 16.00), ('Mocha', 18.00), ('Green Tea', 13.00), ('Milkshake', 19.00),
('Tea', 12.00), ('Mystery Drink', NULL);

INSERT INTO Game (name, type, price_per_hour) VALUES
('Chess', 'Board Game', 15.00),
('Monopoly', 'Board Game', 20.00),
('Jenga', 'Board Game', 15.00),
('Scrabble', 'Board Game', 15.00),
('UNO', 'Card Game', 10.00),
('PS5 + FIFA 25', 'Console', 45.00),
('PS5 + Call of Duty', 'Console', 45.00),
('Nintendo Switch', 'Console', 40.00),
('Dungeons & Dragons', 'Role Playing', 25.00),
('VR Experience', 'Virtual Reality', 60.00);

INSERT INTO TableReservation (customer_id, number_of_people, floor, total_price, reservation_date) VALUES
(1, 2, 'Upper', 100.00, '2025-04-25 14:00:00'),
(2, 4, 'Lower', 200.00, '2025-04-26 15:00:00'),
(3, 3, 'Upper', 150.00, '2025-04-26 16:00:00'),
(4, 6, 'Lower', 300.00, '2025-04-27 17:00:00'),
(5, 2, 'Lower', 100.00, '2025-04-28 19:00:00'),
(6, 5, 'Upper', 250.00, '2025-04-28 20:00:00'),
(7, 2, 'Lower', 120.00, '2025-05-01 16:00:00'),
(8, 4, 'Upper', 180.00, '2025-05-02 18:00:00'),
(9, 3, 'Lower', 140.00, '2025-05-02 19:00:00'),
(10, 6, 'Upper', 300.00, '2025-05-03 20:00:00');

INSERT INTO GameReservation (customer_id, game_id, reservation_date, start_time, end_time, total_price) VALUES
(1, 1, '2025-04-28', '14:00:00', '15:00:00', 15.00),
(2, 5, '2025-04-28', '15:00:00', '16:00:00', 10.00),
(3, 6, '2025-04-28', '16:00:00', '17:00:00', 45.00),
(4, 2, '2025-04-27', '13:00:00', '14:00:00', 20.00),
(5, 3, '2025-04-27', '14:00:00', '15:00:00', 15.00),
(6, 8, '2025-04-27', '15:00:00', '16:00:00', 40.00),
(7, 9, '2025-04-26', '10:00:00', '11:00:00', 25.00),
(8, 7, '2025-04-26', '11:00:00', '12:00:00', 45.00),
(9, 10, '2025-04-26', '12:00:00', '13:00:00', 60.00),
(10, 4, '2025-04-26', '13:00:00', '14:00:00', 15.00);

INSERT INTO LoginHistory (user_id) VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10);

-- ---------- View ----------

CREATE OR REPLACE VIEW TableReservationsView AS
SELECT u.username, t.floor, t.number_of_people, t.total_price, t.reservation_date
FROM TableReservation t
JOIN User u ON t.customer_id = u.user_id;

-- ---------- Function / Procedure / Trigger ----------

DELIMITER //

CREATE FUNCTION GetDiscountRate(points INT) RETURNS DECIMAL(3,2)
DETERMINISTIC
BEGIN
  IF points >= 200 THEN
    RETURN 0.20;
  ELSEIF points >= 100 THEN
    RETURN 0.10;
  ELSE
    RETURN 0.00;
  END IF;
END //

CREATE PROCEDURE AddToWallet(IN customerId INT, IN amount DECIMAL(10,2))
BEGIN
  UPDATE Wallet SET balance = balance + amount WHERE customer_id = customerId;
END //

-- Logs every balance change (also the ones made by the Java app)
CREATE TRIGGER AfterWalletUpdate
AFTER UPDATE ON Wallet
FOR EACH ROW
BEGIN
  IF OLD.balance <> NEW.balance THEN
    INSERT INTO WalletUpdateHistory (customer_id, old_balance, new_balance)
    VALUES (NEW.customer_id, OLD.balance, NEW.balance);
  END IF;
END //

DELIMITER ;
