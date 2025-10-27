package electricity.billing.system;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class view_information extends JFrame {

    JTextArea area;
    String meter;

    public view_information(String meter) {
        this.meter = meter;

        setSize(700, 500);
        setLocation(400, 100);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);
        setTitle("View Customer Information");

        area = new JTextArea();
        area.setBounds(20, 20, 650, 400);
        area.setFont(new Font("Senserif", Font.PLAIN, 14));
        area.setEditable(false);
        add(area);

        loadCustomerInfo();

        setVisible(true);
    }

    private void loadCustomerInfo() {
        try {
            database c = new database();
            String query = "SELECT * FROM new_customer WHERE LOWER(meter_no) = LOWER('" + meter + "')";
            ResultSet rs = c.statement.executeQuery(query);

            if (rs.next()) {
                area.setText("Customer Information\n");
                area.append("------------------------------------------------------------\n");
                area.append("Customer Name   : " + rs.getString("name") + "\n");
                area.append("Meter Number    : " + rs.getString("meter_no") + "\n");
                area.append("Address         : " + rs.getString("address") + "\n");
                area.append("City            : " + rs.getString("city") + "\n");
                area.append("State           : " + rs.getString("state") + "\n");
                area.append("Email           : " + rs.getString("email") + "\n");
                area.append("Phone No        : " + rs.getString("phone_no") + "\n");
            } else {
                area.setText("No customer found for meter " + meter);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error fetching customer info:\n" + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new view_information("MTR010");
    }
}
