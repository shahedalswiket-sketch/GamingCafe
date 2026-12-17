package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class Wallet {
    private double money;
    private int points;
    private final int customerId;

    public Wallet(int customerId) {
        this.customerId = customerId;
        loadFromDB();
    }

    private void loadFromDB() {
        try (Connection conn = DB.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT balance, points FROM Wallet WHERE customer_id=?");
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                this.money = rs.getDouble("balance");
                this.points = rs.getInt("points");
            } else {
                PreparedStatement insert = conn.prepareStatement("INSERT INTO Wallet(customer_id, balance, points) VALUES (?, 0, 0)");
                insert.setInt(1, customerId);
                insert.executeUpdate();
                this.money = 0;
                this.points = 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addMoney(double amount) {
        this.money += amount;
        updateDB();
    }

    public boolean withdrawMoney(double amount) {
        if (amount <= money) {
            money -= amount;
            points += (int) (amount / 10);
            updateDB();
            return true;
        }
        return false;
    }

    public void convertPointsToMoney() {
        money += points;
        points = 0;
        updateDB();
    }
    
    public boolean redeemPointsForItem(int pointsRequired) {
        if (points >= pointsRequired) {
            points -= pointsRequired;
            updateDB();
            return true;
        }
        return false;
    }
    
    public boolean redeemPointsForGameSession(int pointsRequired) {
        if (points >= pointsRequired) {
            points -= pointsRequired;
            updateDB();
            return true;
        }
        return false;
    }

    public double getMoney() { return money; }
    public int getPoints() { return points; }

    private void updateDB() {
        try (Connection conn = DB.connect()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE Wallet SET balance=?, points=? WHERE customer_id=?");
            ps.setDouble(1, money);
            ps.setInt(2, points);
            ps.setInt(3, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
