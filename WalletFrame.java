package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class WalletFrame extends JFrame {
    private final Customer customer;
    
    public WalletFrame(Customer customer) {
        this.customer = customer;
        setTitle("💰 Wallet");
        setSize(350, 250);
        setLocationRelativeTo(null);

        Wallet wallet = customer.getWallet();
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIStyle.BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Balance and points info
        JLabel balanceLabel = new JLabel("💵 Balance: " + wallet.getMoney() + " SAR");
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        balanceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel pointsLabel = new JLabel("🎁 Points: " + wallet.getPoints());
        pointsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pointsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(balanceLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(pointsLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Points redemption options
        if (wallet.getPoints() > 0) {
            JLabel redeemLabel = new JLabel("Redeem your points for:");
            redeemLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            redeemLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(redeemLabel);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            // Option 1: Convert to balance
            JButton convertBtn = UIStyle.createStyledButton("🔄 Convert Points to Balance");
            convertBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            convertBtn.addActionListener(e -> {
                wallet.convertPointsToMoney();
                JOptionPane.showMessageDialog(this, "Points converted to balance. New balance: " + wallet.getMoney());
                dispose();
                new WalletFrame(customer);
            });
            panel.add(convertBtn);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            // Option 2: Redeem for free drink
            if (wallet.getPoints() >= 50) {
                JButton drinkBtn = UIStyle.createStyledButton("☕ Redeem for Free Drink (50 points)");
                drinkBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
                drinkBtn.addActionListener(e -> {
                    if (wallet.redeemPointsForItem(50)) {
                        JOptionPane.showMessageDialog(this, "You've redeemed 50 points for a free drink!\nShow this message to the barista.");
                        dispose();
                        new WalletFrame(customer);
                    } else {
                        JOptionPane.showMessageDialog(this, "Error redeeming points.");
                    }
                });
                panel.add(drinkBtn);
            }
        }

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBorder(null);
        add(scrollPane);
        setVisible(true);
    }
}
