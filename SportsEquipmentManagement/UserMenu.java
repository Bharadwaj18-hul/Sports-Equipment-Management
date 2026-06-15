// ============================================================
// UserMenu.java
// Displays and handles the complete User Menu
// ============================================================

import java.util.Scanner;

public class UserMenu {

    private EquipmentDAO equipmentDAO;
    private IssueDAO     issueDAO;
    private UserDAO      userDAO;
    private int          loggedInUserId;
    private String       loggedInUserName;
    private Scanner      scanner = new Scanner(System.in);

    /**
     * @param userId  The user_id returned after successful login
     */
    public UserMenu(int userId) {
        this.loggedInUserId = userId;
        this.equipmentDAO   = new EquipmentDAO();
        this.issueDAO       = new IssueDAO();
        this.userDAO        = new UserDAO();

        // Get the user's name for the greeting
        User user = userDAO.getUserById(userId);
        this.loggedInUserName = (user != null) ? user.getName() : "User";
    }

    /**
     * Main user menu loop. Runs until user chooses logout.
     */
    public void showMenu() {

        boolean loggedIn = true;

        while (loggedIn) {

            // Update overdue statuses on each refresh
            issueDAO.updateOverdueStatus();

            // Count currently issued items for display
            int currentIssues = issueDAO.countActiveIssues(loggedInUserId);

            System.out.println("\n");
            System.out.println("╔══════════════════════════════════════════════════════╗");
            System.out.println("║        SPORTS EQUIPMENT MANAGEMENT SYSTEM            ║");
            System.out.printf( "║  Welcome: %-42s ║%n", loggedInUserName);
            System.out.printf( "║  Currently Issued: %-33s ║%n", currentIssues + " item(s)");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  EQUIPMENT                                           ║");
            System.out.println("║   1.  View Available Equipment                       ║");
            System.out.println("║   2.  Search Equipment                               ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  ISSUE & RETURN                                      ║");
            System.out.println("║   3.  Request Equipment Issue                        ║");
            System.out.println("║   4.  Return Equipment                               ║");
            System.out.println("║   5.  View My Issued Equipment                       ║");
            System.out.println("║   6.  View My Return History                         ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  ACCOUNT                                             ║");
            System.out.println("║   7.  Change Password                                ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║   0.  Logout                                         ║");
            System.out.println("╚══════════════════════════════════════════════════════╝");

            int choice = Validation.readInteger("  Enter choice: ");

            switch (choice) {

                case 1:
                    equipmentDAO.viewAvailableEquipment();
                    break;

                case 2:
                    equipmentDAO.searchEquipment();
                    break;

                case 3:
                    issueDAO.issueEquipment(loggedInUserId);
                    break;

                case 4:
                    issueDAO.returnEquipment(loggedInUserId);
                    break;

                case 5:
                    issueDAO.viewMyIssuedEquipment(loggedInUserId);
                    break;

                case 6:
                    issueDAO.viewMyReturnHistory(loggedInUserId);
                    break;

                case 7:
                    userDAO.changePassword(loggedInUserId);
                    break;

                case 0:
                    System.out.println("\n  ✔  Logged out successfully. Goodbye, " + loggedInUserName + "!");
                    loggedIn = false;
                    break;

                default:
                    System.out.println("  [!] Invalid choice. Please select a valid menu option.");
            }
        }
    }
}
