package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class GamesFrame extends JFrame {
    private final Customer customer;
    private final JPanel gamesPanel;
    private Game selectedGame = null;
    private final Map<Integer, Game> gamesMap = new HashMap<>();

    public GamesFrame(Customer customer) {
        this.customer = customer;
        
        setTitle("🎮 Games - Pixel & Play Cafe");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIStyle.BACKGROUND);
        
        JLabel titleLabel = new JLabel("Available Games", SwingConstants.CENTER);
        titleLabel.setFont(UIStyle.HEADER_FONT);
        titleLabel.setForeground(UIStyle.PRIMARY);
        add(titleLabel, BorderLayout.NORTH);
        
        gamesPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        gamesPanel.setBackground(UIStyle.BACKGROUND);
        JScrollPane scrollPane = new JScrollPane(gamesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        loadGames();
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottomPanel.setBackground(UIStyle.BACKGROUND);
        
        JButton reserveButton = UIStyle.createStyledButton("📅 Reserve Game");
        reserveButton.addActionListener(e -> {
            if (selectedGame != null) {
                openReservationDialog();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a game first.");
            }
        });
        
        JButton redeemButton = UIStyle.createStyledButton("🎁 Redeem Points for Free Session");
        redeemButton.addActionListener(e -> {
            if (selectedGame != null) {
                redeemPointsForGame();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a game first.");
            }
        });
        
        bottomPanel.add(reserveButton);
        bottomPanel.add(redeemButton);
        
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        setVisible(true);
    }
    
    private void loadGames() {
        gamesPanel.removeAll();
        gamesMap.clear();
        
        try (Connection conn = DB.connect()) {
            String query = "SELECT * FROM Game ORDER BY type, name";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            
            String currentType = "";
            
            while (rs.next()) {
                int gameId = rs.getInt("game_id");
                String name = rs.getString("name");
                String type = rs.getString("type");
                double pricePerHour = rs.getDouble("price_per_hour");
                String status = rs.getString("status");
                
                // Add category header if type changes
                if (!type.equals(currentType)) {
                    JLabel typeLabel = new JLabel("📌 " + type + " Games");
                    typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                    typeLabel.setForeground(UIStyle.PRIMARY);
                    typeLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
                    gamesPanel.add(typeLabel);
                    currentType = type;
                }
                
                Game game = new Game(gameId, name, type, pricePerHour, status);
                gamesMap.put(gameId, game);
                
                JPanel gamePanel = new JPanel(new BorderLayout());
                gamePanel.setBackground(UIStyle.BACKGROUND);
                gamePanel.setBorder(BorderFactory.createLineBorder(UIStyle.SECONDARY, 1, true));
                
                String statusIcon = status.equals("Available") ? "✅" : "❌";
                String gameInfo = "<html><b>" + name + "</b><br>" +
                                 "Price: " + pricePerHour + " SAR/hour<br>" +
                                 "Status: " + statusIcon + " " + status + "</html>";
                
                JLabel gameLabel = new JLabel(gameInfo);
                gameLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                
                gamePanel.add(gameLabel, BorderLayout.CENTER);
                
                // Make panel clickable for selection
                gamePanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        for (Component comp : gamesPanel.getComponents()) {
                            if (comp instanceof JPanel) {
                                comp.setBackground(UIStyle.BACKGROUND);
                            }
                        }
                        gamePanel.setBackground(UIStyle.ACCENT);
                        selectedGame = game;
                    }
                });
                
                gamesPanel.add(gamePanel);
            }
            
            if (gamesMap.isEmpty()) {
                gamesPanel.add(new JLabel("No games available at the moment."));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading games: " + e.getMessage());
        }
        
        gamesPanel.revalidate();
        gamesPanel.repaint();
    }
    
    private void openReservationDialog() {
        if (selectedGame == null || !selectedGame.getStatus().equals("Available")) {
            JOptionPane.showMessageDialog(this, "This game is not available for reservation.");
            return;
        }
        
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Date picker (you might want to use JDatePicker or similar libraries for better date picking)
        JTextField dateField = new JTextField(LocalDate.now().toString());
        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);
        
        // Time pickers
        String[] hours = new String[24];
        for (int i = 0; i < 24; i++) {
            hours[i] = String.format("%02d:00", i);
        }
        
        JComboBox<String> startTimeCombo = new JComboBox<>(hours);
        startTimeCombo.setSelectedItem("12:00");
        form.add(new JLabel("Start Time:"));
        form.add(startTimeCombo);
        
        JComboBox<String> endTimeCombo = new JComboBox<>(hours);
        endTimeCombo.setSelectedItem("13:00");
        form.add(new JLabel("End Time:"));
        form.add(endTimeCombo);
        
        // Duration in hours and total price (calculated)
        JLabel priceLabel = new JLabel("Total Price: " + selectedGame.getPricePerHour() + " SAR");
        form.add(new JLabel("Duration:"));
        form.add(priceLabel);
        
        // Update price when times change
        ActionListener timeChangeListener = e -> {
            String startTime = (String) startTimeCombo.getSelectedItem();
            String endTime = (String) endTimeCombo.getSelectedItem();
            
            int startHour = Integer.parseInt(startTime.split(":")[0]);
            int endHour = Integer.parseInt(endTime.split(":")[0]);
            
            int durationHours = (endHour < startHour) ? (endHour + 24 - startHour) : (endHour - startHour);
            double totalPrice = durationHours * selectedGame.getPricePerHour();
            
            priceLabel.setText("Total Price: " + totalPrice + " SAR (for " + durationHours + " hours)");
        };
        
        startTimeCombo.addActionListener(timeChangeListener);
        endTimeCombo.addActionListener(timeChangeListener);
        
        int result = JOptionPane.showConfirmDialog(this, form, "Reserve " + selectedGame.getName(), 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDate date = LocalDate.parse(dateField.getText());
                String startTime = (String) startTimeCombo.getSelectedItem();
                String endTime = (String) endTimeCombo.getSelectedItem();
                
                int startHour = Integer.parseInt(startTime.split(":")[0]);
                int endHour = Integer.parseInt(endTime.split(":")[0]);
                
                int durationHours = (endHour < startHour) ? (endHour + 24 - startHour) : (endHour - startHour);
                double totalPrice = durationHours * selectedGame.getPricePerHour();
                
                if (durationHours <= 0) {
                    JOptionPane.showMessageDialog(this, "Invalid time selection. End time must be after start time.");
                    return;
                }
                
                // Check if the user has enough balance
                if (customer.getWallet().getMoney() < totalPrice) {
                    JOptionPane.showMessageDialog(this, "Insufficient balance. Please add funds.");
                    return;
                }
                
                // Process the reservation
                try (Connection conn = DB.connect()) {
                    String query = "INSERT INTO GameReservation (customer_id, game_id, reservation_date, start_time, end_time, total_price) "
                            + "VALUES (?, ?, ?, ?, ?, ?)";
                    PreparedStatement ps = conn.prepareStatement(query);
                    ps.setInt(1, customer.getId());
                    ps.setInt(2, selectedGame.getId());
                    ps.setDate(3, java.sql.Date.valueOf(date));
                    ps.setString(4, startTime + ":00");
                    ps.setString(5, endTime + ":00");
                    ps.setDouble(6, totalPrice);
                    
                    int affected = ps.executeUpdate();
                    
                    if (affected > 0) {
                        // Deduct the money from wallet
                        customer.getWallet().withdrawMoney(totalPrice);
                        
                        // Update game status if the reservation is for today
                        if (date.equals(LocalDate.now())) {
                            String updateQuery = "UPDATE Game SET status = 'Booked' WHERE game_id = ?";
                            PreparedStatement updatePS = conn.prepareStatement(updateQuery);
                            updatePS.setInt(1, selectedGame.getId());
                            updatePS.executeUpdate();
                        }
                        
                        JOptionPane.showMessageDialog(this, "Game reserved successfully!\n" +
                                "You earned " + (int)(totalPrice/10) + " points with this reservation.");
                        
                        // Refresh the games list
                        loadGames();
                    }
                }
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void redeemPointsForGame() {
        if (selectedGame == null || !selectedGame.getStatus().equals("Available")) {
            JOptionPane.showMessageDialog(this, "This game is not available for redemption.");
            return;
        }
        
        // Calculate points needed (equivalent to 1 hour)
        int pointsNeeded = (int) (selectedGame.getPricePerHour() * 10);
        
        if (customer.getWallet().getPoints() < pointsNeeded) {
            JOptionPane.showMessageDialog(this, 
                    "You don't have enough points for a free session.\n" +
                    "You have: " + customer.getWallet().getPoints() + " points\n" +
                    "Needed: " + pointsNeeded + " points");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Redeem " + pointsNeeded + " points for 1 hour of " + selectedGame.getName() + "?", 
                "Confirm Redemption", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Process the free session
            try {
                LocalDate today = LocalDate.now();
                LocalTime now = LocalTime.now();
                LocalTime endTime = now.plusHours(1);
                
                // Format times
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                String startTimeStr = now.format(timeFormatter);
                String endTimeStr = endTime.format(timeFormatter);
                
                // Redeem points
                if (customer.getWallet().redeemPointsForGameSession(pointsNeeded)) {
                    // Record the redemption
                    try (Connection conn = DB.connect()) {
                        String query = "INSERT INTO GameReservation (customer_id, game_id, reservation_date, start_time, end_time, total_price, status) "
                                + "VALUES (?, ?, ?, ?, ?, ?, 'Redeemed with Points')";
                        PreparedStatement ps = conn.prepareStatement(query);
                        ps.setInt(1, customer.getId());
                        ps.setInt(2, selectedGame.getId());
                        ps.setDate(3, java.sql.Date.valueOf(today));
                        ps.setString(4, startTimeStr);
                        ps.setString(5, endTimeStr);
                        ps.setDouble(6, 0.0); // Free session
                        
                        int affected = ps.executeUpdate();
                        
                        if (affected > 0) {
                            // Update game status
                            String updateQuery = "UPDATE Game SET status = 'Booked' WHERE game_id = ?";
                            PreparedStatement updatePS = conn.prepareStatement(updateQuery);
                            updatePS.setInt(1, selectedGame.getId());
                            updatePS.executeUpdate();
                            
                            JOptionPane.showMessageDialog(this, "Free game session redeemed successfully!\n" +
                                    "You can play " + selectedGame.getName() + " for 1 hour.\n" +
                                    "Remaining points: " + customer.getWallet().getPoints());
                            
                            // Refresh the games list
                            loadGames();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error processing redemption: " + e.getMessage());
            }
        }
    }
}
