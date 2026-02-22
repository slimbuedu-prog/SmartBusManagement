/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {
    
    public MainMenu() {
        setTitle("Admin Main Menu");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        
        // Background Panel
        JPanel panel = new JPanel();
        panel.setBounds(0, 0, 600, 600);
        panel.setBackground(new Color(236, 240, 241));
        panel.setLayout(null);
        add(panel);
        
        JLabel title = new JLabel("🚌 ADMIN MAIN MENU");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(41, 128, 185));
        title.setBounds(150, 30, 350, 40);
        panel.add(title);
        
        // Buttons
        int y = 100;
        int width = 250;
        int height = 40;
        int startX = 175;
        
        String[] menuItems = {
            "1. Add New Bus",
            "2. View All Buses",
            "3. Add New Driver",
            "4. View All Drivers",
            "5. Add Destination",
            "6. Create Schedule",
            "7. View Today's Schedules",
            "8. View Bookings",      // This should be index 7
            "9. Logout"               // This should be index 8
        };
        
        Color[] colors = {
            new Color(52, 152, 219),
            new Color(46, 204, 113),
            new Color(155, 89, 182),
            new Color(241, 196, 15),
            new Color(230, 126, 34),
            new Color(231, 76, 60),
            new Color(52, 152, 219),
            new Color(46, 204, 113),  // Color for View Bookings
            new Color(192, 57, 43)
        };
        
        for(int i = 0; i < menuItems.length; i++) {
            JButton btn = new JButton(menuItems[i]);
            btn.setBounds(startX, y, width, height);
            btn.setBackground(colors[i]);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            panel.add(btn);
            
            final int index = i;
            btn.addActionListener(e -> handleMenu(index));
            
            y += height + 10;
        }
    }
    
    private void handleMenu(int index) {
        switch(index) {
            case 0: new AddBus().setVisible(true); break;
            case 1: new ViewBuses().setVisible(true); break;
            case 2: new AddDriver().setVisible(true); break;
            case 3: new ViewDrivers().setVisible(true); break;
            case 4: new AddDestination().setVisible(true); break;
            case 5: new CreateSchedule().setVisible(true); break;
            case 6: new ViewSchedules().setVisible(true); break;
            case 7: new ViewBookings().setVisible(true); break;  // This should match index 7
            case 8: 
                dispose();
                new Main().main(null);
                break;
        }
    }
}