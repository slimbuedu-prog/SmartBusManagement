/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class CreateSchedule extends JFrame {
    private JComboBox<String> busBox, driverBox, routeBox, destinationBox;
    private JTextField timeField, fareField;
    private JButton calculateBtn;
    
    public CreateSchedule() {
        setTitle("Create Schedule");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 248, 255));
        
        // Title
        JLabel title = new JLabel("📅 CREATE SCHEDULE");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(41, 128, 185));
        title.setBounds(130, 20, 300, 30);
        add(title);
        
        // Bus Selection
        addLabel("Select Bus:", 20, 80);
        busBox = new JComboBox<>();
        busBox.setBounds(150, 80, 280, 30);
        busBox.setBackground(Color.WHITE);
        add(busBox);
        
        // Driver Selection
        addLabel("Select Driver:", 20, 130);
        driverBox = new JComboBox<>();
        driverBox.setBounds(150, 130, 280, 30);
        driverBox.setBackground(Color.WHITE);
        add(driverBox);
        
        // Route Selection
        addLabel("Select Route:", 20, 180);
        routeBox = new JComboBox<>();
        routeBox.setBounds(150, 180, 280, 30);
        routeBox.setBackground(Color.WHITE);
        add(routeBox);
        
        // Destination Selection (NEW)
        addLabel("Destination:", 20, 230);
        destinationBox = new JComboBox<>();
        destinationBox.setBounds(150, 230, 280, 30);
        destinationBox.setBackground(Color.WHITE);
        add(destinationBox);
        
        // Time
        addLabel("Time (HH:MM):", 20, 280);
        timeField = new JTextField();
        timeField.setBounds(150, 280, 280, 30);
        timeField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(timeField);
        
        // Fare (in NPR)
        addLabel("Fare (Rs.):", 20, 330);
        fareField = new JTextField();
        fareField.setBounds(150, 330, 180, 30);
        fareField.setEditable(false);
        fareField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        fareField.setBackground(Color.WHITE);
        add(fareField);
        
        // Calculate Button
        calculateBtn = new JButton("Calculate Fare");
        calculateBtn.setBounds(340, 330, 120, 30);
        calculateBtn.setBackground(new Color(52, 152, 219));
        calculateBtn.setForeground(Color.WHITE);
        calculateBtn.setFocusPainted(false);
        calculateBtn.addActionListener(e -> calculateFare());
        add(calculateBtn);
        
        // Save Button
        JButton saveBtn = new JButton("✅ Create Schedule");
        saveBtn.setBounds(150, 390, 180, 35);
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> saveSchedule());
        add(saveBtn);
        
        // Cancel Button
        JButton cancelBtn = new JButton("❌ Cancel");
        cancelBtn.setBounds(340, 390, 100, 35);
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
        
        // Load data
        loadData();
        loadDestinations();
    }
    
    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setBounds(x, y, 120, 30);
        add(label);
    }
    
    private void loadData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Load buses
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT bus_number FROM buses WHERE status='Active'");
            while(rs.next()) {
                busBox.addItem(rs.getString("bus_number"));
            }
            
            // Load drivers
            rs = stmt.executeQuery("SELECT name FROM drivers WHERE status='Available'");
            while(rs.next()) {
                driverBox.addItem(rs.getString("name"));
            }
            
            // Load routes
            rs = stmt.executeQuery("SELECT route_name FROM routes");
            while(rs.next()) {
                routeBox.addItem(rs.getString("route_name"));
            }
        } catch(SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }
    
    // NEW: Load destinations
    private void loadDestinations() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT destination_name FROM destinations");
            destinationBox.addItem("None");  // Optional: allow no destination
            while(rs.next()) {
                destinationBox.addItem(rs.getString("destination_name"));
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void calculateFare() {
        String route = (String) routeBox.getSelectedItem();
        String destination = (String) destinationBox.getSelectedItem();
        
        if(route != null) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                // Get route base fare
                PreparedStatement pst = conn.prepareStatement("SELECT base_fare FROM routes WHERE route_name=?");
                pst.setString(1, route);
                ResultSet rs = pst.executeQuery();
                
                double fare = 0;
                if(rs.next()) {
                    fare = rs.getDouble("base_fare");
                }
                
                // Add destination fare if selected
                if(destination != null && !destination.equals("None")) {
                    PreparedStatement pst2 = conn.prepareStatement("SELECT fare_from_kathmandu FROM destinations WHERE destination_name=?");
                    pst2.setString(1, destination);
                    ResultSet rs2 = pst2.executeQuery();
                    if(rs2.next()) {
                        fare += rs2.getDouble("fare_from_kathmandu");
                    }
                }
                
                fareField.setText(String.format("%.2f", fare));
                
            } catch(SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void saveSchedule() {
        String bus = (String) busBox.getSelectedItem();
        String driver = (String) driverBox.getSelectedItem();
        String route = (String) routeBox.getSelectedItem();
        String destination = (String) destinationBox.getSelectedItem();
        String time = timeField.getText().trim();
        String fare = fareField.getText().trim();
        
        if(bus == null || driver == null || route == null || time.isEmpty() || fare.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO schedules (bus_id, driver_id, route_id, destination_id, schedule_date, schedule_time, fare, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'Scheduled')";
            PreparedStatement pst = conn.prepareStatement(sql);
            
            // Get IDs
            pst.setInt(1, getId(conn, "buses", "bus_number", bus));
            pst.setInt(2, getId(conn, "drivers", "name", driver));
            pst.setInt(3, getId(conn, "routes", "route_name", route));
            
            // Handle destination (can be null)
            if(destination != null && !destination.equals("None")) {
                pst.setInt(4, getId(conn, "destinations", "destination_name", destination));
            } else {
                pst.setNull(4, Types.INTEGER);
            }
            
            pst.setDate(5, Date.valueOf(LocalDate.now()));
            pst.setString(6, time);
            pst.setDouble(7, Double.parseDouble(fare));
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Schedule Created Successfully!");
            dispose();
            
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }
    
    private int getId(Connection conn, String table, String column, String value) throws SQLException {
        PreparedStatement pst = conn.prepareStatement("SELECT id FROM " + table + " WHERE " + column + "=?");
        pst.setString(1, value);
        ResultSet rs = pst.executeQuery();
        if(rs.next()) {
            return rs.getInt("id");
        }
        return -1;
    }
}