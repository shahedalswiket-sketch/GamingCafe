package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class ProfileFrame extends JFrame {
    public ProfileFrame(Customer customer) {
        setTitle("👤 Profile");
        setSize(300, 200);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBackground(UIStyle.BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username: " + customer.getUsername()));
        panel.add(new JLabel("User ID: " + customer.getId()));

        add(panel);
        setVisible(true);
    }
}
