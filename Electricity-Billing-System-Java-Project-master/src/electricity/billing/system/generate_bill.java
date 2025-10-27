package electricity.billing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;

public class generate_bill extends JFrame implements ActionListener {

    Choice searchmonthcho;
    String meter;
    JTextArea area;
    JButton bill, saveButton;

    public generate_bill(String meter) {
        this.meter = meter;

        setSize(700, 750);
        setLocation(400, 50);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);
        setTitle("Generate Bill");

        // Label for month selection
        JLabel heading = new JLabel("Select Month");
        heading.setBounds(20, 20, 100, 20);
        add(heading);

        // Choice dropdown for months
        searchmonthcho = new Choice();
        searchmonthcho.setBounds(130, 20, 150, 20);
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        for (String m : months) searchmonthcho.add(m);
        add(searchmonthcho);

        // Text area to display bill
        area = new JTextArea();
        area.setBounds(20, 70, 650, 550);
        area.setFont(new Font("Senserif", Font.PLAIN, 14));
        area.setEditable(false);
        add(area);

        // Button to generate bill
        bill = new JButton("Generate Bill");
        bill.setBounds(150, 640, 150, 25);
        bill.setBackground(Color.BLUE);
        bill.setForeground(Color.WHITE);
        bill.addActionListener(this);
        add(bill);

        // Button to save bill as .txt
        saveButton = new JButton("Save Bill");
        saveButton.setBounds(350, 640, 150, 25);
        saveButton.setBackground(Color.GREEN.darker());
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> saveBillToFile());
        add(saveButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            database c = new database(); // Your database connection class
            String smonth = searchmonthcho.getSelectedItem();

            area.setText("\n  Power Limited");
            area.append("\n  Electricity Bill for the Month of " + smonth + ", 2023");
            area.append("\n------------------------------------------------------------\n");

            // --- Fetch Customer Info ---
            ResultSet rs = c.statement.executeQuery(
                    "SELECT * FROM new_customer WHERE meter_no = '" + meter + "'"
            );
            if (rs.next()) {
                area.append("\n Customer Name         : " + rs.getString("name"));
                area.append("\n Meter Number          : " + rs.getString("meter_no"));
                area.append("\n Address               : " + rs.getString("address"));
                area.append("\n City                  : " + rs.getString("city"));
                area.append("\n State                 : " + rs.getString("state"));
                area.append("\n Email                 : " + rs.getString("email"));
                area.append("\n Phone No              : " + rs.getString("phone_no"));
                area.append("\n------------------------------------------------------------\n");
            }

            // --- Fetch Meter Info ---
            rs = c.statement.executeQuery(
                    "SELECT * FROM meter_info WHERE meter_no = '" + meter + "'"
            );
            if (rs.next()) {
                area.append("\n Meter Location        : " + rs.getString("meter_location"));
                area.append("\n Meter Type            : " + rs.getString("meter_type"));
                area.append("\n Phase Code            : " + rs.getString("phase_code"));
                area.append("\n Bill Type             : " + rs.getString("bill_type"));
                area.append("\n Days                  : " + rs.getString("days"));
                area.append("\n------------------------------------------------------------\n");
            }

            // --- Fetch Tax Info (exclude non-existent column) ---
            rs = c.statement.executeQuery("SELECT * FROM tax");
            if (rs.next()) {
                area.append("\n Cost Per Unit         : " + rs.getString("cost_per_unit"));
                area.append("\n Meter Rent            : " + rs.getString("meter_rent"));
                area.append("\n Service Charge        : " + rs.getString("service_charge"));
                area.append("\n Service Tax           : " + rs.getString("service_tax"));
                area.append("\n Fixed Tax             : " + rs.getString("fixed_tax"));
                area.append("\n------------------------------------------------------------\n");
            }

            // --- Fetch Bill Info ---
            rs = c.statement.executeQuery(
                    "SELECT * FROM bill WHERE meter_no = '" + meter + "' AND month = '" + smonth + "'"
            );
            if (rs.next()) {
                area.append("\n Bill Month            : " + rs.getString("month"));
                area.append("\n Total Charges         : " + rs.getString("total_bill"));
                String status = rs.getString("status");
                area.append("\n Bill Status           : " + status);
                area.append("\n------------------------------------------------------------\n");

                // Highlight paid/unpaid in color
                if (status.equalsIgnoreCase("Paid")) {
                    area.setForeground(Color.GREEN.darker());
                    area.append("\n ✅ Payment Status: BILL ALREADY PAID");
                } else {
                    area.setForeground(Color.RED.darker());
                    area.append("\n ⚠️ Payment Status: BILL NOT PAID YET");
                }
            } else {
                area.setForeground(Color.BLACK);
                area.append("\n No bill found for this month!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error fetching bill details:\n" + ex.getMessage());
        }
    }

    // Save bill to a text file
    private void saveBillToFile() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File("bill.txt"));
            int option = chooser.showSaveDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                PrintWriter out = new PrintWriter(new FileWriter(chooser.getSelectedFile()));
                out.write(area.getText());
                out.close();
                JOptionPane.showMessageDialog(null, "Bill saved successfully!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error saving bill:\n" + e.getMessage());
        }
    }

    // Main method for testing
    public static void main(String[] args) {
        new generate_bill("12345"); // Replace with actual meter number
    }
}
