/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewDrivers extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    
    public ViewDrivers() {
        setTitle("View All Drivers");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        String[] columns = {"ID", "Name", "License No", "Phone", "Experience", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadData());
        add(refreshBtn, BorderLayout.SOUTH);
        
        loadData();
    }
    
    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM drivers");
            
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("license_no"),
                    rs.getString("phone"),
                    rs.getInt("experience"),
                    rs.getString("status")
                });
            }
        } catch(SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}