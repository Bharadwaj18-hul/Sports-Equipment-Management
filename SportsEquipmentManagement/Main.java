// ============================================================
// Main.java
// Entry point for Sports Equipment Issue & Return Management
// System
//
// Technology: Java + JDBC + MySQL (Console Application)
// Author     : [Your Name]
// Date       : 2024
// ============================================================

import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // ── Establish database connection ────────────────────
        if (DBConnection.getConnection() == null) {
            System.out.println("\n[FATAL] Could not connect to the database.");
            System.out.println("        Please check DBConnection.java and ensure MySQL is running.");
            System.out.println("        Also verify that SQL.sql has been executed in MySQL.");
            return;
        }

        boolean running = true;

        while (running) {
            printWelcomeScreen();
            int choice = Validation.readInteger("  Select login type: ");

            switch (choice) {

                // ── Admin Login ──────────────────────────────
                case 1:
                    AdminLogin adminLogin = new AdminLogin();
                    int adminId = adminLogin.login();
                    if (adminId != -1) {
                        AdminMenu adminMenu = new AdminMenu();
                        adminMenu.showMenu();
                    }
                    break;

                // ── User Login ───────────────────────────────
                case 2:
                    UserLogin userLogin = new UserLogin();
                    int userId = userLogin.login();
                    if (userId != -1) {
                        UserMenu userMenu = new UserMenu(userId);
                        userMenu.showMenu();
                    }
                    break;

                // ── Exit Application ─────────────────────────
                case 0:
                    System.out.println("\n  Thank you for using the Sports Equipment Management System.");
                    System.out.println("  Goodbye!\n");
                    running = false;
                    break;

                default:
                    System.out.println("  [!] Invalid selection. Please enter 1 for Admin, 2 for User, or 0 to exit.");
            }
        }

        // ── Clean up database connection ─────────────────────
        DBConnection.closeConnection();
    }

    /**
     * Displays the application welcome screen / main menu.
     */
    private static void printWelcomeScreen() {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║      SPORTS EQUIPMENT ISSUE & RETURN MANAGEMENT SYSTEM       ║");
        System.out.println("║                                                              ║");
        System.out.println("║                  Powered by Java + MySQL                     ║");
        System.out.println("║                                                              ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║                                                              ║");
        System.out.println("║    Please select your login type:                            ║");
        System.out.println("║                                                              ║");
        System.out.println("║      1.  Admin Login                                         ║");
        System.out.println("║      2.  User Login                                          ║");
        System.out.println("║      0.  Exit                                                ║");
        System.out.println("║                                                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
}
