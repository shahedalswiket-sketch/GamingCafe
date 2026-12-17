package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class OrderFrame extends JFrame {
    private final Customer customer;
    private final DefaultListModel<String> orderListModel = new DefaultListModel<>();
    private final JLabel totalLabel = new JLabel("Total: 0.0 SAR");
    private double totalPrice = 0.0;

    private final Map<String, Double> menuItems = Map.of(
        "☕ Espresso", 12.0,
        "🍵 Matcha Latte", 18.0,
        "🥐 Croissant", 10.0,
        "🍰 Cheesecake", 20.0,
        "🥤 Iced Coffee", 15.0
    );

    public OrderFrame(Customer customer) {
        this.customer = customer;

        setTitle("☕ New Order - Pixel & Play Cafe");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIStyle.BACKGROUND);

        // MENU PANEL
        JPanel menuPanel = UIStyle.createTitledPanel("📋 Menu");
        menuPanel.setLayout(new GridLayout(menuItems.size(), 1, 5, 5));

        for (String item : menuItems.keySet()) {
            JButton btn = UIStyle.createStyledButton(item + " - " + menuItems.get(item) + " SAR");
            btn.addActionListener(e -> addItemToOrder(item));
            menuPanel.add(btn);
        }

        // ORDER SUMMARY PANEL
        JPanel orderPanel = UIStyle.createTitledPanel("🛒 Your Order");
        orderPanel.setLayout(new BorderLayout());

        JList<String> orderList = new JList<>(orderListModel);
        JScrollPane scrollPane = new JScrollPane(orderList);
        orderPanel.add(scrollPane, BorderLayout.CENTER);
        orderPanel.add(totalLabel, BorderLayout.SOUTH);

        // Bottom panel with checkout buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottomPanel.setBackground(UIStyle.BACKGROUND);
        
        JButton checkoutButton = UIStyle.createStyledButton("💰 Pay with Balance");
        checkoutButton.addActionListener(e -> placeOrder(false));
        
        JButton redeemButton = UIStyle.createStyledButton("🎁 Pay with Points");
        redeemButton.addActionListener(e -> placeOrder(true));
        
        bottomPanel.add(checkoutButton);
        bottomPanel.add(redeemButton);

        // Layout
        add(menuPanel, BorderLayout.WEST);
        add(orderPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void addItemToOrder(String item) {
        orderListModel.addElement(item);
        totalPrice += menuItems.get(item);
        updateTotalLabel();
    }

    private void updateTotalLabel() {
        totalLabel.setText("Total: " + totalPrice + " SAR");
    }

    private void placeOrder(boolean usePoints) {
        if (orderListModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items in order.");
            return;
        }
        
        if (usePoints) {
            // Calculate points needed
            int pointsNeeded = (int)(totalPrice * 10);
            Wallet wallet = customer.getWallet();
            
            if (wallet.getPoints() >= pointsNeeded) {
                int confirm = JOptionPane.showConfirmDialog(this, 
                        "Redeem " + pointsNeeded + " points for this order?", 
                        "Confirm Redemption", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (wallet.redeemPointsForItem(pointsNeeded)) {
                        JOptionPane.showMessageDialog(this, "✅ Order placed using " + pointsNeeded + " points!\n" +
                                "Remaining points: " + wallet.getPoints());
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Error processing points redemption.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "❌ Not enough points.\n" +
                        "You have: " + wallet.getPoints() + " points\n" +
                        "Needed: " + pointsNeeded + " points");
            }
        } else {
            // Regular payment with wallet balance
            Wallet wallet = customer.getWallet();
            if (wallet.withdrawMoney(totalPrice)) {
                JOptionPane.showMessageDialog(this, "✅ Order placed! Enjoy your items.\n" + 
                        "Remaining Balance: " + wallet.getMoney() + " SAR\n" +
                        "You earned " + (int)(totalPrice/10) + " points with this order!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Not enough balance.\nPlease add more funds.");
            }
        }
    }
}
