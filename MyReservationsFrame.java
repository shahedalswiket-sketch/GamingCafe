package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class MyReservationsFrame extends JFrame {
    private final Customer customer;
    private final JPanel tableReservationsPanel;
    private final JPanel gameReservationsPanel;
    
    public MyReservationsFrame(Customer customer) {
        this.customer = customer;
        
        setTitle("📋 My Reservations");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIStyle.BACKGROUND);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Table Reservations Tab
        tableReservationsPanel = new JPanel(new BorderLayout());
        tableReservationsPanel.setBackground(UIStyle.BACKGROUND);
        
        // Game Reservations Tab
        gameReservationsPanel = new JPanel(new BorderLayout());
        gameReservationsPanel.setBackground(UIStyle.BACKGROUND);
        
        tabbedPane.addTab("Table Reservations", tableReservationsPanel);
        tabbedPane.addTab("Game Reservations", gameReservationsPanel);
        
        add(tabbedPane, BorderLayout.CENTER);
        
        loadTableReservations();
        loadGameReservations();
        
        setVisible(true);
    }
    
    private void loadTableReservations() {
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UIStyle.BACKGROUND);
        
        try (Connection conn = DB.connect()) {
            String query = "SELECT * FROM TableReservation WHERE customer_id=? ORDER BY reservation_date DESC";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, customer.getId());
            ResultSet rs = ps.executeQuery();
            
            boolean hasReservations = false;
            
            while (rs.next()) {
                hasReservations = true;
                int reservationId = rs.getInt("reservation_id");
                int people = rs.getInt("number_of_people");
                String floor = rs.getString("floor");
                double price = rs.getDouble("total_price");
                String date = rs.getTimestamp("reservation_date").toString();
                
                JPanel reservationPanel = new JPanel();
                reservationPanel.setLayout(new BoxLayout(reservationPanel, BoxLayout.Y_AXIS));
                reservationPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(5, 5, 5, 5),
                        BorderFactory.createLineBorder(UIStyle.SECONDARY)
                ));
                reservationPanel.setBackground(UIStyle.BACKGROUND);
                
                reservationPanel.add(new JLabel("📅 Date: " + date));
                reservationPanel.add(new JLabel("👥 People: " + people));
                reservationPanel.add(new JLabel("🏢 Floor: " + floor));
                reservationPanel.add(new JLabel("💰 Price: " + price + " SAR"));
                
                listPanel.add(reservationPanel);
                listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            if (!hasReservations) {
                listPanel.add(new JLabel("You have no table reservations."));
            }
            
            JScrollPane scrollPane = new JScrollPane(listPanel);
            tableReservationsPanel.add(scrollPane, BorderLayout.CENTER);
            
        } catch (SQLException e) {
            e.printStackTrace();
            tableReservationsPanel.add(new JLabel("Error loading reservations: " + e.getMessage()), BorderLayout.CENTER);
        }
    }
    
    private void loadGameReservations() {
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UIStyle.BACKGROUND);
        
        try (Connection conn = DB.connect()) {
            String query = "SELECT gr.*, g.name as game_name, g.type as game_type " +
                          "FROM GameReservation gr " +
                          "JOIN Game g ON gr.game_id = g.game_id " +
                          "WHERE gr.customer_id=? " +
                          "ORDER BY gr.reservation_date DESC, gr.start_time DESC";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, customer.getId());
            ResultSet rs = ps.executeQuery();
            
            boolean hasReservations = false;
            
            while (rs.next()) {
                hasReservations = true;
                int reservationId = rs.getInt("reservation_id");
                String gameName = rs.getString("game_name");
                String gameType = rs.getString("game_type");
                String date = rs.getDate("reservation_date").toString();
                String startTime = rs.getString("start_time");
                String endTime = rs.getString("end_time");
                double price = rs.getDouble("total_price");
                String status = rs.getString("status");
                
                JPanel reservationPanel = new JPanel();
                reservationPanel.setLayout(new BoxLayout(reservationPanel, BoxLayout.Y_AXIS));
                reservationPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(5, 5, 5, 5),
                        BorderFactory.createLineBorder(UIStyle.SECONDARY)
                ));
                reservationPanel.setBackground(UIStyle.BACKGROUND);
                
                String statusIcon = status.equals("Redeemed with Points") ? "🎁" : "✅";
                
                reservationPanel.add(new JLabel("🎮 Game: " + gameName + " (" + gameType + ")"));
                reservationPanel.add(new JLabel("📅 Date: " + date));
                reservationPanel.add(new JLabel("⏰ Time: " + startTime + " - " + endTime));
                reservationPanel.add(new JLabel("💰 Price: " + price + " SAR"));
                reservationPanel.add(new JLabel(statusIcon + " Status: " + status));
                
                listPanel.add(reservationPanel);
                listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            if (!hasReservations) {
                listPanel.add(new JLabel("You have no game reservations."));
            }
            
            JScrollPane scrollPane = new JScrollPane(listPanel);
            gameReservationsPanel.add(scrollPane, BorderLayout.CENTER);
            
        } catch (SQLException e) {
            e.printStackTrace();
            gameReservationsPanel.add(new JLabel("Error loading game reservations: " + e.getMessage()), BorderLayout.CENTER);
        }
    }
}
