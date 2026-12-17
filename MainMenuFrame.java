package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class MainMenuFrame extends JFrame {
    private final Customer customer;

    public MainMenuFrame(Customer customer) {
        this.customer = customer;
        setTitle("Main Menu - Pixel & Play Cafe");
        setSize(550, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIStyle.BACKGROUND);

        JLabel welcomeLabel = new JLabel("👋 Welcome, " + customer.getUsername(), SwingConstants.CENTER);
        welcomeLabel.setFont(UIStyle.HEADER_FONT);
        welcomeLabel.setForeground(UIStyle.PRIMARY);
        add(welcomeLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 2, 20, 20));
        buttonPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        buttonPanel.setBackground(UIStyle.BACKGROUND);

        JButton orderButton = UIStyle.createStyledButton("☕ New Order");
        JButton walletButton = UIStyle.createStyledButton("💰 Show Wallet");
        JButton addBalanceButton = UIStyle.createStyledButton("➕ Add Balance");
        JButton reserveButton = UIStyle.createStyledButton("📅 Reserve Table");
        JButton gamesButton = UIStyle.createStyledButton("🎮 Games");
        JButton profileButton = UIStyle.createStyledButton("👤 Profile");
        JButton myReservationsButton = UIStyle.createStyledButton("📋 My Reservations");
        JButton logoutButton = UIStyle.createStyledButton("🚪 Logout");

        orderButton.addActionListener(e -> new OrderFrame(customer));
        walletButton.addActionListener(e -> new WalletFrame(customer));
        addBalanceButton.addActionListener(e -> new AddBalanceFrame(customer));
        reserveButton.addActionListener(e -> new TableReservationFrame(customer));
        gamesButton.addActionListener(e -> new GamesFrame(customer));
        profileButton.addActionListener(e -> new ProfileFrame(customer));
        myReservationsButton.addActionListener(e -> new MyReservationsFrame(customer));
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame();
            }
        });

        buttonPanel.add(orderButton);
        buttonPanel.add(walletButton);
        buttonPanel.add(addBalanceButton);
        buttonPanel.add(reserveButton);
        buttonPanel.add(gamesButton);
        buttonPanel.add(myReservationsButton);
        buttonPanel.add(profileButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.CENTER);
        setVisible(true);
    }
}
