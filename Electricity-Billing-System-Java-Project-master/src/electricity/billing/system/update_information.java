package electricity.billing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class update_information extends JFrame implements ActionListener {

    JTextField nameText, addressText, cityText, stateText, emailText, phoneText;
    JButton update, cancel;
    String meter;  // Original meter number

    public update_information(String meter) {
        this.meter = meter;

        setSize(700, 500);
        setLocation(400, 100);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);
        setTitle("Update Customer Information");

        JLabel heading = new JLabel("Update Customer Info");
        heading.setBounds(50, 20, 300, 25);
        heading.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(heading);

        // Labels and text fields
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 70, 100, 20);
        add(nameLabel);
        nameText = new JTextField();
        nameText.setBounds(150, 70, 200, 25);
        add(nameText);

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setBounds(50, 110, 100, 20);
        add(addressLabel);
        addressText = new JTextField();
        addressText.setBounds(150, 110, 200, 25);
        add(addressText);

        JLabel cityLabel = new JLabel("City:");
        cityLabel.setBounds(50, 150, 100, 20);
        add(cityLabel);
        cityText = new JTextField();
        cityText.setBounds(150, 150, 200, 25);
        add(cityText);

        JLabel stateLabel = new JLabel("State:");
        stateLabel.setBounds(50, 190, 100, 20);
        add(stateLabel);
        stateText = new JTextField();
        stateText.setBounds(150, 190, 200, 25);
        add(stateText);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 230, 100, 20);
        add(emailLabel);
        emailText = new JTextField();
        emailText.setBounds(150, 230, 200, 25);
        add(emailText);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(50, 270, 100, 20);
        add(phoneLabel);
        phoneText = new JTextField();
        phoneText.setBounds(150, 270, 200, 25);
        add(phoneText);

        // Buttons
        update = new JButton("Update");
        update.setBounds(150, 320, 100, 25);
        update.setBackground(Color.BLUE);
        update.setForeground(Color.WHITE);
        update.addActionListener(this);
        add(update);

        cancel = new JButton("Cancel");
        cancel.setBounds(270, 320, 100, 25);
        cancel.setBackground(Color.RED);
        cancel.setForeground(Color.WHITE);
        cancel.addActionListener(e -> setVisible(false));
        add(cancel);

        // Load current customer info
        loadCustomerInfo();

        setVisible(true);
    }

    private void loadCustomerInfo() {
        try {
            database c = new database();
            String query = "SELECT * FROM new_customer WHERE LOWER(meter_no) = LOWER('" + meter + "')";
            ResultSet rs = c.statement.executeQuery(query);

            if (rs.next()) {
                nameText.setText(rs.getString("name"));
                addressText.setText(rs.getString("address"));
                cityText.setText(rs.getString("city"));
                stateText.setText(rs.getString("state"));
                emailText.setText(rs.getString("email"));
                phoneText.setText(rs.getString("phone_no"));
            } else {
                JOptionPane.showMessageDialog(null, "No customer found for meter " + meter);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading customer info:\n" + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == update) {
            try {
                database c = new database();
                String updateQuery = "UPDATE new_customer SET " +
                        "name='" + nameText.getText() + "', " +
                        "address='" + addressText.getText() + "', " +
                        "city='" + cityText.getText() + "', " +
                        "state='" + stateText.getText() + "', " +
                        "email='" + emailText.getText() + "', " +
                        "phone_no='" + phoneText.getText() + "' " +
                        "WHERE LOWER(meter_no) = LOWER('" + meter + "')";
                int result = c.statement.executeUpdate(updateQuery);
                if (result > 0) {
                    JOptionPane.showMessageDialog(null, "Customer information updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(null, "Update failed. Meter number not found.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error updating customer info:\n" + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new update_information("MTR010");
    }
}
