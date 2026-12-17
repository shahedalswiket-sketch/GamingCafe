package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class WelcomeFrame extends JFrame {
    public WelcomeFrame() {
        setTitle("✨ Welcome - Pixel & Play Cafe");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(UIStyle.BACKGROUND);
        setLayout(new BorderLayout());

        // Logo: put your image at assets/Pixel.jpeg (shows an emoji if the file is missing)
        JLabel imageLabel;
        ImageIcon icon = new ImageIcon("assets/Pixel.jpeg");
        if (icon.getIconWidth() > 0) {
            Image image = icon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
            imageLabel = new JLabel(new ImageIcon(image));
        } else {
            imageLabel = new JLabel("🎮☕");
            imageLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 90));
        }
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel welcomeText = new JLabel("<html><div style='text-align: center;'>"
                + "<h1 style='color:#264653;'>Welcome to <span style='color:#e76f51;'>Pixel & Play Cafe</span>!</h1>"
                + "<p style='font-size:14px;'>Your favorite spot for calm vibes, great coffee, and simple joys ✨</p>"
                + "</div></html>");
        welcomeText.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeText.setFont(UIStyle.HEADER_FONT);

        JButton continueBtn = UIStyle.createStyledButton("☕ Enter Cafe");
        continueBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UIStyle.BACKGROUND);
        centerPanel.add(imageLabel, BorderLayout.CENTER);
        centerPanel.add(welcomeText, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(UIStyle.BACKGROUND);
        bottomPanel.add(continueBtn);

        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
}
