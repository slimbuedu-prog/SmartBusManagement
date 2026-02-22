/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package smartbusmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddBus extends JFrame {
    private JTextField busNoField, regNoField, capacityField;
    private JComboBox<String> typeBox, statusBox;
    
    public AddBus() {
        setTitle("Add New Bus");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        
        JLabel title = new JLabel("ADD NEW BUS");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(120, 20, 200, 30);
        add(title);
        
        // Form fields
        JLabel busNoLabel = new JLabel("Bus Number:");
        busNoLabel.setBounds(20, 70, 100, 25);
        add(busNoLabel);
        
        busNoField = new JTextField();
        busNoField.setBounds(130, 70, 200, 25);
        add(busNoField);
        
        JLabel regNoLabel = new JLabel("Registration:");
        regNoLabel.setBounds(20, 110, 100, 25);
        add(regNoLabel);
        
        regNoField = new JTextField();
        regNoField.setBounds(130, 110, 200, 25);
        add(regNoField);
        
        JLabel capacityLabel = new JLabel("Capacity:");
        capacityLabel.setBounds(20, 150, 100, 25);
        add(capacityLabel);
        
        capacityField = new JTextField();
        capacityField.setBounds(130, 150, 200, 25);
        add(capacityField);
        
        JLabel typeLabel = new JLabel("Bus Type:");
        typeLabel.setBounds(20, 190, 100, 25);
        add(typeLabel);
        
        typeBox = new JComboBox<>(new String[]{"AC", "Non-AC", "Sleeper"});
        typeBox.setBounds(130, 190, 200, 25);
        add(typeBox);
        
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(20, 230, 100, 25);
        add(statusLabel);
        
        statusBox = new JComboBox<>(new String[]{"Active", "Maintenance", "Inactive"});
        statusBox.setBounds(130, 230, 200, 25);
        add(statusBox);
        
        JButton saveBtn = new JButton("Save Bus");
        saveBtn.setBounds(100, 280, 100, 30);
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        add(saveBtn);
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(220, 280, 100, 30);
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        add(cancelBtn);
        
        saveBtn.addActionListener(e -> saveBus());
        cancelBtn.addActionListener(e -> dispose());
    }
    
    private void saveBus() {
        String busNo = busNoField.getText();
        String regNo = regNoField.getText();
        String capacity = capacityField.getText();
        String type = (String) typeBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        
        if(busNo.isEmpty() || regNo.isEmpty() || capacity.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        
        try {
            int cap = Integer.parseInt(capacity);
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO buses (bus_number, registration, capacity, type, status) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, busNo);
                pst.setString(2, regNo);
                pst.setInt(3, cap);
                pst.setString(4, type);
                pst.setString(5, status);
                
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Bus Added Successfully!");
                dispose();
                
            } catch(SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacity must be a number!");
        }
    }
}