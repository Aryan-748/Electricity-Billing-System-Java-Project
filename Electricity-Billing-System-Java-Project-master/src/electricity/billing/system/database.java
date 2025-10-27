package electricity.billing.system;

import java.sql.*;

public class database {
    Connection connection;
    Statement statement;

    public database() {
        try {
            // 1️⃣ Connect to MySQL (no specific DB yet)
            Connection tempConnection = DriverManager.getConnection("jdbc:mysql://localhost:3306/", "root", "yas212526");
            Statement tempStatement = tempConnection.createStatement();

            // 2️⃣ Create the main database if it doesn't exist
            tempStatement.executeUpdate("CREATE DATABASE IF NOT EXISTS bill_system");

            // 3️⃣ Connect to the project database
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/bill_system", "root", "yas212526");
            statement = connection.createStatement();

            // 4️⃣ Create all required tables

            // Login Table
            String createLoginTable = "CREATE TABLE IF NOT EXISTS login (" +
                    "username VARCHAR(50) PRIMARY KEY," +
                    "password VARCHAR(50)," +
                    "user_type VARCHAR(20)" +
                    ")";

            // New Customer Table
            String createCustomerTable = "CREATE TABLE IF NOT EXISTS new_customer (" +
                    "meter_no VARCHAR(20) PRIMARY KEY," +
                    "name VARCHAR(50)," +
                    "address VARCHAR(100)," +
                    "city VARCHAR(50)," +
                    "state VARCHAR(50)," +
                    "email VARCHAR(100)," +
                    "phone VARCHAR(15)" +
                    ")";

            // Meter Information Table
            String createMeterInfoTable = "CREATE TABLE IF NOT EXISTS meter_info (" +
                    "meter_no VARCHAR(20) PRIMARY KEY," +
                    "meter_location VARCHAR(50)," +
                    "meter_type VARCHAR(50)," +
                    "phase_code VARCHAR(50)," +
                    "bill_type VARCHAR(50)," +
                    "days INT" +
                    ")";

            // Tax Table
            String createTaxTable = "CREATE TABLE IF NOT EXISTS tax (" +
                    "cost_per_unit DECIMAL(10,2)," +
                    "meter_rent DECIMAL(10,2)," +
                    "service_charge DECIMAL(10,2)," +
                    "service_tax DECIMAL(10,2)," +
                    "swacch_bharat_cess DECIMAL(10,2)," +
                    "fixed_tax DECIMAL(10,2)" +
                    ")";

            // Bill Table
            String createBillTable = "CREATE TABLE IF NOT EXISTS bill (" +
                    "meter_no VARCHAR(20)," +
                    "month VARCHAR(30)," +
                    "units INT," +
                    "total_bill DECIMAL(10,2)," +
                    "status VARCHAR(20)," +
                    "FOREIGN KEY (meter_no) REFERENCES new_customer(meter_no)" +
                    ")";

            // Signup Table (if used separately)
            String createSignupTable = "CREATE TABLE IF NOT EXISTS signup (" +
                    "username VARCHAR(50)," +
                    "name VARCHAR(50)," +
                    "password VARCHAR(50)," +
                    "user_type VARCHAR(20)," +
                    "meter_no VARCHAR(20)" +
                    ")";

            // Execute all create statements
            statement.executeUpdate(createLoginTable);
            statement.executeUpdate(createCustomerTable);
            statement.executeUpdate(createMeterInfoTable);
            statement.executeUpdate(createTaxTable);
            statement.executeUpdate(createBillTable);
            statement.executeUpdate(createSignupTable);

            // 5️⃣ Optional: Insert default tax values if not already added
            String checkTax = "SELECT COUNT(*) FROM tax";
            ResultSet rs = statement.executeQuery(checkTax);
            if (rs.next() && rs.getInt(1) == 0) {
                String insertTax = "INSERT INTO tax VALUES (9.0, 46.0, 22.0, 57.0, 6.0, 18.0)";
                statement.executeUpdate(insertTax);
                System.out.println("✅ Default tax values inserted!");
            }

            System.out.println("✅ All tables are ready!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

