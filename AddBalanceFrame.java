package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class AddBalanceFrame extends JFrame {
    public AddBalanceFrame(Customer customer) {
        String amountStr = JOptionPane.showInputDialog("💵 Enter amount to add:");
        if (amountStr == null) return; // user pressed Cancel
        try {
            double amount = Double.parseDouble(amountStr.trim());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than zero.");
                return;
            }
            customer.getWallet().addMoney(amount);
            JOptionPane.showMessageDialog(this, "Balance updated: " + customer.getWallet().getMoney());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount.");
        }
    }
}
