/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewBookings extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> filterBox;
    private JTextField searchField;
    
    public ViewBookings() {
        setTitle("View All Bookings");
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // ========== TOP PANEL ==========
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(52, 73, 94));
        topPanel.setPreferredSize(new Dimension(1200, 80));
        topPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        
        JLabel title = new JLabel("📋 ALL BOOKINGS");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        topPanel.add(title);
        
        // Filter options
        filterBox = new JComboBox<>(new String[]{"All Bookings", "Today", "This Week", "This Month", "By Passenger"});
        filterBox.setPreferredSize(new Dimension(150, 30));
        filterBox.addActionListener(e -> loadData());
        topPanel.add(filterBox);
        
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(200, 30));
        searchField.setToolTipText("Search by passenger name or mobile");
        topPanel.add(searchField);
        
        JButton searchBtn = new JButton("🔍 Search");
        searchBtn.setBackground(new Color(46, 204, 113));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.addActionListener(e -> loadData());
        topPanel.add(searchBtn);
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(new Color(52, 152, 219));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadData());
        topPanel.add(refreshBtn);
        
        add(topPanel, BorderLayout.NORTH);
        
        // ========== CENTER PANEL (Table) ==========
        String[] columns = {
            "Booking ID", "Passenger Name", "Mobile", "Bus No.", "Route", 
            "Destination", "Date", "Seats", "Seat Numbers", "Total Fare (Rs.)", "Status"
        };
        
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setPreferredWidth(60);
        table.getColumnModel().getColumn(8).setPreferredWidth(100);
        table.getColumnModel().getColumn(9).setPreferredWidth(100);
        table.getColumnModel().getColumn(10).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);
        
        // ========== BOTTOM PANEL ==========
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(236, 240, 241));
        bottomPanel.setPreferredSize(new Dimension(1200, 50));
        bottomPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        
        JButton printBtn = new JButton("🖨️ Print Report");
        printBtn.setBackground(new Color(155, 89, 182));
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton closeBtn = new JButton("❌ Close");
        closeBtn.setBackground(new Color(231, 76, 60));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Arial", Font.BOLD, 14));
        closeBtn.addActionListener(e -> dispose());
        
        bottomPanel.add(printBtn);
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Load initial data
        loadData();
    }
    
    private void loadData() {
        model.setRowCount(0);
        
        StringBuilder sql = new StringBuilder(
            "SELECT b.id, b.passenger_name, b.passenger_mobile, " +
            "bus.bus_number, r.route_name, COALESCE(dest.destination_name, 'N/A') as destination, " +
            "b.booking_date, b.seats, COALESCE(b.seat_numbers, 'Not selected') as seat_numbers, " +
            "b.total_fare, b.status " +
            "FROM bookings b " +
            "JOIN schedules s ON b.schedule_id = s.id " +
            "JOIN buses bus ON s.bus_id = bus.id " +
            "JOIN routes r ON s.route_id = r.id " +
            "LEFT JOIN destinations dest ON s.destination_id = dest.id "
        );
        
        // Apply filters
        String filter = (String) filterBox.getSelectedItem();
        String searchText = searchField.getText().trim();
        
        if ("Today".equals(filter)) {
            sql.append("WHERE DATE(b.booking_date) = CURDATE() ");
        } else if ("This Week".equals(filter)) {
            sql.append("WHERE YEARWEEK(b.booking_date) = YEARWEEK(CURDATE()) ");
        } else if ("This Month".equals(filter)) {
            sql.append("WHERE MONTH(b.booking_date) = MONTH(CURDATE()) AND YEAR(b.booking_date) = YEAR(CURDATE()) ");
        }
        
        if (!searchText.isEmpty()) {
            if (sql.toString().contains("WHERE")) {
                sql.append("AND (b.passenger_name LIKE ? OR b.passenger_mobile LIKE ?) ");
            } else {
                sql.append("WHERE (b.passenger_name LIKE ? OR b.passenger_mobile LIKE ?) ");
            }
        }
        
        sql.append("ORDER BY b.booking_date DESC, b.id DESC");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(sql.toString());
            
            if (!searchText.isEmpty()) {
                pst.setString(1, "%" + searchText + "%");
                pst.setString(2, "%" + searchText + "%");
            }
            
            ResultSet rs = pst.executeQuery();
            
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("passenger_name"),
                    rs.getString("passenger_mobile"),
                    rs.getString("bus_number"),
                    rs.getString("route_name"),
                    rs.getString("destination"),
                    rs.getDate("booking_date"),
                    rs.getInt("seats"),
                    rs.getString("seat_numbers"),
                    String.format("Rs. %.2f", rs.getDouble("total_fare")),
                    rs.getString("status")
                });
            }
            
            // Show summary
            if (model.getRowCount() > 0) {
                setTitle("View Bookings - Total: " + model.getRowCount() + " bookings");
            }
            
        } catch(SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading bookings: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}