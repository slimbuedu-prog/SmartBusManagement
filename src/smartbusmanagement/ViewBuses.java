/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewBuses extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    
    public ViewBuses() {
        setTitle("View All Buses");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Table
        String[] columns = {"ID", "Bus Number", "Registration", "Capacity", "Type", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        
        // Refresh button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(new Color(52, 152, 219));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadData());
        add(refreshBtn, BorderLayout.SOUTH);
        
        loadData();
    }
    
    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM buses");
            
            while(rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("bus_number"),
                    rs.getString("registration"),
                    rs.getInt("capacity"),
                    rs.getString("type"),
                    rs.getString("status")
                };
                model.addRow(row);
            }
        } catch(SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}