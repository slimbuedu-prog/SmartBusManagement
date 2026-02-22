/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;


import javax.swing.*;
import java.awt.*;

public class UserLogin extends JFrame {
    private JTextField nameField;
    private JTextField mobileField;
    
    public UserLogin() {
        setTitle("User Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        
        JLabel title = new JLabel("USER LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(100, 20, 150, 30);
        add(title);
        
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setBounds(50, 70, 80, 25);
        add(nameLabel);
        
        nameField = new JTextField();
        nameField.setBounds(130, 70, 150, 25);
        add(nameField);
        
        JLabel mobileLabel = new JLabel("Mobile:");
        mobileLabel.setBounds(50, 110, 80, 25);
        add(mobileLabel);
        
        mobileField = new JTextField();
        mobileField.setBounds(130, 110, 150, 25);
        add(mobileField);
        
        JButton loginBtn = new JButton("Continue");
        loginBtn.setBounds(100, 160, 100, 30);
        loginBtn.setBackground(new Color(52, 152, 219));
        loginBtn.setForeground(Color.WHITE);
        add(loginBtn);
        
        JButton backBtn = new JButton("Back");
        backBtn.setBounds(210, 160, 80, 30);
        backBtn.setBackground(new Color(52, 73, 94));
        backBtn.setForeground(Color.WHITE);
        add(backBtn);
        
        loginBtn.addActionListener(e -> {
            String name = nameField.getText();
            String mobile = mobileField.getText();
            
            if(!name.isEmpty() && !mobile.isEmpty()) {
                new BookTicket(name, mobile).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
            }
        });
        
        backBtn.addActionListener(e -> {
            new Main().main(null);
            dispose();
        });
    }
}