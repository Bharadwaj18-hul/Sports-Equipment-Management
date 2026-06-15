// ============================================================
// Validation.java
// Central class for all input validations
// ============================================================

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Validation {

    private static final Scanner scanner = new Scanner(System.in);

    // ── String Validators ───────────────────────────────────

    /**
     * Validates that a name contains only letters and spaces.
     * E.g., "Arjun Sharma" is valid, "Arjun123" is not.
     */
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.matches("[a-zA-Z ]+");
    }

    /**
     * Validates phone number: exactly 10 digits, no letters.
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }

    /**
     * Validates standard email format: user@domain.ext
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");
    }

    /**
     * Password must be at least 8 characters.
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }

    /**
     * Validates that a field is not empty or blank.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates that a string contains only letters and spaces (for equipment names).
     */
    public static boolean isValidEquipmentName(String name) {
        return name != null && !name.trim().isEmpty() && name.matches("[a-zA-Z ]+");
    }

    // ── Number Validators ───────────────────────────────────

    /**
     * Validates that a quantity is a positive integer (> 0).
     */
    public static boolean isPositiveInteger(int value) {
        return value > 0;
    }

    /**
     * Validates that a value is not negative.
     */
    public static boolean isNonNegative(int value) {
        return value >= 0;
    }

    // ── Date Validators ─────────────────────────────────────

    /**
     * Validates purchase date: must be in yyyy-MM-dd format and NOT in the future.
     */
    public static boolean isValidPurchaseDate(String dateStr) {
        try {
            LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return !date.isAfter(LocalDate.now()); // Purchase date cannot be in the future
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Validates that a return date is in the future (after today).
     */
    public static boolean isValidFutureDate(String dateStr) {
        try {
            LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return date.isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // ── Safe Input Readers ──────────────────────────────────

    /**
     * Reads a non-empty string from the user.
     * Keeps prompting until a valid value is entered.
     */
    public static String readNonEmptyString(String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("  [!] This field cannot be empty. Please try again.");
        }
    }

    /**
     * Reads a valid integer from the user.
     * Handles InputMismatchException gracefully.
     */
    public static int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid input. Please enter a whole number.");
            }
        }
    }

    /**
     * Reads a positive integer (> 0) from the user.
     */
    public static int readPositiveInteger(String prompt) {
        while (true) {
            int value = readInteger(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("  [!] Value must be greater than 0.");
        }
    }

    /**
     * Reads a valid date string (yyyy-MM-dd) from the user.
     * Ensures it is not a future date (for purchase dates).
     */
    public static String readPurchaseDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (isValidPurchaseDate(input)) {
                return input;
            }
            System.out.println("  [!] Invalid date. Use format yyyy-MM-dd and do not enter a future date.");
        }
    }

    /**
     * Reads a valid future date string (yyyy-MM-dd) from the user.
     */
    public static String readFutureDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (isValidFutureDate(input)) {
                return input;
            }
            System.out.println("  [!] Date must be in the future. Use format yyyy-MM-dd.");
        }
    }

    // ── Display Helpers ─────────────────────────────────────

    /**
     * Prints a horizontal divider line for table formatting.
     */
    public static void printDivider(int width) {
        System.out.println("─".repeat(width));
    }

    /**
     * Prints a section header with a title.
     */
    public static void printHeader(String title) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.printf( "║  %-52s  ║%n", title);
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    /**
     * Waits for the user to press Enter before continuing.
     */
    public static void pressEnterToContinue() {
        System.out.print("\n  Press [ENTER] to continue...");
        scanner.nextLine();
    }

    /**
     * Asks a yes/no confirmation question.
     * Returns true if user enters 'y' or 'Y'.
     */
    public static boolean confirm(String question) {
        System.out.print(question + " (y/n): ");
        String answer = scanner.nextLine().trim().toLowerCase();
        return answer.equals("y");
    }
}
