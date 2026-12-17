# 🎮☕ Pixel & Play Café — Management System

A Java Swing desktop app for a gaming café: customers log in, order drinks, reserve tables and game sessions, and pay from a digital wallet that earns reward points.
Built with **Java (Swing) + MySQL (JDBC)** as a university project (CS 321 – OOP2 and CIS 235 – Databases, Imam Abdulrahman Bin Faisal University).

![Main menu](docs/screenshots/menu.png)

## Features

- **Login** against the `User` table
- **New order** from the café menu, paid with wallet balance or with points
- **Wallet**: view balance and points, add balance, convert points to balance, redeem a free drink
- **Table reservation** on the upper or lower floor (50 SAR per person, 10% off for groups over 6)
- **Games**: browse board, card, console and VR games, reserve by the hour, or redeem points for a free hour
- **My reservations**: table and game bookings in tabs
- Every purchase earns points (1 point per 10 SAR); every balance change is logged by a database trigger

| Games | Order | Wallet |
|---|---|---|
| ![](docs/screenshots/games.png) | ![](docs/screenshots/order.png) | ![](docs/screenshots/wallet.png) |

## Project structure

```
pixel-and-play-cafe/
├── src/main/java/cafesystemguii/   # Java source (one class per file)
│   ├── Cafesystemguii.java         # main()
│   ├── DB.java                     # MySQL connection (reads db.properties)
│   ├── UIStyle.java                # colors, fonts, styled buttons
│   ├── Customer.java, Wallet.java, Game.java
│   └── *Frame.java                 # one window per screen
├── database/
│   ├── schema.sql                  # creates the "cafe" database + sample data
│   └── queries.sql                 # example SQL queries from the DB course
├── assets/                         # put Pixel.jpeg (logo) here
├── docs/screenshots/
├── db.properties.example
└── pom.xml
```

## How to run

**You need:** JDK 17+, MySQL 8, and either Maven or NetBeans/IntelliJ.

1. **Create the database** — open `database/schema.sql` in MySQL Workbench and run the whole file
   (or `mysql -u root -p < database/schema.sql`). It creates a database called `cafe` with 10 sample users.
2. **Set your MySQL password** — copy `db.properties.example` to `db.properties` and put your password in it.
   (You can also use environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`.)
3. **Run the app** from the project folder:
   - **NetBeans / IntelliJ:** open the folder as a Maven project and run `cafesystemguii.Cafesystemguii`
   - **Command line:**
     ```bash
     mvn package
     java -jar target/pixel-and-play-cafe.jar
     ```
4. **Log in** with a sample account, e.g. `john` / `1234` or `sara` / `1234`.

> Run the app from the project root so it can find `db.properties` and `assets/Pixel.jpeg`.

## Database

Tables: `User`, `Customer`, `Wallet`, `MenuItem`, `TableReservation`, `Game`, `GameReservation`, `LoginHistory`, `WalletUpdateHistory`.
The schema also includes a view (`TableReservationsView`), a function (`GetDiscountRate`), a stored procedure (`AddToWallet`) and a trigger (`AfterWalletUpdate`).

## Team

Kadijha Al Bader · Shahed Al Swiket · Yomna Abutheeb · Ayat Alsaffar · Sarah Alkhuwaitem
