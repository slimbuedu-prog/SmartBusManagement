/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddDestination extends JFrame {
    private JTextField nameField, locationField, fareField;
    private JTextArea descArea;
    
    public AddDestination() {
        setTitle("📍 Add New Destination");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 248, 255));
        
        // Title
        JLabel title = new JLabel("ADD NEW DESTINATION");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(41, 128, 185));
        title.setBounds(120, 20, 300, 30);
        add(title);
        
        // Form fields
        JLabel nameLabel = new JLabel("Destination Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setBounds(30, 80, 150, 25);
        add(nameLabel);
        
        nameField = new JTextField();
        nameField.setBounds(180, 80, 250, 30);
        nameField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(nameField);
        
        JLabel locationLabel = new JLabel("Location:");
        locationLabel.setFont(new Font("Arial", Font.BOLD, 14));
        locationLabel.setBounds(30, 130, 150, 25);
        add(locationLabel);
        
        locationField = new JTextField();
        locationField.setBounds(180, 130, 250, 30);
        locationField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(locationField);
        
        JLabel fareLabel = new JLabel("Fare from KTM (Rs.):");
        fareLabel.setFont(new Font("Arial", Font.BOLD, 14));
        fareLabel.setBounds(30, 180, 150, 25);
        add(fareLabel);
        
        fareField = new JTextField();
        fareField.setBounds(180, 180, 250, 30);
        fareField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(fareField);
        
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 14));
        descLabel.setBounds(30, 230, 150, 25);
        add(descLabel);
        
        descArea = new JTextArea();
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBounds(180, 230, 250, 80);
        descScroll.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(descScroll);
        
        // Buttons
        JButton saveBtn = new JButton("💾 Save Destination");
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setBounds(120, 340, 160, 40);
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> saveDestination());
        add(saveBtn);
        
        JButton cancelBtn = new JButton("❌ Cancel");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
        cancelBtn.setBounds(300, 340, 120, 40);
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
    }
    
    private void saveDestination() {
        String name = nameField.getText().trim();
        String location = locationField.getText().trim();
        String fare = fareField.getText().trim();
        String description = descArea.getText().trim();
        
        if(name.isEmpty() || location.isEmpty() || fare.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "⚠️ Please fill all required fields!", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            double fareValue = Double.parseDouble(fare);
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO destinations (destination_name, location, description, fare_from_kathmandu) VALUES (?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, name);
                pst.setString(2, location);
                pst.setString(3, description);
                pst.setDouble(4, fareValue);
                
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, 
                    "✅ Destination Added Successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                dispose();
                
            } catch(SQLException ex) {
                JOptionPane.showMessageDialog(this, 
                    "❌ Database Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "⚠️ Fare must be a valid number!", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
}