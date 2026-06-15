// ============================================================
// Report.java
// Generates summary reports for the admin dashboard
// ============================================================

import java.sql.*;

public class Report {

    private Connection conn;

    public Report() {
        this.conn = DBConnection.getConnection();
    }

    /**
     * Generates and displays a complete system summary report.
     */
    public void generateReport() {
        Validation.printHeader("SYSTEM SUMMARY REPORT");

        try {
            // ── Equipment Stats ──────────────────────────────
            Statement st = conn.createStatement();

            // Total equipment types
            ResultSet rs1 = st.executeQuery("SELECT COUNT(*) FROM equipment");
            int totalTypes = rs1.next() ? rs1.getInt(1) : 0;
            rs1.close();

            // Total equipment units
            ResultSet rs2 = st.executeQuery("SELECT SUM(quantity) FROM equipment");
            int totalUnits = rs2.next() ? rs2.getInt(1) : 0;
            rs2.close();

            // Total available units
            ResultSet rs3 = st.executeQuery("SELECT SUM(available_quantity) FROM equipment");
            int availableUnits = rs3.next() ? rs3.getInt(1) : 0;
            rs3.close();

            // Issued (currently out)
            ResultSet rs4 = st.executeQuery(
                "SELECT COUNT(*) FROM issue_records WHERE status IN ('ISSUED','OVERDUE')");
            int issuedCount = rs4.next() ? rs4.getInt(1) : 0;
            rs4.close();

            // Returned
            ResultSet rs5 = st.executeQuery(
                "SELECT COUNT(*) FROM issue_records WHERE status = 'RETURNED'");
            int returnedCount = rs5.next() ? rs5.getInt(1) : 0;
            rs5.close();

            // Overdue
            ResultSet rs6 = st.executeQuery(
                "SELECT COUNT(*) FROM issue_records WHERE status = 'OVERDUE' " +
                "OR (status = 'ISSUED' AND expected_return_date < CURDATE())");
            int overdueCount = rs6.next() ? rs6.getInt(1) : 0;
            rs6.close();

            // Lost
            ResultSet rs7 = st.executeQuery(
                "SELECT COUNT(*) FROM issue_records WHERE status = 'LOST'");
            int lostCount = rs7.next() ? rs7.getInt(1) : 0;
            rs7.close();

            // Total users
            ResultSet rs8 = st.executeQuery("SELECT COUNT(*) FROM users");
            int totalUsers = rs8.next() ? rs8.getInt(1) : 0;
            rs8.close();

            // Total fines collected
            ResultSet rs9 = st.executeQuery("SELECT SUM(fine) FROM issue_records WHERE status = 'RETURNED'");
            double totalFines = rs9.next() ? rs9.getDouble(1) : 0.0;
            rs9.close();

            st.close();

            // ── Display Report ───────────────────────────────
            System.out.println();
            System.out.println("  ┌────────────────────────────────────────┐");
            System.out.println("  │      SPORTS EQUIPMENT SYSTEM REPORT    │");
            System.out.println("  ├────────────────────────────────────────┤");
            System.out.printf( "  │  Equipment Types (Unique)  : %-8d  │%n", totalTypes);
            System.out.printf( "  │  Total Equipment Units     : %-8d  │%n", totalUnits);
            System.out.printf( "  │  Available Units           : %-8d  │%n", availableUnits);
            System.out.println("  ├────────────────────────────────────────┤");
            System.out.printf( "  │  Currently Issued Items    : %-8d  │%n", issuedCount);
            System.out.printf( "  │  Returned Items            : %-8d  │%n", returnedCount);
            System.out.printf( "  │  Overdue Items             : %-8d  │%n", overdueCount);
            System.out.printf( "  │  Lost Items                : %-8d  │%n", lostCount);
            System.out.println("  ├────────────────────────────────────────┤");
            System.out.printf( "  │  Total Registered Users    : %-8d  │%n", totalUsers);
            System.out.printf( "  │  Total Fines Collected     : Rs.%-7.2f │%n", totalFines);
            System.out.println("  └────────────────────────────────────────┘");

            // Category breakdown
            System.out.println("\n  ── Equipment by Category ──────────────────");
            ResultSet rsCat = conn.createStatement().executeQuery(
                "SELECT category, COUNT(*) as count, SUM(quantity) as total, SUM(available_quantity) as avail " +
                "FROM equipment GROUP BY category ORDER BY category");
            System.out.printf("  %-18s │ %5s │ %5s │ %5s%n", "Category", "Types", "Total", "Avail");
            System.out.println("  " + "─".repeat(44));
            while (rsCat.next()) {
                System.out.printf("  %-18s │ %5d │ %5d │ %5d%n",
                    rsCat.getString("category"),
                    rsCat.getInt("count"),
                    rsCat.getInt("total"),
                    rsCat.getInt("avail"));
            }
            rsCat.close();

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    /**
     * Prints a quick stats summary for the admin dashboard.
     */
    public void printDashboardStats() {
        try {
            Statement st = conn.createStatement();

            ResultSet r1 = st.executeQuery("SELECT COUNT(*) FROM equipment");
            int eqTypes = r1.next() ? r1.getInt(1) : 0; r1.close();

            ResultSet r2 = st.executeQuery(
                "SELECT COUNT(*) FROM issue_records WHERE status IN ('ISSUED','OVERDUE')");
            int issued = r2.next() ? r2.getInt(1) : 0; r2.close();

            ResultSet r3 = st.executeQuery("SELECT COUNT(*) FROM users");
            int users = r3.next() ? r3.getInt(1) : 0; r3.close();

            ResultSet r4 = st.executeQuery(
                "SELECT COUNT(*) FROM issue_records WHERE status='OVERDUE' OR " +
                "(status='ISSUED' AND expected_return_date < CURDATE())");
            int overdue = r4.next() ? r4.getInt(1) : 0; r4.close();

            st.close();

            System.out.println("  ┌───────────────────────────────────────────────┐");
            System.out.println("  │               QUICK STATS                    │");
            System.out.println("  ├─────────────────┬─────────────────────────────┤");
            System.out.printf( "  │ Equipment Types : %-4d │ Currently Issued: %-4d │%n", eqTypes, issued);
            System.out.printf( "  │ Registered Users: %-4d │ Overdue Items   : %-4d │%n", users, overdue);
            System.out.println("  └─────────────────┴─────────────────────────────┘");

        } catch (SQLException e) {
            System.out.println("  [Stats Error] " + e.getMessage());
        }
    }
}
