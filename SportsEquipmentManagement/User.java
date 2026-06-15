// ============================================================
// User.java
// Model class representing a registered User
// ============================================================

public class User {

    // ── Fields ──────────────────────────────────────────────
    private int    userId;
    private String name;
    private String phone;
    private String email;
    private String department;
    private String password;
    private boolean isLocked;
    private int    failedAttempts;

    // ── Full Constructor ─────────────────────────────────────
    public User(int userId, String name, String phone, String email,
                String department, String password) {
        this.userId     = userId;
        this.name       = name;
        this.phone      = phone;
        this.email      = email;
        this.department = department;
        this.password   = password;
        this.isLocked   = false;
        this.failedAttempts = 0;
    }

    // ── Default Constructor ──────────────────────────────────
    public User() {}

    // ── Getters ─────────────────────────────────────────────
    public int     getUserId()         { return userId;         }
    public String  getName()           { return name;           }
    public String  getPhone()          { return phone;          }
    public String  getEmail()          { return email;          }
    public String  getDepartment()     { return department;     }
    public String  getPassword()       { return password;       }
    public boolean isLocked()          { return isLocked;       }
    public int     getFailedAttempts() { return failedAttempts; }

    // ── Setters ─────────────────────────────────────────────
    public void setUserId(int userId)               { this.userId = userId;               }
    public void setName(String name)                { this.name = name;                   }
    public void setPhone(String phone)              { this.phone = phone;                 }
    public void setEmail(String email)              { this.email = email;                 }
    public void setDepartment(String department)    { this.department = department;       }
    public void setPassword(String password)        { this.password = password;           }
    public void setLocked(boolean locked)           { this.isLocked = locked;             }
    public void setFailedAttempts(int attempts)     { this.failedAttempts = attempts;     }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s | %s",
            userId, name, phone, email, department);
    }
}
