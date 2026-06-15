// ============================================================
// UserDAO.java
// Data Access Object for all User database operations
// ============================================================

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserDAO {

    private Connection conn;
    private Scanner    scanner = new Scanner(System.in);

    public UserDAO() {
        this.conn = DBConnection.getConnection();
    }

    // ── ADD User ────────────────────────────────────────────

    /**
     * Adds a new user after validating all fields.
     */
    public void addUser() {
        Validation.printHeader("ADD NEW USER");

        try {
            // Name – letters and spaces only
            String name;
            while (true) {
                System.out.print("  Full Name       : ");
                name = scanner.nextLine().trim();
                if (!Validation.isValidName(name)) {
                    System.out.println("  [!] Name must contain letters and spaces only.");
                } else break;
            }

            // Phone – exactly 10 digits, must be unique
            String phone;
            while (true) {
                System.out.print("  Phone (10 digits): ");
                phone = scanner.nextLine().trim();
                if (!Validation.isValidPhone(phone)) {
                    System.out.println("  [!] Phone must be exactly 10 digits.");
                } else if (phoneExists(phone)) {
                    System.out.println("  [!] This phone number is already registered.");
                } else break;
            }

            // Email – valid format, must be unique
            String email;
            while (true) {
                System.out.print("  Email           : ");
                email = scanner.nextLine().trim();
                if (!Validation.isValidEmail(email)) {
                    System.out.println("  [!] Invalid email format. Example: user@college.edu");
                } else if (emailExists(email)) {
                    System.out.println("  [!] This email is already registered.");
                } else break;
            }

            // Department
            String department = Validation.readNonEmptyString("  Department      : ");

            // Password – minimum 8 characters
            String password;
            while (true) {
                System.out.print("  Password (min 8 chars): ");
                password = scanner.nextLine().trim();
                if (!Validation.isValidPassword(password)) {
                    System.out.println("  [!] Password must be at least 8 characters.");
                } else break;
            }

            // Insert user into DB
            String sql = "INSERT INTO users (name, phone, email, department, password) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, email);
            pst.setString(4, department);
            pst.setString(5, password);

            int rows = pst.executeUpdate();
            pst.close();

            if (rows > 0) {
                System.out.println("\n  ✔  User '" + name + "' added successfully!");
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── DELETE User ─────────────────────────────────────────

    public void deleteUser() {
        Validation.printHeader("DELETE USER");

        int userId = Validation.readInteger("  Enter User ID to delete: ");

        User user = getUserById(userId);
        if (user == null) {
            System.out.println("  [!] User not found.");
            Validation.pressEnterToContinue();
            return;
        }

        System.out.println("  User: " + user);

        if (!Validation.confirm("\n  Are you sure you want to delete this user?")) {
            System.out.println("  Deletion cancelled.");
            Validation.pressEnterToContinue();
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM users WHERE user_id = ?");
            pst.setInt(1, userId);
            int rows = pst.executeUpdate();
            pst.close();

            if (rows > 0) {
                System.out.println("  ✔  User deleted successfully.");
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── UPDATE User ─────────────────────────────────────────

    public void updateUser() {
        Validation.printHeader("UPDATE USER");

        int userId = Validation.readInteger("  Enter User ID to update: ");
        User user  = getUserById(userId);

        if (user == null) {
            System.out.println("  [!] User not found.");
            Validation.pressEnterToContinue();
            return;
        }

        System.out.println("  Current: " + user);
        System.out.println("\n  1. Name");
        System.out.println("  2. Phone");
        System.out.println("  3. Email");
        System.out.println("  4. Department");
        System.out.println("  5. Cancel");

        int choice = Validation.readInteger("  Choice: ");

        try {
            switch (choice) {
                case 1:
                    String name;
                    while (true) {
                        System.out.print("  New Name: ");
                        name = scanner.nextLine().trim();
                        if (Validation.isValidName(name)) break;
                        System.out.println("  [!] Letters and spaces only.");
                    }
                    updateField(userId, "name", name);
                    break;

                case 2:
                    String phone;
                    while (true) {
                        System.out.print("  New Phone: ");
                        phone = scanner.nextLine().trim();
                        if (!Validation.isValidPhone(phone)) { System.out.println("  [!] 10 digits required."); continue; }
                        if (phoneExists(phone)) { System.out.println("  [!] Phone already in use."); continue; }
                        break;
                    }
                    updateField(userId, "phone", phone);
                    break;

                case 3:
                    String email;
                    while (true) {
                        System.out.print("  New Email: ");
                        email = scanner.nextLine().trim();
                        if (!Validation.isValidEmail(email)) { System.out.println("  [!] Invalid email format."); continue; }
                        if (emailExists(email))              { System.out.println("  [!] Email already in use."); continue; }
                        break;
                    }
                    updateField(userId, "email", email);
                    break;

                case 4:
                    String dept = Validation.readNonEmptyString("  New Department: ");
                    updateField(userId, "department", dept);
                    break;

                case 5:
                    System.out.println("  Update cancelled.");
                    break;

                default:
                    System.out.println("  [!] Invalid choice.");
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── VIEW All Users ──────────────────────────────────────

    public void viewAllUsers() {
        Validation.printHeader("ALL REGISTERED USERS");
        List<User> users = getAllUsers();
        displayUserTable(users);
        Validation.pressEnterToContinue();
    }

    // ── Change Password (for User self-service) ─────────────

    public void changePassword(int userId) {
        Validation.printHeader("CHANGE PASSWORD");

        System.out.print("  Current Password : ");
        String currentPwd = scanner.nextLine().trim();

        User user = getUserById(userId);
        if (user == null || !user.getPassword().equals(currentPwd)) {
            System.out.println("  [!] Incorrect current password.");
            Validation.pressEnterToContinue();
            return;
        }

        String newPwd;
        while (true) {
            System.out.print("  New Password (min 8 chars): ");
            newPwd = scanner.nextLine().trim();
            if (Validation.isValidPassword(newPwd)) break;
            System.out.println("  [!] Password must be at least 8 characters.");
        }

        System.out.print("  Confirm New Password: ");
        String confirmPwd = scanner.nextLine().trim();
        if (!newPwd.equals(confirmPwd)) {
            System.out.println("  [!] Passwords do not match.");
            Validation.pressEnterToContinue();
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE users SET password = ? WHERE user_id = ?");
            pst.setString(1, newPwd);
            pst.setInt(2, userId);
            pst.executeUpdate();
            pst.close();
            System.out.println("  ✔  Password changed successfully!");

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── Helper Methods ──────────────────────────────────────

    public User getUserById(int id) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM users WHERE user_id = ?");
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            User user = null;
            if (rs.next()) {
                user = mapRow(rs);
            }
            rs.close();
            pst.close();
            return user;
        } catch (SQLException e) {
            return null;
        }
    }

    public User getUserByUsername(String email) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM users WHERE email = ?");
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            User user = null;
            if (rs.next()) {
                user = mapRow(rs);
            }
            rs.close();
            pst.close();
            return user;
        } catch (SQLException e) {
            return null;
        }
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY user_id");
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
        return list;
    }

    public boolean phoneExists(String phone) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT user_id FROM users WHERE phone = ?");
            pst.setString(1, phone);
            ResultSet rs = pst.executeQuery();
            boolean exists = rs.next();
            rs.close(); pst.close();
            return exists;
        } catch (SQLException e) { return false; }
    }

    public boolean emailExists(String email) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT user_id FROM users WHERE email = ?");
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            boolean exists = rs.next();
            rs.close(); pst.close();
            return exists;
        } catch (SQLException e) { return false; }
    }

    private void updateField(int userId, String field, String value) throws SQLException {
        PreparedStatement pst = conn.prepareStatement(
            "UPDATE users SET " + field + " = ? WHERE user_id = ?");
        pst.setString(1, value);
        pst.setInt(2, userId);
        pst.executeUpdate();
        pst.close();
        System.out.println("  ✔  " + field + " updated successfully.");
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setPhone(rs.getString("phone"));
        user.setEmail(rs.getString("email"));
        user.setDepartment(rs.getString("department"));
        user.setPassword(rs.getString("password"));
        user.setLocked(rs.getBoolean("is_locked"));
        user.setFailedAttempts(rs.getInt("failed_attempts"));
        return user;
    }

    public void displayUserTable(List<User> users) {
        if (users.isEmpty()) {
            System.out.println("  No users found.");
            return;
        }

        String fmt = "│ %4s │ %-20s │ %-10s │ %-25s │ %-18s │%n";
        System.out.println("┌──────┬─────────────────────┬────────────┬──────────────────────────┬───────────────────┐");
        System.out.printf(fmt, "ID", "Name", "Phone", "Email", "Department");
        System.out.println("├──────┼─────────────────────┼────────────┼──────────────────────────┼───────────────────┤");
        for (User u : users) {
            System.out.printf(fmt,
                u.getUserId(), u.getName(), u.getPhone(), u.getEmail(), u.getDepartment());
        }
        System.out.println("└──────┴─────────────────────┴────────────┴──────────────────────────┴───────────────────┘");
        System.out.println("  Total users: " + users.size());
    }
}
