// ============================================================
// EquipmentDAO.java
// Data Access Object for all Equipment database operations
// ============================================================

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EquipmentDAO {

    private Connection conn;
    private Scanner    scanner = new Scanner(System.in);

    public EquipmentDAO() {
        this.conn = DBConnection.getConnection();
    }

    // ── ADD Equipment ───────────────────────────────────────

    /**
     * Adds a new equipment record after validating all fields.
     */
    public void addEquipment() {
        Validation.printHeader("ADD NEW SPORTS EQUIPMENT");

        try {
            // Collect and validate Equipment ID
            String id;
            while (true) {
                System.out.print("  Equipment ID (e.g. EQ011) : ");
                id = scanner.nextLine().trim().toUpperCase();
                if (id.isEmpty()) { System.out.println("  [!] ID cannot be empty."); continue; }
                if (equipmentExists(id)) { System.out.println("  [!] Equipment ID already exists. Use a unique ID."); continue; }
                break;
            }

            // Equipment Name – letters and spaces only
            String name;
            while (true) {
                System.out.print("  Equipment Name             : ");
                name = scanner.nextLine().trim();
                if (!Validation.isValidEquipmentName(name)) {
                    System.out.println("  [!] Name must contain letters and spaces only.");
                } else break;
            }

            // Category
            String category = Validation.readNonEmptyString("  Category                  : ");

            // Brand
            String brand = Validation.readNonEmptyString("  Brand                     : ");

            // Quantity
            int quantity = Validation.readPositiveInteger("  Total Quantity            : ");

            // Purchase Date (not future)
            String purchaseDate = Validation.readPurchaseDate("  Purchase Date (yyyy-MM-dd): ");

            // Condition
            System.out.println("  Condition options: Excellent / Good / Fair / Poor");
            String condition = Validation.readNonEmptyString("  Condition                 : ");

            // Shelf Number
            String shelf = Validation.readNonEmptyString("  Shelf Number              : ");

            // Insert into DB — available_quantity = quantity on initial add
            String sql = "INSERT INTO equipment (equipment_id, equipment_name, category, brand, " +
                         "quantity, available_quantity, purchase_date, condition_status, shelf_number) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, id);
            pst.setString(2, name);
            pst.setString(3, category);
            pst.setString(4, brand);
            pst.setInt   (5, quantity);
            pst.setInt   (6, quantity);         // Initially all units are available
            pst.setString(7, purchaseDate);
            pst.setString(8, condition);
            pst.setString(9, shelf);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("\n  ✔  Equipment [" + id + "] " + name + " added successfully!");
            }
            pst.close();

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── UPDATE Equipment ────────────────────────────────────

    /**
     * Updates selected fields of an existing equipment record.
     */
    public void updateEquipment() {
        Validation.printHeader("UPDATE EQUIPMENT");

        System.out.print("  Enter Equipment ID to update: ");
        String id = scanner.nextLine().trim().toUpperCase();

        if (!equipmentExists(id)) {
            System.out.println("  [!] Equipment ID not found.");
            Validation.pressEnterToContinue();
            return;
        }

        // Display current record
        Equipment eq = getEquipmentById(id);
        if (eq != null) {
            System.out.println("\n  Current Details: " + eq);
        }

        System.out.println("\n  What would you like to update?");
        System.out.println("  1. Quantity");
        System.out.println("  2. Condition");
        System.out.println("  3. Brand");
        System.out.println("  4. Category");
        System.out.println("  5. Shelf Number");
        System.out.println("  6. Cancel");

        int choice = Validation.readInteger("  Choice: ");

        try {
            String sql   = null;
            String value = null;

            switch (choice) {
                case 1:
                    int qty = Validation.readPositiveInteger("  New Quantity: ");
                    sql = "UPDATE equipment SET quantity = ? WHERE equipment_id = ?";
                    PreparedStatement pst1 = conn.prepareStatement(sql);
                    pst1.setInt(1, qty);
                    pst1.setString(2, id);
                    pst1.executeUpdate();
                    pst1.close();
                    System.out.println("  ✔  Quantity updated.");
                    break;

                case 2:
                    System.out.println("  Options: Excellent / Good / Fair / Poor");
                    value = Validation.readNonEmptyString("  New Condition: ");
                    sql   = "UPDATE equipment SET condition_status = ? WHERE equipment_id = ?";
                    PreparedStatement pst2 = conn.prepareStatement(sql);
                    pst2.setString(1, value);
                    pst2.setString(2, id);
                    pst2.executeUpdate();
                    pst2.close();
                    System.out.println("  ✔  Condition updated.");
                    break;

                case 3:
                    value = Validation.readNonEmptyString("  New Brand: ");
                    sql   = "UPDATE equipment SET brand = ? WHERE equipment_id = ?";
                    PreparedStatement pst3 = conn.prepareStatement(sql);
                    pst3.setString(1, value);
                    pst3.setString(2, id);
                    pst3.executeUpdate();
                    pst3.close();
                    System.out.println("  ✔  Brand updated.");
                    break;

                case 4:
                    value = Validation.readNonEmptyString("  New Category: ");
                    sql   = "UPDATE equipment SET category = ? WHERE equipment_id = ?";
                    PreparedStatement pst4 = conn.prepareStatement(sql);
                    pst4.setString(1, value);
                    pst4.setString(2, id);
                    pst4.executeUpdate();
                    pst4.close();
                    System.out.println("  ✔  Category updated.");
                    break;

                case 5:
                    value = Validation.readNonEmptyString("  New Shelf Number: ");
                    sql   = "UPDATE equipment SET shelf_number = ? WHERE equipment_id = ?";
                    PreparedStatement pst5 = conn.prepareStatement(sql);
                    pst5.setString(1, value);
                    pst5.setString(2, id);
                    pst5.executeUpdate();
                    pst5.close();
                    System.out.println("  ✔  Shelf Number updated.");
                    break;

                case 6:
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

    // ── DELETE Equipment ────────────────────────────────────

    /**
     * Deletes an equipment record after confirmation.
     */
    public void deleteEquipment() {
        Validation.printHeader("DELETE EQUIPMENT");

        System.out.print("  Enter Equipment ID to delete: ");
        String id = scanner.nextLine().trim().toUpperCase();

        if (!equipmentExists(id)) {
            System.out.println("  [!] Equipment ID not found.");
            Validation.pressEnterToContinue();
            return;
        }

        Equipment eq = getEquipmentById(id);
        System.out.println("\n  Equipment to delete: " + eq);

        if (!Validation.confirm("\n  Are you sure you want to delete this equipment?")) {
            System.out.println("  Deletion cancelled.");
            Validation.pressEnterToContinue();
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement(
                "DELETE FROM equipment WHERE equipment_id = ?");
            pst.setString(1, id);
            int rows = pst.executeUpdate();
            pst.close();

            if (rows > 0) {
                System.out.println("  ✔  Equipment [" + id + "] deleted successfully.");
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] Cannot delete – equipment may be referenced in issue records.");
            System.out.println("  Detail: " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── SEARCH Equipment ────────────────────────────────────

    /**
     * Searches equipment by ID, Name, Category, or Brand.
     */
    public void searchEquipment() {
        Validation.printHeader("SEARCH EQUIPMENT");

        System.out.println("  Search by:");
        System.out.println("  1. Equipment ID");
        System.out.println("  2. Equipment Name");
        System.out.println("  3. Category");
        System.out.println("  4. Brand");

        int choice = Validation.readInteger("  Choice: ");

        String column;
        switch (choice) {
            case 1: column = "equipment_id";   break;
            case 2: column = "equipment_name"; break;
            case 3: column = "category";       break;
            case 4: column = "brand";          break;
            default:
                System.out.println("  [!] Invalid choice.");
                Validation.pressEnterToContinue();
                return;
        }

        System.out.print("  Enter search term: ");
        String term = scanner.nextLine().trim();

        try {
            String sql = "SELECT * FROM equipment WHERE " + column + " LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, "%" + term + "%");
            ResultSet rs = pst.executeQuery();

            List<Equipment> results = mapResultSet(rs);
            rs.close();
            pst.close();

            if (results.isEmpty()) {
                System.out.println("\n  No equipment found matching: " + term);
            } else {
                System.out.println("\n  Found " + results.size() + " result(s):\n");
                displayEquipmentTable(results);
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        Validation.pressEnterToContinue();
    }

    // ── VIEW All Equipment ──────────────────────────────────

    public void viewAllEquipment() {
        Validation.printHeader("ALL EQUIPMENT");
        displayEquipmentTable(getAllEquipment());
        Validation.pressEnterToContinue();
    }

    public void viewAvailableEquipment() {
        Validation.printHeader("AVAILABLE EQUIPMENT");
        List<Equipment> list = getEquipmentByFilter("available_quantity > 0");
        displayEquipmentTable(list);
        Validation.pressEnterToContinue();
    }

    // ── Helper: Get Equipment by ID ─────────────────────────

    public Equipment getEquipmentById(String id) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM equipment WHERE equipment_id = ?");
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            List<Equipment> list = mapResultSet(rs);
            rs.close();
            pst.close();
            return list.isEmpty() ? null : list.get(0);
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
            return null;
        }
    }

    public List<Equipment> getAllEquipment() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM equipment ORDER BY equipment_id");
            List<Equipment> list = mapResultSet(rs);
            rs.close();
            st.close();
            return list;
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<Equipment> getEquipmentByFilter(String whereClause) {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM equipment WHERE " + whereClause);
            List<Equipment> list = mapResultSet(rs);
            rs.close();
            st.close();
            return list;
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean equipmentExists(String id) {
        try {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT equipment_id FROM equipment WHERE equipment_id = ?");
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            boolean exists = rs.next();
            rs.close();
            pst.close();
            return exists;
        } catch (SQLException e) {
            return false;
        }
    }

    // ── Helper: Map ResultSet → Equipment objects ───────────

    private List<Equipment> mapResultSet(ResultSet rs) throws SQLException {
        List<Equipment> list = new ArrayList<>();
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
        return list;
    }

    // ── Helper: Print formatted equipment table ─────────────

    public void displayEquipmentTable(List<Equipment> list) {
        if (list.isEmpty()) {
            System.out.println("  No equipment records found.");
            return;
        }

        String fmt = "│ %-7s│ %-22s│ %-14s│ %-12s│ %4s│ %5s│ %-11s│ %-10s│ %-5s│%n";
        String div = "├────────┼───────────────────────┼───────────────┼─────────────┼─────┼──────┼────────────┼───────────┼──────┤";

        System.out.println("┌────────┬───────────────────────┬───────────────┬─────────────┬─────┬──────┬────────────┬───────────┬──────┐");
        System.out.printf ("│ %-7s│ %-22s│ %-14s│ %-12s│ %4s│ %5s│ %-11s│ %-10s│ %-5s│%n",
            "ID", "Name", "Category", "Brand", "Qty", "Avail", "Purchased", "Condition", "Shelf");
        System.out.println(div);

        for (Equipment eq : list) {
            System.out.printf(fmt,
                eq.getEquipmentId(),
                eq.getEquipmentName(),
                eq.getCategory(),
                eq.getBrand(),
                eq.getQuantity(),
                eq.getAvailableQuantity(),
                eq.getPurchaseDate(),
                eq.getConditionStatus(),
                eq.getShelfNumber());
        }
        System.out.println("└────────┴───────────────────────┴───────────────┴─────────────┴─────┴──────┴────────────┴───────────┴──────┘");
        System.out.println("  Total records: " + list.size());
    }
}
