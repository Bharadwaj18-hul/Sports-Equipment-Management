// ============================================================
// IssueDAO.java
// Data Access Object for Equipment Issue & Return operations
// ============================================================

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class IssueDAO {

    // Maximum number of items a user can have issued at once
    private static final int MAX_ISSUE_LIMIT = 3;

    private Connection conn;
    private Scanner    scanner = new Scanner(System.in);

    public IssueDAO() {
        this.conn = DBConnection.getConnection();
    }

    // ── ISSUE Equipment ─────────────────────────────────────

    /**
     * Allows a user to request issuance of a piece of equipment.
     * Validates availability, duplicates, and issue limit.
     */
    public void issueEquipment(int userId) {
        Validation.printHeader("REQUEST EQUIPMENT ISSUE");

        EquipmentDAO equipmentDAO = new EquipmentDAO();
        UserDAO      userDAO      = new UserDAO();

        // Verify user
        User user = userDAO.getUserById(userId);
        if (user == null) {
            System.out.println("  [!] User not found.");
            Validation.pressEnterToContinue();
            return;
        }

        System.out.println("  Hello, " + user.getName() + " | Current issues: " +
            countActiveIssues(userId) + "/" + MAX_ISSUE_LIMIT);

        // Check issue limit
        if (countActiveIssues(userId) >= MAX_ISSUE_LIMIT) {
            System.out.println("  [!] You have reached the maximum issue limit of " + MAX_ISSUE_LIMIT + " items.");
            System.out.println("      Please return an item before issuing another.");
            Validation.pressEnterToContinue();
            return;
        }

        // Show available equipment
        System.out.println("\n  --- Available Equipment ---");
        List<Equipment> available = getAvailableEquipment();
        equipmentDAO.displayEquipmentTable(available);

        // Get equipment ID
        System.out.print("\n  Enter Equipment ID to issue: ");
        String equipmentId = scanner.nextLine().trim().toUpperCase();

        // Validate equipment exists
        Equipment equipment = equipmentDAO.getEquipmentById(equipmentId);
        if (equipment == null) {
            System.out.println("  [!] Equipment ID not found.");
            Validation.pressEnterToContinue();
            return;
        }

        // Check availability
        if (equipment.getAvailableQuantity() <= 0) {
            System.out.println("  [!] Equipment '" + equipment.getEquipmentName() + "' is currently not available.");
            Validation.pressEnterToContinue();
            return;
        }

        // Check if user already has this equipment issued
        if (hasActiveIssue(userId, equipmentId)) {
            System.out.println("  [!] You already have '" + equipment.getEquipmentName() + "' issued.");
            System.out.println("      You cannot issue the same equipment twice.");
            Validation.pressEnterToContinue();
            return;
        }

        // Get expected return date
        System.out.println("  Issue Date: " + LocalDate.now());
        String expectedReturn = Validation.readFutureDate("  Expected Return Date (yyyy-MM-dd): ");

        // Confirm
        System.out.println("\n  Equipment : " + equipment.getEquipmentName());
        System.out.println("  Issue Date: " + LocalDate.now());
        System.out.println("  Return By : " + expectedReturn);

        if (!Validation.confirm("\n  Confirm issue?")) {
            System.out.println("  Issue cancelled.");
            Validation.pressEnterToContinue();
            return;
        }

        // Insert issue record + decrement available quantity
        try {
            conn.setAutoCommit(false); // Begin transaction

            // Insert issue record
            PreparedStatement pst1 = conn.prepareStatement(
                "INSERT INTO issue_records (user_id, equipment_id, issue_date, expected_return_date, status) " +
                "VALUES (?, ?, ?, ?, 'ISSUED')");
            pst1.setInt(1, userId);
            pst1.setString(2, equipmentId);
            pst1.setString(3, LocalDate.now().toString());
            pst1.setString(4, expectedReturn);
            pst1.executeUpdate();
            pst1.close();

            // Decrement available quantity
            PreparedStatement pst2 = conn.prepareStatement(
                "UPDATE equipment SET available_quantity = available_quantity - 1 WHERE equipment_id = ?");
            pst2.setString(1, equipmentId);
            pst2.executeUpdate();
            pst2.close();

            conn.commit(); // Commit transaction
            conn.setAutoCommit(true);

            System.out.println("\n  ✔  Equipment issued successfully!");
            System.out.println("  Return by: " + expectedReturn + " to avoid fine.");

        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── RETURN Equipment ────────────────────────────────────

    /**
     * Processes return of equipment by a user.
     * Calculates fine if overdue.
     */
    public void returnEquipment(int userId) {
        Validation.printHeader("RETURN EQUIPMENT");

        // Show user's currently issued items
        List<IssueRecord> myIssues = getActiveIssuesByUser(userId);
        if (myIssues.isEmpty()) {
            System.out.println("  You have no equipment currently issued.");
            Validation.pressEnterToContinue();
            return;
        }

        System.out.println("  Your currently issued equipment:");
        displayIssueTable(myIssues);

        int issueId = Validation.readInteger("\n  Enter Issue ID to return: ");

        // Find the issue record
        IssueRecord record = getIssueById(issueId);
        if (record == null || record.getUserId() != userId) {
            System.out.println("  [!] Issue record not found or does not belong to you.");
            Validation.pressEnterToContinue();
            return;
        }

        if (!"ISSUED".equals(record.getStatus()) && !"OVERDUE".equals(record.getStatus())) {
            System.out.println("  [!] This item has already been returned.");
            Validation.pressEnterToContinue();
            return;
        }

        // Calculate fine
        String today = LocalDate.now().toString();
        double fine  = FineCalculator.calculateFine(record.getExpectedReturnDate(), today);

        FineCalculator.displayFineBreakdown(record.getExpectedReturnDate(), today);

        if (!Validation.confirm("\n  Confirm return?")) {
            System.out.println("  Return cancelled.");
            Validation.pressEnterToContinue();
            return;
        }

        // Update issue record + increment available quantity
        try {
            conn.setAutoCommit(false);

            PreparedStatement pst1 = conn.prepareStatement(
                "UPDATE issue_records SET actual_return_date = ?, fine = ?, status = 'RETURNED' WHERE issue_id = ?");
            pst1.setString(1, today);
            pst1.setDouble(2, fine);
            pst1.setInt(3, issueId);
            pst1.executeUpdate();
            pst1.close();

            PreparedStatement pst2 = conn.prepareStatement(
                "UPDATE equipment SET available_quantity = available_quantity + 1 WHERE equipment_id = ?");
            pst2.setString(1, record.getEquipmentId());
            pst2.executeUpdate();
            pst2.close();

            conn.commit();
            conn.setAutoCommit(true);

            System.out.println("\n  ✔  Equipment returned successfully!");
            if (fine > 0) {
                System.out.printf("  Fine due: Rs.%.2f%n", fine);
            } else {
                System.out.println("  Returned on time! No fine.");
            }

        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── VIEW Methods ────────────────────────────────────────

    public void viewIssuedEquipment() {
        Validation.printHeader("ALL ISSUED EQUIPMENT");
        List<IssueRecord> list = getIssuesByStatus("ISSUED");
        // Also update overdue status
        updateOverdueStatus();
        list = getIssuesByStatus("ISSUED");
        displayIssueTable(list);
        Validation.pressEnterToContinue();
    }

    public void viewReturnedEquipment() {
        Validation.printHeader("RETURNED EQUIPMENT");
        List<IssueRecord> list = getIssuesByStatus("RETURNED");
        displayIssueTable(list);
        Validation.pressEnterToContinue();
    }

    public void viewOverdueEquipment() {
        Validation.printHeader("OVERDUE EQUIPMENT");
        updateOverdueStatus();
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT ir.*, u.name AS user_name, e.equipment_name " +
                "FROM issue_records ir " +
                "JOIN users u ON ir.user_id = u.user_id " +
                "JOIN equipment e ON ir.equipment_id = e.equipment_id " +
                "WHERE ir.status = 'OVERDUE' OR " +
                "(ir.status = 'ISSUED' AND ir.expected_return_date < CURDATE())");
            ResultSet rs = pst.executeQuery();
            List<IssueRecord> list = mapResultSet(rs);
            rs.close(); pst.close();

            if (list.isEmpty()) {
                System.out.println("  No overdue equipment.");
            } else {
                displayIssueTable(list);
            }
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
        Validation.pressEnterToContinue();
    }

    public void viewMyIssuedEquipment(int userId) {
        Validation.printHeader("MY ISSUED EQUIPMENT");
        List<IssueRecord> list = getActiveIssuesByUser(userId);
        if (list.isEmpty()) {
            System.out.println("  You have no equipment currently issued.");
        } else {
            displayIssueTable(list);
        }
        Validation.pressEnterToContinue();
    }

    public void viewMyReturnHistory(int userId) {
        Validation.printHeader("MY RETURN HISTORY");
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT ir.*, u.name AS user_name, e.equipment_name " +
                "FROM issue_records ir " +
                "JOIN users u ON ir.user_id = u.user_id " +
                "JOIN equipment e ON ir.equipment_id = e.equipment_id " +
                "WHERE ir.user_id = ? AND ir.status = 'RETURNED' ORDER BY ir.actual_return_date DESC");
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            List<IssueRecord> list = mapResultSet(rs);
            rs.close(); pst.close();

            if (list.isEmpty()) {
                System.out.println("  No return history found.");
            } else {
                displayIssueTable(list);
            }
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
        Validation.pressEnterToContinue();
    }

    public void viewCompleteIssueHistory() {
        Validation.printHeader("COMPLETE ISSUE HISTORY");
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT ir.*, u.name AS user_name, e.equipment_name " +
                "FROM issue_records ir " +
                "JOIN users u ON ir.user_id = u.user_id " +
                "JOIN equipment e ON ir.equipment_id = e.equipment_id " +
                "ORDER BY ir.issue_id DESC");
            ResultSet rs = pst.executeQuery();
            List<IssueRecord> list = mapResultSet(rs);
            rs.close(); pst.close();
            displayIssueTable(list);
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
        Validation.pressEnterToContinue();
    }

    public void viewReturnHistory() {
        Validation.printHeader("RETURN HISTORY");
        List<IssueRecord> list = getIssuesByStatus("RETURNED");
        displayIssueTable(list);
        Validation.pressEnterToContinue();
    }

    // ── Helper Methods ──────────────────────────────────────

    private List<Equipment> getAvailableEquipment() {
        List<Equipment> list = new ArrayList<>();
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT * FROM equipment WHERE available_quantity > 0 ORDER BY equipment_name");
            while (rs.next()) {
                Equipment eq = new Equipment(
                    rs.getString("equipment_id"),
                    rs.getString("equipment_name"),
                    rs.getString("category"),
                    rs.getString("brand"),
                    rs.getInt("quantity"),
                    rs.getInt("available_quantity"),
                    rs.getString("purchase_date"),
                    rs.getString("condition_status"),
                    rs.getString("shelf_number")
                );
                list.add(eq);
            }
            rs.close(); st.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
        return list;
    }

    public List<IssueRecord> getActiveIssuesByUser(int userId) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT ir.*, u.name AS user_name, e.equipment_name " +
                "FROM issue_records ir " +
                "JOIN users u ON ir.user_id = u.user_id " +
                "JOIN equipment e ON ir.equipment_id = e.equipment_id " +
                "WHERE ir.user_id = ? AND ir.status IN ('ISSUED','OVERDUE')");
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            List<IssueRecord> list = mapResultSet(rs);
            rs.close(); pst.close();
            return list;
        } catch (SQLException e) {
            return new ArrayList<>();
        }
    }

    private List<IssueRecord> getIssuesByStatus(String status) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT ir.*, u.name AS user_name, e.equipment_name " +
                "FROM issue_records ir " +
                "JOIN users u ON ir.user_id = u.user_id " +
                "JOIN equipment e ON ir.equipment_id = e.equipment_id " +
                "WHERE ir.status = ? ORDER BY ir.issue_id DESC");
            pst.setString(1, status);
            ResultSet rs = pst.executeQuery();
            List<IssueRecord> list = mapResultSet(rs);
            rs.close(); pst.close();
            return list;
        } catch (SQLException e) {
            return new ArrayList<>();
        }
    }

    public IssueRecord getIssueById(int issueId) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT ir.*, u.name AS user_name, e.equipment_name " +
                "FROM issue_records ir " +
                "JOIN users u ON ir.user_id = u.user_id " +
                "JOIN equipment e ON ir.equipment_id = e.equipment_id " +
                "WHERE ir.issue_id = ?");
            pst.setInt(1, issueId);
            ResultSet rs = pst.executeQuery();
            List<IssueRecord> list = mapResultSet(rs);
            rs.close(); pst.close();
            return list.isEmpty() ? null : list.get(0);
        } catch (SQLException e) {
            return null;
        }
    }

    public int countActiveIssues(int userId) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT COUNT(*) FROM issue_records WHERE user_id = ? AND status IN ('ISSUED','OVERDUE')");
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            int count = rs.next() ? rs.getInt(1) : 0;
            rs.close(); pst.close();
            return count;
        } catch (SQLException e) {
            return 0;
        }
    }

    public boolean hasActiveIssue(int userId, String equipmentId) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT issue_id FROM issue_records WHERE user_id = ? AND equipment_id = ? AND status IN ('ISSUED','OVERDUE')");
            pst.setInt(1, userId);
            pst.setString(2, equipmentId);
            ResultSet rs = pst.executeQuery();
            boolean has = rs.next();
            rs.close(); pst.close();
            return has;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Updates ISSUED records to OVERDUE if their expected_return_date has passed.
     */
    public void updateOverdueStatus() {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE issue_records SET status = 'OVERDUE' " +
                "WHERE status = 'ISSUED' AND expected_return_date < CURDATE()");
            pst.executeUpdate();
            pst.close();
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] Overdue update failed: " + e.getMessage());
        }
    }

    private List<IssueRecord> mapResultSet(ResultSet rs) throws SQLException {
        List<IssueRecord> list = new ArrayList<>();
        while (rs.next()) {
            IssueRecord rec = new IssueRecord();
            rec.setIssueId(rs.getInt("issue_id"));
            rec.setUserId(rs.getInt("user_id"));
            rec.setEquipmentId(rs.getString("equipment_id"));
            rec.setIssueDate(rs.getString("issue_date"));
            rec.setExpectedReturnDate(rs.getString("expected_return_date"));
            rec.setActualReturnDate(rs.getString("actual_return_date"));
            rec.setFine(rs.getDouble("fine"));
            rec.setStatus(rs.getString("status"));
            // These come from the JOIN – may not be present in every query
            try { rec.setUserName(rs.getString("user_name")); } catch (SQLException e) {}
            try { rec.setEquipmentName(rs.getString("equipment_name")); } catch (SQLException e) {}
            list.add(rec);
        }
        return list;
    }

    public void displayIssueTable(List<IssueRecord> list) {
        if (list.isEmpty()) {
            System.out.println("  No records found.");
            return;
        }

        String fmt = "│ %4s │ %-18s │ %-7s │ %-11s │ %-11s │ %-11s │ %8s │ %-8s │%n";
        System.out.println("┌──────┬────────────────────┬─────────┬─────────────┬─────────────┬─────────────┬──────────┬──────────┐");
        System.out.printf (fmt, "ID", "User", "Eq.ID", "Issued", "Due", "Returned", "Fine(Rs)", "Status");
        System.out.println("├──────┼────────────────────┼─────────┼─────────────┼─────────────┼─────────────┼──────────┼──────────┤");
        for (IssueRecord r : list) {
            System.out.printf(fmt,
                r.getIssueId(),
                (r.getUserName() != null ? r.getUserName() : "User#" + r.getUserId()),
                r.getEquipmentId(),
                r.getIssueDate(),
                r.getExpectedReturnDate(),
                (r.getActualReturnDate() != null ? r.getActualReturnDate() : "-"),
                String.format("%.2f", r.getFine()),
                r.getStatus());
        }
        System.out.println("└──────┴────────────────────┴─────────┴─────────────┴─────────────┴─────────────┴──────────┴──────────┘");
        System.out.println("  Total records: " + list.size());
    }
}
