// ============================================================
// Equipment.java
// Model class representing a Sports Equipment record
// ============================================================

public class Equipment {

    // ── Fields ──────────────────────────────────────────────
    private String equipmentId;
    private String equipmentName;
    private String category;
    private String brand;
    private int    quantity;
    private int    availableQuantity;
    private String purchaseDate;
    private String conditionStatus;
    private String shelfNumber;

    // ── Constructor (Full) ──────────────────────────────────
    public Equipment(String equipmentId, String equipmentName, String category,
                     String brand, int quantity, int availableQuantity,
                     String purchaseDate, String conditionStatus, String shelfNumber) {
        this.equipmentId       = equipmentId;
        this.equipmentName     = equipmentName;
        this.category          = category;
        this.brand             = brand;
        this.quantity          = quantity;
        this.availableQuantity = availableQuantity;
        this.purchaseDate      = purchaseDate;
        this.conditionStatus   = conditionStatus;
        this.shelfNumber       = shelfNumber;
    }

    // ── Default Constructor ──────────────────────────────────
    public Equipment() {}

    // ── Getters ─────────────────────────────────────────────
    public String getEquipmentId()       { return equipmentId;       }
    public String getEquipmentName()     { return equipmentName;     }
    public String getCategory()          { return category;          }
    public String getBrand()             { return brand;             }
    public int    getQuantity()          { return quantity;          }
    public int    getAvailableQuantity() { return availableQuantity; }
    public String getPurchaseDate()      { return purchaseDate;      }
    public String getConditionStatus()   { return conditionStatus;   }
    public String getShelfNumber()       { return shelfNumber;       }

    // ── Setters ─────────────────────────────────────────────
    public void setEquipmentId(String equipmentId)           { this.equipmentId = equipmentId;             }
    public void setEquipmentName(String equipmentName)       { this.equipmentName = equipmentName;         }
    public void setCategory(String category)                 { this.category = category;                   }
    public void setBrand(String brand)                       { this.brand = brand;                         }
    public void setQuantity(int quantity)                    { this.quantity = quantity;                   }
    public void setAvailableQuantity(int availableQuantity)  { this.availableQuantity = availableQuantity; }
    public void setPurchaseDate(String purchaseDate)         { this.purchaseDate = purchaseDate;           }
    public void setConditionStatus(String conditionStatus)   { this.conditionStatus = conditionStatus;     }
    public void setShelfNumber(String shelfNumber)           { this.shelfNumber = shelfNumber;             }

    /**
     * Returns a formatted single-line summary of this equipment.
     */
    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | Qty:%d | Avail:%d | %s | Shelf:%s",
            equipmentId, equipmentName, category, brand,
            quantity, availableQuantity, conditionStatus, shelfNumber);
    }
}
