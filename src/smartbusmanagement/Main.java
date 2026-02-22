/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package smartbusmanagement;


import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // This will show login options (Admin/User)
        String[] options = {"ADMIN", "USER"};
        int choice = JOptionPane.showOptionDialog(null,
            "Welcome to Smart Bus Management System\n\nLogin as:",
            "Bus Management System",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null, options, options[0]);
        
        if (choice == 0) {
            new AdminLogin().setVisible(true);
        } else if (choice == 1) {
            new UserLogin().setVisible(true);
        } else {
            System.exit(0);
        }
    }
}