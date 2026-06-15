// ============================================================
// IssueRecord.java
// Model class representing an Equipment Issue/Return record
// ============================================================

public class IssueRecord {

    // ── Fields ──────────────────────────────────────────────
    private int    issueId;
    private int    userId;
    private String equipmentId;
    private String issueDate;
    private String expectedReturnDate;
    private String actualReturnDate;   // null if not yet returned
    private double fine;
    private String status;             // ISSUED, RETURNED, OVERDUE, LOST

    // ── For display purposes (joined from other tables) ──────
    private String userName;
    private String equipmentName;

    // ── Full Constructor ─────────────────────────────────────
    public IssueRecord(int issueId, int userId, String equipmentId,
                       String issueDate, String expectedReturnDate,
                       String actualReturnDate, double fine, String status) {
        this.issueId            = issueId;
        this.userId             = userId;
        this.equipmentId        = equipmentId;
        this.issueDate          = issueDate;
        this.expectedReturnDate = expectedReturnDate;
        this.actualReturnDate   = actualReturnDate;
        this.fine               = fine;
        this.status             = status;
    }

    // ── Default Constructor ──────────────────────────────────
    public IssueRecord() {}

    // ── Getters ─────────────────────────────────────────────
    public int    getIssueId()            { return issueId;            }
    public int    getUserId()             { return userId;             }
    public String getEquipmentId()        { return equipmentId;        }
    public String getIssueDate()          { return issueDate;          }
    public String getExpectedReturnDate() { return expectedReturnDate; }
    public String getActualReturnDate()   { return actualReturnDate;   }
    public double getFine()               { return fine;               }
    public String getStatus()             { return status;             }
    public String getUserName()           { return userName;           }
    public String getEquipmentName()      { return equipmentName;      }

    // ── Setters ─────────────────────────────────────────────
    public void setIssueId(int issueId)                       { this.issueId = issueId;                       }
    public void setUserId(int userId)                         { this.userId = userId;                         }
    public void setEquipmentId(String equipmentId)            { this.equipmentId = equipmentId;               }
    public void setIssueDate(String issueDate)                { this.issueDate = issueDate;                   }
    public void setExpectedReturnDate(String expectedReturn)  { this.expectedReturnDate = expectedReturn;     }
    public void setActualReturnDate(String actualReturn)      { this.actualReturnDate = actualReturn;         }
    public void setFine(double fine)                          { this.fine = fine;                             }
    public void setStatus(String status)                      { this.status = status;                         }
    public void setUserName(String userName)                  { this.userName = userName;                     }
    public void setEquipmentName(String equipmentName)        { this.equipmentName = equipmentName;           }

    @Override
    public String toString() {
        return String.format("[Issue#%d] User:%d | Equipment:%s | Issued:%s | Due:%s | Status:%s | Fine:Rs.%.2f",
            issueId, userId, equipmentId, issueDate, expectedReturnDate, status, fine);
    }
}
