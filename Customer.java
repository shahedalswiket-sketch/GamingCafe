package cafesystemguii;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class Customer {
    private final int id;
    private final String username;
    private final Wallet wallet;

    public Customer(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.wallet = new Wallet(id);
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public Wallet getWallet() { return wallet; }
}
