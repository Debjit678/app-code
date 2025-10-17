package pharmacy; // Changed package name to reflect the new system

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PharmacyManagementSystem {
    // Static connection variable to be used across all methods
    static Connection conn; 

    public static void main(String[] args) {
        // Ensure GUI operations run on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new PharmacyManagementSystem().landingPage());
    }

    // Constructor to initialize database connection and table
    PharmacyManagementSystem() {
        try {
            // Your original database credentials and base URL
            String baseUrl = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
            // New database name for the Pharmacy System
            String dbName = "Pharmacy_DB_RA2411026010509"; 
            String dbUrl = "jdbc:mysql://localhost:3306/" + dbName + "?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String pass = "We!come123";

            // 1. Load driver and create the DB if it doesn't exist
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection tmpConn = DriverManager.getConnection(baseUrl, user, pass);
            Statement stmt = tmpConn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
            stmt.close();
            tmpConn.close();

            // 2. Connect to the new DB
            conn = DriverManager.getConnection(dbUrl, user, pass);
            stmt = conn.createStatement();
            
            // 3. Create the new Medicines table
            String createTable = "CREATE TABLE IF NOT EXISTS Medicines (" +
                    "med_id INT PRIMARY KEY, " +
                    "name VARCHAR(50), " +
                    "stock INT, " +
                    "price DECIMAL(10,2))";
            stmt.executeUpdate(createTable);
            stmt.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database Connection Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // --- GUI Methods ---

    void landingPage() {
        JFrame f = new JFrame("Pharmacy Management System");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(450, 400); // Increased size for better look
        f.setLayout(new BorderLayout());

        JLabel title = new JLabel("Pharmacy Management System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18)); // Adjusted font size
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        f.add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 80, 10, 80)); // Center buttons better

        String[] options = {"Insert Medicine", "Update Medicine", "Delete Medicine", "View Medicines", "Exit"};

        for (String opt : options) {
            JButton btn = new JButton(opt);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(300, 40)); 
            btn.setFont(new Font("Arial", Font.PLAIN, 14));
            buttonPanel.add(btn);
            buttonPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Spacing

            // Action listeners updated for Medicine functionalities
            switch (opt) {
                case "Insert Medicine" -> btn.addActionListener(e -> insertPage());
                case "Update Medicine" -> btn.addActionListener(e -> updatePage());
                case "Delete Medicine" -> btn.addActionListener(e -> deletePage());
                case "View Medicines" -> btn.addActionListener(e -> viewPage());
                case "Exit" -> btn.addActionListener(e -> {
                    try {
                        if (conn != null) conn.close(); // Close connection gracefully
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                    System.exit(0);
                });
            }
        }

        f.add(buttonPanel, BorderLayout.CENTER);
        f.setLocationRelativeTo(null); // Center frame on screen
        f.setVisible(true);
    }

    // --- Insert Medicine Page ---
    void insertPage() {
        JFrame f = new JFrame("Insert Medicine");
        f.setSize(380, 280); // Adjusted size
        f.setLayout(new GridLayout(5, 2, 10, 10)); // Added horizontal and vertical gap

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField stock = new JTextField();
        JTextField price = new JTextField();

        f.add(new JLabel("Medicine ID:")); f.add(id);
        f.add(new JLabel("Name:")); f.add(name);
        f.add(new JLabel("Stock Quantity:")); f.add(stock);
        f.add(new JLabel("Price (Decimal):")); f.add(price);

        JButton save = new JButton("Insert");
        save.addActionListener(e -> {
            try {
                // SQL for inserting into Medicines table
                PreparedStatement ps = conn.prepareStatement("INSERT INTO Medicines (med_id, name, stock, price) VALUES (?, ?, ?, ?)");
                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.setString(2, name.getText());
                ps.setInt(3, Integer.parseInt(stock.getText()));
                ps.setDouble(4, Double.parseDouble(price.getText())); // Use setDouble for DECIMAL
                ps.executeUpdate();
                JOptionPane.showMessageDialog(f, "Medicine Inserted Successfully! ");
                f.dispose(); // Close insert window after success
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(f, "Invalid input for ID, Stock, or Price. Please enter numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(f, "Medicine ID already exists. Use a unique ID.", "SQL Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(f, "Error inserting record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace(); 
            }
        });

        f.add(new JLabel()); f.add(save);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    // --- Update Medicine Page ---
    void updatePage() {
        JFrame f = new JFrame("Update Medicine");
        f.setSize(400, 300); // Adjusted size
        f.setLayout(new GridLayout(5, 2, 10, 10));

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField stock = new JTextField();
        JTextField price = new JTextField();

        f.add(new JLabel("Medicine ID (to update):")); f.add(id);
        f.add(new JLabel("New Name:")); f.add(name);
        f.add(new JLabel("New Stock Quantity:")); f.add(stock);
        f.add(new JLabel("New Price (Decimal):")); f.add(price);

        JButton update = new JButton("Update");
        update.addActionListener(e -> {
            try {
                // SQL for updating Medicines table
                String sql = "UPDATE Medicines SET name=?, stock=?, price=? WHERE med_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                
                // Set parameters
                ps.setString(1, name.getText());
                ps.setInt(2, Integer.parseInt(stock.getText()));
                ps.setDouble(3, Double.parseDouble(price.getText()));
                ps.setInt(4, Integer.parseInt(id.getText()));
                
                int r = ps.executeUpdate();
                if(r > 0) {
                    JOptionPane.showMessageDialog(f, "Medicine Updated Successfully! ");
                    f.dispose();
                } else {
                    JOptionPane.showMessageDialog(f, "No medicine found with that ID.", "Update Failed", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(f, "Invalid input for ID, Stock, or Price. Please enter numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(f, "Error updating record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace(); 
            }
        });

        f.add(new JLabel()); f.add(update);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    // --- Delete Medicine Page ---
    void deletePage() {
        JFrame f = new JFrame("Delete Medicine");
        f.setSize(350, 150);
        f.setLayout(new GridLayout(2, 2, 10, 10));

        JTextField id = new JTextField();
        f.add(new JLabel("Medicine ID:")); f.add(id);

        JButton delete = new JButton("Delete");
        delete.addActionListener(e -> {
            try {
                // SQL for deleting from Medicines table
                PreparedStatement ps = conn.prepareStatement("DELETE FROM Medicines WHERE med_id=?");
                ps.setInt(1, Integer.parseInt(id.getText()));
                
                int r = ps.executeUpdate();
                if(r > 0) {
                    JOptionPane.showMessageDialog(f, "Medicine Deleted Successfully! ");
                    f.dispose();
                } else {
                    JOptionPane.showMessageDialog(f, "No medicine found with that ID.", "Delete Failed", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(f, "Invalid input for ID. Please enter a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(f, "Error deleting record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace(); 
            }
        });

        f.add(new JLabel()); f.add(delete);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    // --- View Medicines Page ---
    void viewPage() {
        JFrame f = new JFrame("View Medicines");
        f.setSize(600, 400); // Wider size for better table display

        String[] cols = {"Medicine ID", "Name", "Stock", "Price"};
        String[][] data = new String[0][];
        
        try {
            Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = stmt.executeQuery("SELECT * FROM Medicines ORDER BY med_id");
            
            // Determine number of rows
            rs.last();
            int rows = rs.getRow();
            rs.beforeFirst();
            
            data = new String[rows][4];
            int i = 0;
            // Populate data array
            while (rs.next()) {
                data[i][0] = String.valueOf(rs.getInt("med_id")); // Using column names for clarity
                data[i][1] = rs.getString("name");
                data[i][2] = String.valueOf(rs.getInt("stock"));
                data[i][3] = String.format("%.2f", rs.getDouble("price")); // Format price to two decimal places
                i++;
            }
        } catch (Exception e) { 
            JOptionPane.showMessageDialog(f, "Error viewing records: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace(); 
        }

        JTable table = new JTable(data, cols);
        table.setEnabled(false); // Make table read-only
        JScrollPane scrollPane = new JScrollPane(table);
        f.add(scrollPane, BorderLayout.CENTER);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}