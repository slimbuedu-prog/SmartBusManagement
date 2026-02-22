/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AdminLogin extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public AdminLogin() {
        setTitle("Admin Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        
        JLabel title = new JLabel("ADMIN LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(100, 20, 150, 30);
        add(title);
        
        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 70, 80, 25);
        add(userLabel);
        
        usernameField = new JTextField();
        usernameField.setBounds(130, 70, 150, 25);
        add(usernameField);
        
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 110, 80, 25);
        add(passLabel);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(130, 110, 150, 25);
        add(passwordField);
        
        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(100, 160, 80, 30);
        loginBtn.setBackground(new Color(46, 204, 113));
        loginBtn.setForeground(Color.WHITE);
        add(loginBtn);
        
        JButton backBtn = new JButton("Back");
        backBtn.setBounds(190, 160, 80, 30);
        backBtn.setBackground(new Color(52, 73, 94));
        backBtn.setForeground(Color.WHITE);
        add(backBtn);
        
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if(username.equals("admin") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new MainMenu().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!");
            }
        });
        
        backBtn.addActionListener(e -> {
            new Main().main(null);
            dispose();
        });
    }
}