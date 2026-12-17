-- =====================================================================
--  Pixel & Play Cafe - Example queries (CIS 235 Database course)
--  Run AFTER schema.sql. These are for practice / demo only;
--  the Java app does not need them.
-- =====================================================================
USE cafe;

-- Customers with their usernames
SELECT c.customer_id, u.username
FROM Customer c JOIN User u ON c.customer_id = u.user_id;

-- Wallets with owner names
SELECT w.wallet_id, u.username, w.balance, w.points
FROM Wallet w JOIN User u ON w.customer_id = u.user_id;

-- Table reservations with customer name
SELECT t.reservation_id, u.username, t.floor, t.number_of_people, t.total_price, t.reservation_date, t.status
FROM TableReservation t JOIN User u ON t.customer_id = u.user_id;

-- Game reservations with customer and game names
SELECT gr.reservation_id, u.username, g.name AS game_name,
       gr.reservation_date, gr.start_time, gr.end_time, gr.total_price
FROM GameReservation gr
JOIN User u ON gr.customer_id = u.user_id
JOIN Game g ON gr.game_id = g.game_id;

-- Available games only
SELECT * FROM Game WHERE status = 'Available';

-- LIKE
SELECT * FROM Game WHERE type LIKE '%Board%';

-- BETWEEN
SELECT * FROM Game WHERE price_per_hour BETWEEN 15.00 AND 40.00;

-- IN
SELECT * FROM Wallet WHERE wallet_id IN (1, 3);

-- ORDER BY
SELECT u.username, l.login_time
FROM LoginHistory l JOIN User u ON l.user_id = u.user_id
ORDER BY l.login_time DESC;

-- NULL checks
SELECT * FROM MenuItem WHERE price IS NULL;
SELECT * FROM MenuItem WHERE price IS NOT NULL;

-- Aggregate + GROUP BY + HAVING
SELECT u.username, SUM(t.total_price) AS total_spent
FROM TableReservation t JOIN User u ON t.customer_id = u.user_id
GROUP BY u.username
HAVING SUM(t.total_price) > 200;

-- UNION
SELECT username AS name FROM User
UNION
SELECT name FROM Game;

-- INTERSECT-style: users who are also customers
SELECT username FROM User
WHERE user_id IN (SELECT customer_id FROM Customer);

-- EXCEPT-style (nested query): users with no table reservation
SELECT username FROM User
WHERE user_id NOT IN (SELECT customer_id FROM TableReservation);

-- LEFT (outer) JOIN
SELECT u.username, t.reservation_id
FROM User u LEFT JOIN TableReservation t ON u.user_id = t.customer_id;

-- EXISTS
SELECT username FROM User u
WHERE EXISTS (SELECT 1 FROM TableReservation t WHERE t.customer_id = u.user_id);

-- User with the highest wallet balance
SELECT username FROM User
WHERE user_id = (SELECT customer_id FROM Wallet ORDER BY balance DESC LIMIT 1);

-- View
SELECT * FROM TableReservationsView;

-- Function: discount rate for each wallet
SELECT customer_id, points, GetDiscountRate(points) AS discount FROM Wallet;

-- Procedure + Trigger: add 30 SAR to customer 1, then see the logged change
CALL AddToWallet(1, 30.00);
SELECT * FROM WalletUpdateHistory;

-- DELETE example (wrapped in a transaction and rolled back so data stays intact)
START TRANSACTION;
DELETE FROM User WHERE user_id = 10;
SELECT * FROM User;
ROLLBACK;
