/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ViewSchedules extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    
    public ViewSchedules() {
        setTitle("Today's Schedules");
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Title
        JLabel title = new JLabel("📅 TODAY'S SCHEDULES", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(41, 128, 185));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);
        
        // Table with Destination column
        String[] columns = {"ID", "Bus", "Driver", "Route", "Destination", "Time", "Fare (Rs.)", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        
        // Bottom Panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(52, 73, 94));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(new Color(46, 204, 113));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 14));
        refreshBtn.addActionListener(e -> loadData());
        
        JButton closeBtn = new JButton("❌ Close");
        closeBtn.setBackground(new Color(231, 76, 60));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Arial", Font.BOLD, 14));
        closeBtn.addActionListener(e -> dispose());
        
        bottomPanel.add(refreshBtn);
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadData();
    }
    
    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT s.*, b.bus_number, d.name as driver_name, r.route_name, dest.destination_name " +
                        "FROM schedules s " +
                        "JOIN buses b ON s.bus_id = b.id " +
                        "JOIN drivers d ON s.driver_id = d.id " +
                        "JOIN routes r ON s.route_id = r.id " +
                        "LEFT JOIN destinations dest ON s.destination_id = dest.id " +
                        "WHERE s.schedule_date = ?";
            
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setDate(1, Date.valueOf(LocalDate.now()));
            ResultSet rs = pst.executeQuery();
            
            while(rs.next()) {
                String destination = rs.getString("destination_name");
                if(destination == null) destination = "N/A";
                
                model.addRow(new Object[]{
                    rs.getInt("s.id"),
                    rs.getString("bus_number"),
                    rs.getString("driver_name"),
                    rs.getString("route_name"),
                    destination,  // Destination column
                    rs.getString("schedule_time"),
                    "Rs. " + rs.getDouble("fare"),  // NPR format
                    rs.getString("status")
                });
            }
        } catch(SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}