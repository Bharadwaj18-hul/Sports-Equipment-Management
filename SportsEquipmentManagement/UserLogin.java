// ============================================================
// UserLogin.java
// Handles User login with failed attempt tracking and lockout
// ============================================================

import java.sql.*;
import java.util.Scanner;

public class UserLogin {

    private static final int MAX_ATTEMPTS = 3;

    private Connection conn;
    private Scanner    scanner = new Scanner(System.in);

    public UserLogin() {
        this.conn = DBConnection.getConnection();
    }

    /**
     * Prompts for user credentials (email + password).
     * Returns the user_id on success, or -1 on failure.
     */
    public int login() {
        Validation.printHeader("USER LOGIN");

        System.out.print("  Email   : ");
        String email = scanner.nextLine().trim();

        if (!Validation.isValidEmail(email)) {
            System.out.println("  [!] Invalid email format.");
            Validation.pressEnterToContinue();
            return -1;
        }

        // Check if this account is locked
        if (isAccountLocked(email)) {
            System.out.println("  [!] Your account has been LOCKED after too many failed login attempts.");
            System.out.println("      Please contact the administrator.");
            Validation.pressEnterToContinue();
            return -1;
        }

        System.out.print("  Password: ");
        String password = scanner.nextLine().trim();

        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT user_id, name, password, failed_attempts FROM users WHERE email = ?");
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int    userId         = rs.getInt("user_id");
                String userName       = rs.getString("name");
                String storedPassword = rs.getString("password");
                int    failedAttempts = rs.getInt("failed_attempts");

                if (storedPassword.equals(password)) {
                    // ── Login success ────────────────────────
                    resetFailedAttempts(userId);
                    System.out.println("\n  ✔  Welcome, " + userName + "! Login successful.");
                    rs.close(); pst.close();
                    return userId;

                } else {
                    // ── Wrong password ───────────────────────
                    int newFailed = failedAttempts + 1;
                    int remaining = MAX_ATTEMPTS - newFailed;

                    incrementFailedAttempts(userId, newFailed);

                    if (newFailed >= MAX_ATTEMPTS) {
                        lockAccount(userId);
                        System.out.println("  [!] Too many failed attempts. Your account is now LOCKED.");
                        System.out.println("      Contact the administrator to unlock.");
                    } else {
                        System.out.println("  [!] Incorrect password. " + remaining + " attempt(s) remaining.");
                    }
                }
            } else {
                System.out.println("  [!] No account found with this email address.");
            }

            rs.close();
            pst.close();

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
        return -1; // Login failed
    }

    // ── Helper Methods ──────────────────────────────────────

    private boolean isAccountLocked(String email) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT is_locked FROM users WHERE email = ?");
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            boolean locked = rs.next() && rs.getBoolean("is_locked");
            rs.close(); pst.close();
            return locked;
        } catch (SQLException e) {
            return false;
        }
    }

    private void incrementFailedAttempts(int userId, int newCount) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE users SET failed_attempts = ? WHERE user_id = ?");
            pst.setInt(1, newCount);
            pst.setInt(2, userId);
            pst.executeUpdate();
            pst.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
    }

    private void lockAccount(int userId) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE users SET is_locked = 1 WHERE user_id = ?");
            pst.setInt(1, userId);
            pst.executeUpdate();
            pst.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
    }

    private void resetFailedAttempts(int userId) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE users SET failed_attempts = 0, is_locked = 0 WHERE user_id = ?");
            pst.setInt(1, userId);
            pst.executeUpdate();
            pst.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
    }
}
