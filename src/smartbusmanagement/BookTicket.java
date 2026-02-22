/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BookTicket extends JFrame {
    private String userName, userMobile;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> routeFilter, destinationFilter, busTypeFilter;
    private JTextField dateField;
    private JLabel welcomeLabel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JLabel selectedCountLabel, totalFareLabel;
    private java.util.List<Integer> selectedSeats = new ArrayList<>();
    private int currentScheduleId = -1;
    private double currentFare = 0;
    
    public BookTicket(String name, String mobile) {
        this.userName = name;
        this.userMobile = mobile;
        
        setTitle("Book Ticket - Welcome " + name);
        setSize(1300, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // ========== TOP PANEL ==========
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(44, 62, 80));
        topPanel.setLayout(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(1300, 100));
        
        // Welcome Section
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        welcomePanel.setBackground(new Color(44, 62, 80));
        welcomeLabel = new JLabel("👤 Welcome: " + name + " | 📱 Mobile: " + mobile);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        welcomePanel.add(welcomeLabel);
        
        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        filterPanel.setBackground(new Color(44, 62, 80));
        
        // Route Filter
        filterPanel.add(new JLabel("📍 Route:"));
        routeFilter = new JComboBox<>();
        routeFilter.addItem("All Routes");
        routeFilter.setPreferredSize(new Dimension(150, 30));
        routeFilter.setBackground(Color.WHITE);
        filterPanel.add(routeFilter);
        
        // Destination Filter (NEW)
        filterPanel.add(new JLabel("🎯 Destination:"));
        destinationFilter = new JComboBox<>();
        destinationFilter.addItem("All Destinations");
        destinationFilter.setPreferredSize(new Dimension(150, 30));
        destinationFilter.setBackground(Color.WHITE);
        filterPanel.add(destinationFilter);
        
        // Bus Type Filter (NEW)
        filterPanel.add(new JLabel("🚌 Bus Type:"));
        busTypeFilter = new JComboBox<>(new String[]{"All Types", "AC", "Non-AC", "Sleeper", "Deluxe"});
        busTypeFilter.setPreferredSize(new Dimension(120, 30));
        busTypeFilter.setBackground(Color.WHITE);
        filterPanel.add(busTypeFilter);
        
        // Date Selection (NEW)
        filterPanel.add(new JLabel("📅 Date:"));
        dateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        dateField.setPreferredSize(new Dimension(120, 30));
        filterPanel.add(dateField);
        
        // Refresh Button
        JButton refreshBtn = new JButton("🔄 Search Buses");
        refreshBtn.setBackground(new Color(46, 204, 113));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 12));
        refreshBtn.setPreferredSize(new Dimension(150, 35));
        refreshBtn.addActionListener(e -> loadSchedules());
        filterPanel.add(refreshBtn);
        
        topPanel.add(welcomePanel, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        
        // ========== CENTER PANEL (Bus List) ==========
        String[] columns = {
            "ID", "Bus No.", "Bus Type", "Driver", "Route", 
            "Destination", "Departure", "Fare (Rs.)", "Available", "Select"
        };
        
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9; // Select column editable
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 9) return Boolean.class; // Checkbox for selection
                if (column == 8) return Integer.class; // Available seats
                if (column == 7) return Double.class;  // Fare
                return String.class;
            }
        };
        
        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setPreferredWidth(70);
        table.getColumnModel().getColumn(9).setPreferredWidth(60);
        
        // Add sorter for filtering
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("🚌 Available Buses"));
        add(scrollPane, BorderLayout.CENTER);
        
        // ========== BOTTOM PANEL (Booking Summary & Actions) ==========
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(236, 240, 241));
        bottomPanel.setPreferredSize(new Dimension(1300, 120));
        
        // Selected Buses Summary
        JPanel summaryPanel = new JPanel(new GridLayout(2, 4, 10, 5));
        summaryPanel.setBackground(new Color(236, 240, 241));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("📋 Booking Summary"));
        
        summaryPanel.add(new JLabel("Selected Buses:"));
        selectedCountLabel = new JLabel("0");
        selectedCountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        summaryPanel.add(selectedCountLabel);
        
        summaryPanel.add(new JLabel("Total Fare:"));
        totalFareLabel = new JLabel("Rs. 0.00");
        totalFareLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalFareLabel.setForeground(new Color(192, 57, 43));
        summaryPanel.add(totalFareLabel);
        
        summaryPanel.add(new JLabel("Passenger:"));
        summaryPanel.add(new JLabel(name));
        
        summaryPanel.add(new JLabel("Mobile:"));
        summaryPanel.add(new JLabel(mobile));
        
        // Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actionPanel.setBackground(new Color(236, 240, 241));
        
        JButton selectSeatsBtn = new JButton("💺 Select Seats");
        selectSeatsBtn.setBackground(new Color(52, 152, 219));
        selectSeatsBtn.setForeground(Color.WHITE);
        selectSeatsBtn.setFont(new Font("Arial", Font.BOLD, 14));
        selectSeatsBtn.setPreferredSize(new Dimension(150, 40));
        selectSeatsBtn.addActionListener(e -> openSeatSelection());
        
        JButton bookNowBtn = new JButton("✅ Book Now");
        bookNowBtn.setBackground(new Color(46, 204, 113));
        bookNowBtn.setForeground(Color.WHITE);
        bookNowBtn.setFont(new Font("Arial", Font.BOLD, 16));
        bookNowBtn.setPreferredSize(new Dimension(150, 40));
        bookNowBtn.addActionListener(e -> processBooking());
        
        JButton clearBtn = new JButton("🔄 Clear Selection");
        clearBtn.setBackground(new Color(241, 176, 39));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFont(new Font("Arial", Font.BOLD, 14));
        clearBtn.setPreferredSize(new Dimension(150, 40));
        clearBtn.addActionListener(e -> clearSelection());
        
        actionPanel.add(selectSeatsBtn);
        actionPanel.add(bookNowBtn);
        actionPanel.add(clearBtn);
        
        bottomPanel.add(summaryPanel, BorderLayout.CENTER);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Load data
        loadRoutes();
        loadDestinations();
        loadSchedules();
        
        // Add selection listener
        table.getModel().addTableModelListener(e -> {
            if (e.getColumn() == 9) {
                updateSummary();
            }
        });
    }
    
    private void loadRoutes() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DISTINCT route_name FROM routes ORDER BY route_name");
            while(rs.next()) {
                routeFilter.addItem(rs.getString("route_name"));
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadDestinations() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT destination_name FROM destinations ORDER BY destination_name");
            while(rs.next()) {
                destinationFilter.addItem(rs.getString("destination_name"));
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadSchedules() {
        model.setRowCount(0);
        selectedSeats.clear();
        updateSummary();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "SELECT s.id, b.bus_number, b.type as bus_type, d.name as driver_name, " +
                "r.route_name, COALESCE(dest.destination_name, 'N/A') as destination, " +
                "s.schedule_time, s.fare, " +
                "(b.capacity - COALESCE((SELECT SUM(seats) FROM bookings WHERE schedule_id = s.id), 0)) as available " +
                "FROM schedules s " +
                "JOIN buses b ON s.bus_id = b.id " +
                "JOIN drivers d ON s.driver_id = d.id " +
                "JOIN routes r ON s.route_id = r.id " +
                "LEFT JOIN destinations dest ON s.destination_id = dest.id " +
                "WHERE s.schedule_date = ? AND s.status = 'Scheduled' "
            );
            
            ArrayList<Object> params = new ArrayList<>();
            params.add(Date.valueOf(dateField.getText().trim()));
            
            // Apply filters
            if (routeFilter.getSelectedIndex() > 0) {
                sql.append(" AND r.route_name = ?");
                params.add(routeFilter.getSelectedItem());
            }
            
            if (destinationFilter.getSelectedIndex() > 0) {
                sql.append(" AND dest.destination_name = ?");
                params.add(destinationFilter.getSelectedItem());
            }
            
            if (busTypeFilter.getSelectedIndex() > 0) {
                sql.append(" AND b.type = ?");
                params.add(busTypeFilter.getSelectedItem());
            }
            
            sql.append(" ORDER BY s.schedule_time");
            
            PreparedStatement pst = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = pst.executeQuery();
            
            while(rs.next()) {
                int available = rs.getInt("available");
                if (available > 0) { // Only show buses with available seats
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("bus_number"),
                        rs.getString("bus_type"),
                        rs.getString("driver_name"),
                        rs.getString("route_name"),
                        rs.getString("destination"),
                        rs.getString("schedule_time"),
                        rs.getDouble("fare"),
                        available,
                        false // Checkbox for selection
                    });
                }
            }
            
            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, 
                    "No buses available for selected criteria!", 
                    "Information", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch(SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading schedules: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateSummary() {
        int selectedCount = 0;
        double totalFare = 0;
        selectedSeats.clear();
        
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean selected = (Boolean) model.getValueAt(i, 9);
            if (selected != null && selected) {
                selectedCount++;
                int scheduleId = (Integer) model.getValueAt(i, 0);
                double fare = (Double) model.getValueAt(i, 7);
                selectedSeats.add(scheduleId);
                totalFare += fare;
                
                // Store current selection for seat selection
                currentScheduleId = scheduleId;
                currentFare = fare;
            }
        }
        
        selectedCountLabel.setText(String.valueOf(selectedCount));
        totalFareLabel.setText(String.format("Rs. %.2f", totalFare));
    }
    
    private void openSeatSelection() {
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please select a bus first!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (selectedSeats.size() > 1) {
            JOptionPane.showMessageDialog(this, 
                "Please select only one bus for seat selection!", 
                "Multiple Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Open seat selection dialog
        SeatSelectionDialog seatDialog = new SeatSelectionDialog(this, 
            currentScheduleId, currentFare, userName, userMobile);
        seatDialog.setVisible(true);
    }
    
    private void processBooking() {
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please select at least one bus!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Ask for number of seats per bus
        String seatsInput = JOptionPane.showInputDialog(this,
            "Enter number of seats per bus:",
            "Seat Selection",
            JOptionPane.QUESTION_MESSAGE);
        
        if (seatsInput == null || seatsInput.trim().isEmpty()) {
            return;
        }
        
        try {
            int seats = Integer.parseInt(seatsInput);
            if (seats <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter valid number of seats!", 
                    "Invalid Input", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Check availability for each selected bus
            try (Connection conn = DatabaseConnection.getConnection()) {
                for (int scheduleId : selectedSeats) {
                    PreparedStatement checkStmt = conn.prepareStatement(
                        "SELECT (b.capacity - COALESCE((SELECT SUM(seats) FROM bookings WHERE schedule_id = ?), 0)) as available " +
                        "FROM schedules s " +
                        "JOIN buses b ON s.bus_id = b.id " +
                        "WHERE s.id = ?");
                    checkStmt.setInt(1, scheduleId);
                    checkStmt.setInt(2, scheduleId);
                    ResultSet rs = checkStmt.executeQuery();
                    
                    if (rs.next() && rs.getInt("available") < seats) {
                        JOptionPane.showMessageDialog(this, 
                            "Not enough seats available for one of the selected buses!", 
                            "Availability Error", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                
                // Show booking summary
                StringBuilder summary = new StringBuilder();
                summary.append("📋 BOOKING SUMMARY\n");
                summary.append("==================\n\n");
                summary.append("Passenger: ").append(userName).append("\n");
                summary.append("Mobile: ").append(userMobile).append("\n");
                summary.append("Seats per bus: ").append(seats).append("\n");
                summary.append("Number of buses: ").append(selectedSeats.size()).append("\n");
                summary.append("Total Fare: Rs. ").append(String.format("%.2f", calculateTotalFare() * seats)).append("\n\n");
                summary.append("Proceed with booking?");
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    summary.toString(),
                    "Confirm Booking",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    // Process booking for each selected bus
                    for (int scheduleId : selectedSeats) {
                        double fare = getFareForSchedule(scheduleId);
                        bookSchedule(scheduleId, seats, fare * seats);
                    }
                    
                    JOptionPane.showMessageDialog(this, 
                        "✅ Booking Successful!\n\n" +
                        "Total Buses: " + selectedSeats.size() + "\n" +
                        "Total Seats: " + (seats * selectedSeats.size()) + "\n" +
                        "Total Fare: Rs. " + String.format("%.2f", calculateTotalFare() * seats),
                        "Booking Confirmed",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Refresh and clear selection
                    loadSchedules();
                    clearSelection();
                }
            }
            
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid number!", 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
        } catch(SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Database Error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private double calculateTotalFare() {
        double total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean selected = (Boolean) model.getValueAt(i, 9);
            if (selected != null && selected) {
                total += (Double) model.getValueAt(i, 7);
            }
        }
        return total;
    }
    
    private double getFareForSchedule(int scheduleId) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if ((Integer) model.getValueAt(i, 0) == scheduleId) {
                return (Double) model.getValueAt(i, 7);
            }
        }
        return 0;
    }
    
    private void bookSchedule(int scheduleId, int seats, double totalFare) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO bookings (schedule_id, passenger_name, passenger_mobile, seats, total_fare, booking_date, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 'Confirmed')";
            PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pst.setInt(1, scheduleId);
            pst.setString(2, userName);
            pst.setString(3, userMobile);
            pst.setInt(4, seats);
            pst.setDouble(5, totalFare);
            pst.setDate(6, Date.valueOf(LocalDate.now()));
            
            pst.executeUpdate();
            
            ResultSet keys = pst.getGeneratedKeys();
            if (keys.next()) {
                int bookingId = keys.getInt(1);
                // Show print bill for last booking only
                if (scheduleId == selectedSeats.get(selectedSeats.size() - 1)) {
                    new PrintBill(bookingId, userName, userMobile, scheduleId, seats, totalFare).setVisible(true);
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void clearSelection() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt(false, i, 9);
        }
        selectedSeats.clear();
        updateSummary();
    }
    
    // Inner class for seat selection dialog
    class SeatSelectionDialog extends JDialog {
        private JPanel seatPanel;
        private JLabel selectedSeatsLabel;
        private java.util.List<Integer> selectedSeatNumbers = new ArrayList<>();
        private int scheduleId;
        private double fare;
        private String passengerName, passengerMobile;
        private int totalSeats = 40; // Default bus capacity
        
        public SeatSelectionDialog(JFrame parent, int scheduleId, double fare, 
                                  String passengerName, String passengerMobile) {
            super(parent, "Select Seats", true);
            this.scheduleId = scheduleId;
            this.fare = fare;
            this.passengerName = passengerName;
            this.passengerMobile = passengerMobile;
            
            setSize(600, 500);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());
            
            // Get bus capacity
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement pst = conn.prepareStatement(
                    "SELECT b.capacity FROM schedules s JOIN buses b ON s.bus_id = b.id WHERE s.id = ?");
                pst.setInt(1, scheduleId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    totalSeats = rs.getInt("capacity");
                }
            } catch(SQLException e) {
                e.printStackTrace();
            }
            
            // Top panel
            JPanel topPanel = new JPanel();
            topPanel.setBackground(new Color(52, 73, 94));
            topPanel.setPreferredSize(new Dimension(600, 50));
            
            JLabel titleLabel = new JLabel("💺 SELECT YOUR SEATS");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setForeground(Color.WHITE);
            topPanel.add(titleLabel);
            
            add(topPanel, BorderLayout.NORTH);
            
            // Seat panel
            seatPanel = new JPanel(new GridLayout(8, 5, 10, 10));
            seatPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            seatPanel.setBackground(Color.WHITE);
            
            // Create seat buttons
            for (int i = 1; i <= totalSeats; i++) {
                JButton seatBtn = new JButton(String.valueOf(i));
                seatBtn.setPreferredSize(new Dimension(60, 60));
                seatBtn.setBackground(new Color(52, 152, 219));
                seatBtn.setForeground(Color.WHITE);
                seatBtn.setFont(new Font("Arial", Font.BOLD, 14));
                
                // Check if seat is already booked
                boolean isBooked = checkSeatBooked(i);
                if (isBooked) {
                    seatBtn.setBackground(Color.RED);
                    seatBtn.setEnabled(false);
                }
                
                final int seatNumber = i;
                seatBtn.addActionListener(e -> {
                    if (selectedSeatNumbers.contains(seatNumber)) {
                        selectedSeatNumbers.remove((Integer) seatNumber);
                        seatBtn.setBackground(new Color(52, 152, 219));
                    } else {
                        selectedSeatNumbers.add(seatNumber);
                        seatBtn.setBackground(new Color(46, 204, 113));
                    }
                    updateSelectedSeats();
                });
                
                seatPanel.add(seatBtn);
            }
            
            JScrollPane scrollPane = new JScrollPane(seatPanel);
            add(scrollPane, BorderLayout.CENTER);
            
            // Bottom panel
            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.setBackground(new Color(236, 240, 241));
            bottomPanel.setPreferredSize(new Dimension(600, 80));
            
            selectedSeatsLabel = new JLabel("Selected Seats: None");
            selectedSeatsLabel.setFont(new Font("Arial", Font.BOLD, 14));
            selectedSeatsLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            bottomPanel.add(selectedSeatsLabel, BorderLayout.CENTER);
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(new Color(236, 240, 241));
            
            JButton confirmBtn = new JButton("✅ Confirm Selection");
            confirmBtn.setBackground(new Color(46, 204, 113));
            confirmBtn.setForeground(Color.WHITE);
            confirmBtn.setFont(new Font("Arial", Font.BOLD, 14));
            confirmBtn.addActionListener(e -> {
                if (selectedSeatNumbers.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Please select at least one seat!", 
                        "No Selection", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                int seats = selectedSeatNumbers.size();
                double total = fare * seats;
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Confirm Booking:\n" +
                    "Seats: " + selectedSeatNumbers + "\n" +
                    "Number of Seats: " + seats + "\n" +
                    "Total Fare: Rs. " + String.format("%.2f", total),
                    "Confirm",
                    JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    // Book the seats
                    bookSelectedSeats(selectedSeatNumbers, total);
                    dispose();
                }
            });
            
            JButton cancelBtn = new JButton("❌ Cancel");
            cancelBtn.setBackground(new Color(231, 76, 60));
            cancelBtn.setForeground(Color.WHITE);
            cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
            cancelBtn.addActionListener(e -> dispose());
            
            buttonPanel.add(confirmBtn);
            buttonPanel.add(cancelBtn);
            bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            add(bottomPanel, BorderLayout.SOUTH);
        }
        
        private boolean checkSeatBooked(int seatNumber) {
            // Check if seat is already booked
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM bookings WHERE schedule_id = ?");
                pst.setInt(1, scheduleId);
                ResultSet rs = pst.executeQuery();
                // This is simplified - you'd need a seat tracking system
                return false;
            } catch(SQLException e) {
                e.printStackTrace();
            }
            return false;
        }
        
        private void updateSelectedSeats() {
            if (selectedSeatNumbers.isEmpty()) {
                selectedSeatsLabel.setText("Selected Seats: None");
            } else {
                selectedSeatsLabel.setText("Selected Seats: " + selectedSeatNumbers);
            }
        }
        
        private void bookSelectedSeats(java.util.List<Integer> seats, double totalFare) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String seatList = seats.toString().replace("[", "").replace("]", "");
                
                String sql = "INSERT INTO bookings (schedule_id, passenger_name, passenger_mobile, seats, total_fare, booking_date, seat_numbers, status) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, 'Confirmed')";
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pst.setInt(1, scheduleId);
                pst.setString(2, passengerName);
                pst.setString(3, passengerMobile);
                pst.setInt(4, seats.size());
                pst.setDouble(5, totalFare);
                pst.setDate(6, Date.valueOf(LocalDate.now()));
                pst.setString(7, seatList);
                
                pst.executeUpdate();
                
                ResultSet keys = pst.getGeneratedKeys();
                if (keys.next()) {
                    int bookingId = keys.getInt(1);
                    new PrintBill(bookingId, passengerName, passengerMobile, scheduleId, seats.size(), totalFare).setVisible(true);
                }
                
                JOptionPane.showMessageDialog(this, 
                    "✅ Booking Successful!\n" +
                    "Seats: " + seats + "\n" +
                    "Total Fare: Rs. " + String.format("%.2f", totalFare),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch(SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}