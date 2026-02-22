/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package smartbusmanagement;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

public class PrintBill extends JFrame implements Printable {
    private int bookingId;
    private String passengerName, passengerMobile;
    private int scheduleId, seats;
    private double totalFare;
    private JTextArea billArea;
    
    public PrintBill(int bookingId, String name, String mobile, int scheduleId, int seats, double total) {
        this.bookingId = bookingId;
        this.passengerName = name;
        this.passengerMobile = mobile;
        this.scheduleId = scheduleId;
        this.seats = seats;
        this.totalFare = total;
        
        setTitle("Print Ticket");
        setSize(450, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        billArea = new JTextArea();
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        billArea.setEditable(false);
        billArea.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(billArea);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(52, 73, 94));
        
        JButton printBtn = new JButton("🖨️ Print Ticket");
        printBtn.setBackground(new Color(46, 204, 113));
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("Arial", Font.BOLD, 14));
        printBtn.addActionListener(e -> printTicket());
        
        JButton closeBtn = new JButton("❌ Close");
        closeBtn.setBackground(new Color(231, 76, 60));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Arial", Font.BOLD, 14));
        closeBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(printBtn);
        buttonPanel.add(closeBtn);
        add(buttonPanel, BorderLayout.SOUTH);
        
        generateBill();
    }
    
    private void generateBill() {
        StringBuilder bill = new StringBuilder();
        bill.append("=".repeat(60)).append("\n");
        bill.append("           NEPAL BUS SERVICE\n");
        bill.append("         SMART BUS MANAGEMENT\n");
        bill.append("=".repeat(60)).append("\n\n");
        
        bill.append("Booking ID: ").append(bookingId).append("\n");
        bill.append("Date: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
        bill.append("-".repeat(60)).append("\n\n");
        
        bill.append("👤 PASSENGER DETAILS:\n");
        bill.append("   Name : ").append(passengerName).append("\n");
        bill.append("   Mobile: ").append(passengerMobile).append("\n\n");
        
        // Get schedule details
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT b.bus_number, d.name as driver, r.route_name, dest.destination_name, " +
                        "s.schedule_time, s.fare " +
                        "FROM schedules s " +
                        "JOIN buses b ON s.bus_id = b.id " +
                        "JOIN drivers d ON s.driver_id = d.id " +
                        "JOIN routes r ON s.route_id = r.id " +
                        "LEFT JOIN destinations dest ON s.destination_id = dest.id " +
                        "WHERE s.id = ?";
            
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, scheduleId);
            ResultSet rs = pst.executeQuery();
            
            if(rs.next()) {
                bill.append("🚌 TRIP DETAILS:\n");
                bill.append("   Bus      : ").append(rs.getString("bus_number")).append("\n");
                bill.append("   Driver   : ").append(rs.getString("driver")).append("\n");
                bill.append("   Route    : ").append(rs.getString("route_name")).append("\n");
                
                String dest = rs.getString("destination_name");
                bill.append("   Destination: ").append(dest != null ? dest : "N/A").append("\n");
                
                bill.append("   Time     : ").append(rs.getString("schedule_time")).append("\n");
                bill.append("   Fare/seat: Rs. ").append(String.format("%.2f", rs.getDouble("fare"))).append("\n\n");
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
        
        bill.append("💰 BOOKING DETAILS:\n");
        bill.append("   Seats     : ").append(seats).append("\n");
        bill.append("   Total Fare: Rs. ").append(String.format("%.2f", totalFare)).append("\n\n");
        
        bill.append("-".repeat(60)).append("\n");
        bill.append("      THANK YOU FOR TRAVELING WITH US!\n");
        bill.append("         📞 Customer Care: 01-4444444\n");
        bill.append("-".repeat(60)).append("\n");
        
        billArea.setText(bill.toString());
    }
    
    private void printTicket() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this, "✅ Ticket sent to printer!");
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "❌ Print Error: " + e.getMessage());
            }
        }
    }
    
    @Override
    public int print(Graphics g, PageFormat pf, int page) throws PrinterException {
        if (page > 0) {
            return NO_SUCH_PAGE;
        }
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());
        
        // Draw the bill text
        String[] lines = billArea.getText().split("\n");
        int y = 20;
        FontMetrics metrics = g.getFontMetrics();
        
        for (String line : lines) {
            g.drawString(line, 10, y);
            y += metrics.getHeight();
        }
        
        return PAGE_EXISTS;
    }
}