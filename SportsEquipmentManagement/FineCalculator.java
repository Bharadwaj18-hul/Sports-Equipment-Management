// ============================================================
// FineCalculator.java
// Calculates fines for overdue equipment returns
// ============================================================

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FineCalculator {

    // Fine rate per extra day (in Rupees)
    private static final double FINE_PER_DAY = 50.0;

    /**
     * Calculates the fine based on expected and actual return dates.
     *
     * Rules:
     *   - If returned on or before expected date → Fine = 0
     *   - If returned after expected date → Fine = Rs.50 × extra days
     *
     * @param expectedReturnDate  The date equipment was supposed to be returned (yyyy-MM-dd)
     * @param actualReturnDate    The date equipment was actually returned (yyyy-MM-dd)
     * @return                    Fine amount in Rupees
     */
    public static double calculateFine(String expectedReturnDate, String actualReturnDate) {
        try {
            LocalDate dueDate    = LocalDate.parse(expectedReturnDate);
            LocalDate returnDate = LocalDate.parse(actualReturnDate);

            // Count days late (negative or zero = no fine)
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);

            if (daysLate <= 0) {
                return 0.0; // Returned on time or early
            }

            return daysLate * FINE_PER_DAY;

        } catch (Exception e) {
            System.out.println("[ERROR] Date parsing error in FineCalculator: " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Calculates how many days an item is currently overdue (not yet returned).
     *
     * @param expectedReturnDate  The expected return date (yyyy-MM-dd)
     * @return                    Number of overdue days (0 if not yet overdue)
     */
    public static long calculateOverdueDays(String expectedReturnDate) {
        try {
            LocalDate dueDate = LocalDate.parse(expectedReturnDate);
            LocalDate today   = LocalDate.now();
            long daysLate = ChronoUnit.DAYS.between(dueDate, today);
            return Math.max(0, daysLate);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Calculates the current accruing fine for an unreturned overdue item.
     *
     * @param expectedReturnDate  The expected return date
     * @return                    Current fine amount in Rupees
     */
    public static double calculateCurrentFine(String expectedReturnDate) {
        long overdueDays = calculateOverdueDays(expectedReturnDate);
        return overdueDays * FINE_PER_DAY;
    }

    /**
     * Returns fine rate per day for display purposes.
     */
    public static double getFinePerDay() {
        return FINE_PER_DAY;
    }

    /**
     * Displays a detailed fine breakdown to the console.
     */
    public static void displayFineBreakdown(String expectedDate, String actualDate) {
        try {
            LocalDate dueDate    = LocalDate.parse(expectedDate);
            LocalDate returnDate = LocalDate.parse(actualDate);
            long daysLate        = ChronoUnit.DAYS.between(dueDate, returnDate);
            double fine          = calculateFine(expectedDate, actualDate);

            System.out.println("  ┌─────────────────────────────────┐");
            System.out.println("  │         FINE CALCULATION        │");
            System.out.println("  ├─────────────────────────────────┤");
            System.out.printf( "  │  Expected Return : %-12s │%n", expectedDate);
            System.out.printf( "  │  Actual Return   : %-12s │%n", actualDate);
            System.out.printf( "  │  Days Late       : %-12d │%n", Math.max(0, daysLate));
            System.out.printf( "  │  Fine/Day        : Rs. %-9.2f│%n", FINE_PER_DAY);
            System.out.printf( "  │  Total Fine      : Rs. %-9.2f│%n", fine);
            System.out.println("  └─────────────────────────────────┘");
        } catch (Exception e) {
            System.out.println("[ERROR] Cannot display fine breakdown: " + e.getMessage());
        }
    }
}
