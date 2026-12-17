package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class TableReservationFrame extends JFrame {
    private final Customer customer;
    private JTextField numberOfPeopleField;
    private JComboBox<String> floorComboBox;
    private JTextArea reservationSummary;

    public TableReservationFrame(Customer customer) {
        this.customer = customer;

        setTitle("📅 Reserve a Table");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIStyle.BACKGROUND);

        JPanel formPanel = UIStyle.createTitledPanel("Reservation Details");
        formPanel.setLayout(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Number of People:"));
        numberOfPeopleField = new JTextField();
        formPanel.add(numberOfPeopleField);

        formPanel.add(new JLabel("Floor:"));
        floorComboBox = new JComboBox<>(new String[]{"Upper", "Lower"});
        formPanel.add(floorComboBox);

        JButton reserveBtn = UIStyle.createStyledButton("✅ Reserve");
        reserveBtn.addActionListener(e -> reserveTable());
        formPanel.add(new JLabel());
        formPanel.add(reserveBtn);

        add(formPanel, BorderLayout.NORTH);

        reservationSummary = new JTextArea();
        reservationSummary.setEditable(false);
        reservationSummary.setFont(UIStyle.TEXT_FONT);
        JScrollPane scrollPane = new JScrollPane(reservationSummary);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📝 Reservation Summary"));
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private void reserveTable() {
        try {
            int numberOfPeople = Integer.parseInt(numberOfPeopleField.getText());
            String floor = (String) floorComboBox.getSelectedItem();

            if (numberOfPeople <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.");
                return;
            }

            double pricePerPerson = 50.00;
            double totalPrice = pricePerPerson * numberOfPeople;
            if (numberOfPeople > 6) totalPrice *= 0.9;

            // Check if the user has enough balance or wants to use points
            if (customer.getWallet().getMoney() < totalPrice) {
                // Check if they have enough points to redeem
                int pointsNeeded = (int)(totalPrice * 10);
                if (customer.getWallet().getPoints() >= pointsNeeded) {
                    int choice = JOptionPane.showConfirmDialog(this, 
                            "You don't have enough balance, but you have enough points.\n" +
                            "Would you like to redeem " + pointsNeeded + " points for this reservation?", 
                            "Redeem Points", JOptionPane.YES_NO_OPTION);
                    
                    if (choice == JOptionPane.YES_OPTION) {
                        if (customer.getWallet().redeemPointsForItem(pointsNeeded)) {
                            String summary = "✅ Reservation Confirmed! (Redeemed with Points)\n\n"
                                    + "- People: " + numberOfPeople + "\n"
                                    + "- Floor: " + floor + "\n"
                                    + "- Total Price: " + totalPrice + " SAR (Paid with points)\n"
                                    + "- Remaining Points: " + customer.getWallet().getPoints();
                            reservationSummary.setText(summary);
                            
                            saveReservation(numberOfPeople, floor, totalPrice, "Redeemed with Points");
                            return;
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Reservation canceled. Please add funds or reduce number of people.");
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient balance and points for this reservation.");
                    return;
                }
            } else {
                // Regular payment with balance
                if (customer.getWallet().withdrawMoney(totalPrice)) {
                    String summary = "✅ Reservation Confirmed!\n\n"
                            + "- People: " + numberOfPeople + "\n"
                            + "- Floor: " + floor + "\n"
                            + "- Total Price: " + totalPrice + " SAR\n"
                            + "- Points Earned: " + (int)(totalPrice/10);
                    reservationSummary.setText(summary);
                    
                    saveReservation(numberOfPeople, floor, totalPrice, "Active");
                } else {
                    JOptionPane.showMessageDialog(this, "Error processing payment.");
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format.");
        }
    }
    
    private void saveReservation(int numberOfPeople, String floor, double totalPrice, String status) {
        try (Connection conn = DB.connect()) {
            String query = "INSERT INTO TableReservation (customer_id, number_of_people, floor, total_price, status) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, customer.getId());
            ps.setInt(2, numberOfPeople);
            ps.setString(3, floor);
            ps.setDouble(4, totalPrice);
            ps.setString(5, status);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Reservation saved successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving reservation.");
        }
    }
}
