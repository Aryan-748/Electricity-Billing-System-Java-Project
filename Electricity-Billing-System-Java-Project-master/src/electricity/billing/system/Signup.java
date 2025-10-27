package electricity.billing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.ResultSet;

public class Signup extends JFrame implements ActionListener {
    Choice loginASCho;
    TextField meterText, employerText, userNameText, nameText, passwordText;
    JButton create, back;

    public Signup() {
        super("Signup Page");
        getContentPane().setBackground(new Color(168, 203, 255));

        JLabel createAs = new JLabel("Create Account As");
        createAs.setBounds(30, 50, 125, 20);
        add(createAs);

        loginASCho = new Choice();
        loginASCho.add("Admin");
        loginASCho.add("Customer");
        loginASCho.setBounds(170, 50, 120, 20);
        add(loginASCho);

        // Meter Number Label & Field
        JLabel meterNo = new JLabel("Meter Number");
        meterNo.setBounds(30, 100, 125, 20);
        meterNo.setVisible(false);
        add(meterNo);

        meterText = new TextField();
        meterText.setBounds(170, 100, 125, 20);
        meterText.setVisible(false);
        add(meterText);

        // Employer Label & Field
        JLabel employer = new JLabel("Employer ID");
        employer.setBounds(30, 100, 125, 20);
        add(employer);

        employerText = new TextField();
        employerText.setBounds(170, 100, 125, 20);
        add(employerText);

        // Username
        JLabel userName = new JLabel("Username");
        userName.setBounds(30, 140, 125, 20);
        add(userName);

        userNameText = new TextField();
        userNameText.setBounds(170, 140, 125, 20);
        add(userNameText);

        // Name
        JLabel name = new JLabel("Name");
        name.setBounds(30, 180, 125, 20);
        add(name);

        nameText = new TextField();
        nameText.setBounds(170, 180, 125, 20);
        add(nameText);

        // Password
        JLabel password = new JLabel("Password");
        password.setBounds(30, 220, 125, 20);
        add(password);

        passwordText = new TextField();
        passwordText.setBounds(170, 220, 125, 20);
        add(passwordText);

        // Buttons
        create = new JButton("Create");
        create.setBackground(new Color(66, 127, 219));
        create.setForeground(Color.BLACK);
        create.setBounds(50, 285, 100, 25);
        create.addActionListener(this);
        add(create);

        back = new JButton("Back");
        back.setBackground(new Color(66, 127, 219));
        back.setForeground(Color.BLACK);
        back.setBounds(180, 285, 100, 25);
        back.addActionListener(this);
        add(back);

        // Image
        ImageIcon boyIcon = new ImageIcon(ClassLoader.getSystemResource("icon/boy.png"));
        Image boyImg = boyIcon.getImage().getScaledInstance(250, 250, Image.SCALE_DEFAULT);
        JLabel boyLabel = new JLabel(new ImageIcon(boyImg));
        boyLabel.setBounds(320, 30, 250, 250);
        add(boyLabel);

        // Choice listener for Customer/Admin toggle
        loginASCho.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                String user = loginASCho.getSelectedItem();
                if (user.equals("Customer")) {
                    employer.setVisible(false);
                    employerText.setVisible(false);
                    meterNo.setVisible(true);
                    meterText.setVisible(true);
                    nameText.setEditable(true); // will be auto-filled
                } else {
                    employer.setVisible(true);
                    employerText.setVisible(true);
                    meterNo.setVisible(false);
                    meterText.setVisible(false);
                    nameText.setEditable(true);
                }
            }
        });

        // Auto-fill customer name if meter exists
        meterText.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) { }

            @Override
            public void focusLost(FocusEvent e) {
                try {
                    database c = new database();
                    ResultSet rs = c.statement.executeQuery(
                            "SELECT * FROM Signup WHERE meter_no='" + meterText.getText() + "'");
                    if (rs.next()) {
                        nameText.setText(rs.getString("name"));
                    } else {
                        nameText.setText(""); // new customer
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        setSize(600, 380);
        setLocation(500, 200);
        setLayout(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == create) {
            String sloginAs = loginASCho.getSelectedItem();
            String susername = userNameText.getText();
            String sname = nameText.getText();
            String spassword = passwordText.getText();
            String smeter = meterText.getText();

            if (susername.isEmpty() || spassword.isEmpty() || sname.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill all fields!");
                return;
            }

            try {
                database c = new database();

                if (sloginAs.equals("Admin")) {
                    // Insert admin into Signup table
                    String query = "INSERT INTO Signup (meter_no, username, name, password, usertype) " +
                            "VALUES ('" + smeter + "','" + susername + "','" + sname + "','" + spassword + "','" + sloginAs + "')";
                    c.statement.executeUpdate(query);

                    // Insert into login table
                    String loginQuery = "INSERT INTO login (username, password, usertype) " +
                            "VALUES ('" + susername + "','" + spassword + "','" + sloginAs + "')";
                    c.statement.executeUpdate(loginQuery);
                } else { // Customer
                    // Check if meter exists
                    ResultSet rs = c.statement.executeQuery(
                            "SELECT * FROM Signup WHERE meter_no='" + smeter + "'");
                    if (rs.next()) {
                        // Update existing customer
                        String query = "UPDATE Signup SET username='" + susername + "', password='" + spassword +
                                "', usertype='" + sloginAs + "' WHERE meter_no='" + smeter + "'";
                        c.statement.executeUpdate(query);
                    } else {
                        // Insert new customer
                        String query = "INSERT INTO Signup (meter_no, username, name, password, usertype) " +
                                "VALUES ('" + smeter + "','" + susername + "','" + sname + "','" + spassword + "','" + sloginAs + "')";
                        c.statement.executeUpdate(query);
                    }

                    // Insert into login table
                    String loginQuery = "INSERT INTO login (username, password, usertype) " +
                            "VALUES ('" + susername + "','" + spassword + "','" + sloginAs + "')";
                    c.statement.executeUpdate(loginQuery);
                }

                JOptionPane.showMessageDialog(null, "Account Created Successfully!");
                setVisible(false);
                new Login();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error creating account. Check database connection.");
            }

        } else if (e.getSource() == back) {
            setVisible(false);
            new Login();
        }
    }

    public static void main(String[] args) {
        new Signup();
    }
}
