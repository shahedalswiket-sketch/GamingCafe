package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class UIStyle {
    public static final Color PRIMARY = new Color(38, 70, 83);
    public static final Color SECONDARY = new Color(42, 157, 143);
    public static final Color ACCENT = new Color(233, 196, 106);
    public static final Color BACKGROUND = new Color(244, 241, 222);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font TEXT_FONT = new Font("Segoe UI", Font.PLAIN, 15);

    public static JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isPressed()) {
                    g.setColor(ACCENT.darker());
                } else if (getModel().isRollover()) {
                    g.setColor(ACCENT);
                } else {
                    g.setColor(SECONDARY);
                }
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFont(TEXT_FONT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        return button;
    }

    public static JPanel createTitledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY, 2),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                HEADER_FONT,
                PRIMARY
        ));
        panel.setBackground(BACKGROUND);
        return panel;
    }
}
