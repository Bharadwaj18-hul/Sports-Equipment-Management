// ============================================================
// AdminLogin.java
// Handles Admin login with failed attempt tracking and lockout
// ============================================================

import java.sql.*;
import java.util.Scanner;

public class AdminLogin {

    private static final int MAX_ATTEMPTS = 3;  // Lock after 3 failed attempts

    private Connection conn;
    private Scanner    scanner = new Scanner(System.in);

    public AdminLogin() {
        this.conn = DBConnection.getConnection();
    }

    /**
     * Prompts for admin credentials and returns admin_id on success.
     * Returns -1 if login fails or account is locked.
     */
    public int login() {
        Validation.printHeader("ADMIN LOGIN");

        System.out.print("  Admin Username: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("  [!] Username cannot be empty.");
            return -1;
        }

        // Check if account is locked
        if (isLocked(username)) {
            System.out.println("  [!] This admin account is LOCKED after too many failed attempts.");
            System.out.println("      Please contact the database administrator.");
            Validation.pressEnterToContinue();
            return -1;
        }

        // Read password (Java console doesn't natively hide input in all IDEs,
        // but we use Console.readPassword() if available)
        String password = readPassword("  Admin Password: ");

        // Verify credentials
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT admin_id, password, failed_attempts FROM admin WHERE username = ?");
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int    adminId        = rs.getInt("admin_id");
                String storedPassword = rs.getString("password");
                int    failedAttempts = rs.getInt("failed_attempts");

                if (storedPassword.equals(password)) {
                    // ── Successful login ─────────────────────
                    resetFailedAttempts(username);
                    System.out.println("\n  ✔  Welcome, Admin " + username + "! Login successful.");
                    rs.close(); pst.close();
                    return adminId;

                } else {
                    // ── Wrong password ───────────────────────
                    int newFailed = failedAttempts + 1;
                    int remaining = MAX_ATTEMPTS - newFailed;

                    incrementFailedAttempts(username, newFailed);

                    if (newFailed >= MAX_ATTEMPTS) {
                        lockAccount(username);
                        System.out.println("  [!] Too many failed attempts. Admin account is now LOCKED.");
                    } else {
                        System.out.println("  [!] Incorrect password. " + remaining + " attempt(s) remaining.");
                    }
                }
            } else {
                System.out.println("  [!] Admin username not found.");
            }

            rs.close();
            pst.close();

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
        return -1; // Login failed
    }

    /**
     * Reads password, hiding characters if Console is available.
     * Falls back to plain text in IDEs that don't support Console.
     */
    private String readPassword(String prompt) {
        System.out.print(prompt);
        try {
            java.io.Console console = System.console();
            if (console != null) {
                // Hides password in real terminal
                char[] pwdArray = console.readPassword();
                return new String(pwdArray);
            }
        } catch (Exception e) {
            // Fall through to plain scanner
        }
        // In IDE: password will be visible (console not available)
        return scanner.nextLine().trim();
    }

    /**
     * Checks if the admin account is locked.
     */
    private boolean isLocked(String username) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT is_locked FROM admin WHERE username = ?");
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            boolean locked = rs.next() && rs.getBoolean("is_locked");
            rs.close(); pst.close();
            return locked;
        } catch (SQLException e) {
            return false;
        }
    }

    private void incrementFailedAttempts(String username, int newCount) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE admin SET failed_attempts = ? WHERE username = ?");
            pst.setInt(1, newCount);
            pst.setString(2, username);
            pst.executeUpdate();
            pst.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
    }

    private void lockAccount(String username) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE admin SET is_locked = 1 WHERE username = ?");
            pst.setString(1, username);
            pst.executeUpdate();
            pst.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
    }

    private void resetFailedAttempts(String username) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE admin SET failed_attempts = 0, is_locked = 0 WHERE username = ?");
            pst.setString(1, username);
            pst.executeUpdate();
            pst.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
    }
}
