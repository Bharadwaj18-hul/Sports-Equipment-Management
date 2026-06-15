// ============================================================
// DBConnection.java
// Manages MySQL database connection using Singleton pattern
// ============================================================

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // ── Database configuration ──────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/sports_equipment_db";
    private static final String USER     = "root";       // Change to your MySQL username
    private static final String PASSWORD = "root";           // Change to your MySQL password
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";

    // Single shared connection (Singleton)
    private static Connection connection = null;

    // Private constructor – prevents instantiation
    private DBConnection() {}

    /**
     * Returns a shared database connection.
     * Creates a new one if it doesn't exist or was closed.
     */
    public static Connection getConnection() {
        try {
            // Load MySQL JDBC driver
            Class.forName(DRIVER);

            // Create connection if not yet open
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connected to MySQL database successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] MySQL JDBC Driver not found: " + e.getMessage());
            System.out.println("        Make sure mysql-connector-java.jar is in your classpath.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Cannot connect to database: " + e.getMessage());
            System.out.println("        Check your URL, username, and password in DBConnection.java");
        }
        return connection;
    }

    /**
     * Closes the database connection cleanly.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Database connection closed.");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Error closing connection: " + e.getMessage());
        }
    }
}
