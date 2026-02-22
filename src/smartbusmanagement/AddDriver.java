/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;


import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddDriver extends JFrame {
    private JTextField nameField, licenseField, phoneField, expField;
    private JComboBox<String> statusBox;
    
    public AddDriver() {
        setTitle("Add New Driver");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setLayout(null);
        
        JLabel title = new JLabel("ADD NEW DRIVER");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(120, 20, 200, 30);
        add(title);
        
        addLabel("Full Name:", 20, 70);
        nameField = new JTextField();
        nameField.setBounds(150, 70, 180, 25);
        add(nameField);
        
        addLabel("License No:", 20, 110);
        licenseField = new JTextField();
        licenseField.setBounds(150, 110, 180, 25);
        add(licenseField);
        
        addLabel("Phone:", 20, 150);
        phoneField = new JTextField();
        phoneField.setBounds(150, 150, 180, 25);
        add(phoneField);
        
        addLabel("Experience:", 20, 190);
        expField = new JTextField();
        expField.setBounds(150, 190, 180, 25);
        add(expField);
        
        addLabel("Status:", 20, 230);
        statusBox = new JComboBox<>(new String[]{"Available", "On Trip", "Off Duty"});
        statusBox.setBounds(150, 230, 180, 25);
        add(statusBox);
        
        JButton saveBtn = new JButton("Save Driver");
        saveBtn.setBounds(100, 280, 120, 30);
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        add(saveBtn);
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(230, 280, 100, 30);
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        add(cancelBtn);
        
        saveBtn.addActionListener(e -> saveDriver());
        cancelBtn.addActionListener(e -> dispose());
    }
    
    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 120, 25);
        add(label);
    }
    
    private void saveDriver() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO drivers (name, license_no, phone, experience, status) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, nameField.getText());
            pst.setString(2, licenseField.getText());
            pst.setString(3, phoneField.getText());
            pst.setInt(4, Integer.parseInt(expField.getText()));
            pst.setString(5, (String) statusBox.getSelectedItem());
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Driver Added Successfully!");
            dispose();
            
        } catch(SQLException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}