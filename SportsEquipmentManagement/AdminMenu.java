// ============================================================
// AdminMenu.java
// Displays and handles the complete Admin Menu
// ============================================================

import java.util.Scanner;

public class AdminMenu {

    private EquipmentDAO equipmentDAO = new EquipmentDAO();
    private UserDAO      userDAO      = new UserDAO();
    private IssueDAO     issueDAO     = new IssueDAO();
    private Report       report       = new Report();
    private Scanner      scanner      = new Scanner(System.in);

    /**
     * Main admin menu loop. Runs until admin chooses logout.
     */
    public void showMenu() {

        boolean loggedIn = true;

        while (loggedIn) {

            // ── Update overdue status on each menu visit ─────
            issueDAO.updateOverdueStatus();

            // ── Print Dashboard Header ───────────────────────
            System.out.println("\n");
            System.out.println("╔══════════════════════════════════════════════════════╗");
            System.out.println("║        SPORTS EQUIPMENT MANAGEMENT SYSTEM            ║");
            System.out.println("║                   ADMIN DASHBOARD                    ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            report.printDashboardStats();
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  EQUIPMENT MANAGEMENT                                ║");
            System.out.println("║   1.  Add Sports Equipment                           ║");
            System.out.println("║   2.  Update Equipment                               ║");
            System.out.println("║   3.  Delete Equipment                               ║");
            System.out.println("║   4.  Search Equipment                               ║");
            System.out.println("║   5.  View All Equipment                             ║");
            System.out.println("║   6.  View Available Equipment                       ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  ISSUE & RETURN MANAGEMENT                           ║");
            System.out.println("║   7.  View Issued Equipment                          ║");
            System.out.println("║   8.  View Returned Equipment                        ║");
            System.out.println("║   9.  View Overdue Equipment                         ║");
            System.out.println("║  10.  View Complete Issue History                    ║");
            System.out.println("║  11.  View Return History                            ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  USER MANAGEMENT                                     ║");
            System.out.println("║  12.  Add New User                                   ║");
            System.out.println("║  13.  Update User                                    ║");
            System.out.println("║  14.  Delete User                                    ║");
            System.out.println("║  15.  View All Users                                 ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  REPORTS                                             ║");
            System.out.println("║  16.  Generate Summary Report                        ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║   0.  Logout                                         ║");
            System.out.println("╚══════════════════════════════════════════════════════╝");

            int choice = Validation.readInteger("  Enter choice: ");

            switch (choice) {

                // ── Equipment Management ─────────────────────
                case 1:  equipmentDAO.addEquipment();          break;
                case 2:  equipmentDAO.updateEquipment();       break;
                case 3:  equipmentDAO.deleteEquipment();       break;
                case 4:  equipmentDAO.searchEquipment();       break;
                case 5:  equipmentDAO.viewAllEquipment();      break;
                case 6:  equipmentDAO.viewAvailableEquipment(); break;

                // ── Issue & Return ───────────────────────────
                case 7:  issueDAO.viewIssuedEquipment();       break;
                case 8:  issueDAO.viewReturnedEquipment();     break;
                case 9:  issueDAO.viewOverdueEquipment();      break;
                case 10: issueDAO.viewCompleteIssueHistory();  break;
                case 11: issueDAO.viewReturnHistory();         break;

                // ── User Management ──────────────────────────
                case 12: userDAO.addUser();                    break;
                case 13: userDAO.updateUser();                 break;
                case 14: userDAO.deleteUser();                 break;
                case 15: userDAO.viewAllUsers();               break;

                // ── Reports ──────────────────────────────────
                case 16: report.generateReport();              break;

                // ── Logout ───────────────────────────────────
                case 0:
                    System.out.println("\n  ✔  Admin logged out successfully. Goodbye!");
                    loggedIn = false;
                    break;

                default:
                    System.out.println("  [!] Invalid choice. Please enter a number from the menu.");
            }
        }
    }
}
