package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class Game {
    private final int id;
    private final String name;
    private final String type;
    private final double pricePerHour;
    private String status;
    
    public Game(int id, String name, String type, double pricePerHour, String status) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.pricePerHour = pricePerHour;
        this.status = status;
    }
    
    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public double getPricePerHour() { return pricePerHour; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
