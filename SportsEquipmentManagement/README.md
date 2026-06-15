# Sports Equipment Issue & Return Management System

## Technology Stack
- **Java** (OOP, Exception Handling, Modular Design)
- **JDBC** (PreparedStatement throughout)
- **MySQL** (Relational database)
- **Console Application**

---

## Project Structure

```
SportsEquipmentManagement/
├── Main.java           ← Application entry point
├── DBConnection.java   ← MySQL connection (Singleton)
├── AdminLogin.java     ← Admin authentication + lockout
├── UserLogin.java      ← User authentication + lockout
├── AdminMenu.java      ← Full admin dashboard (16 options)
├── UserMenu.java       ← User dashboard (7 options)
├── Equipment.java      ← Equipment model (POJO)
├── EquipmentDAO.java   ← Equipment DB operations (CRUD)
├── User.java           ← User model (POJO)
├── UserDAO.java        ← User DB operations (CRUD)
├── IssueRecord.java    ← Issue record model (POJO)
├── IssueDAO.java       ← Issue & return DB operations
├── Validation.java     ← All input validations
├── Report.java         ← Admin summary reports
├── FineCalculator.java ← Fine calculation (Rs.50/day)
├── SQL.sql             ← Complete MySQL schema + sample data
├── ER_Diagram.png      ← Entity Relationship Diagram (PNG)
└── ER_Diagram.md       ← Mermaid + Text ER Diagram
```

---

## Setup Instructions

### Step 1 – MySQL Setup
```sql
-- Run in MySQL Workbench or CLI:
source /path/to/SQL.sql
```
Or copy-paste the contents of `SQL.sql` into MySQL.

### Step 2 – Configure DB Connection
Edit `DBConnection.java`:
```java
private static final String URL      = "jdbc:mysql://localhost:3306/sports_equipment_db";
private static final String USER     = "root";       // ← Your MySQL username
private static final String PASSWORD = "";           // ← Your MySQL password
```

### Step 3 – Add JDBC Driver
Download `mysql-connector-java-X.X.X.jar` and add to classpath.

### Step 4 – Compile
```bash
cd SportsEquipmentManagement
javac -cp ".;mysql-connector-java.jar" *.java       # Windows
javac -cp ".:mysql-connector-java.jar" *.java       # Linux/Mac
```

### Step 5 – Run
```bash
java -cp ".;mysql-connector-java.jar" Main          # Windows
java -cp ".:mysql-connector-java.jar" Main          # Linux/Mac
```

---

## Default Credentials

### Admin Accounts
| Username   | Password   |
|------------|------------|
| admin      | admin123   |
| superadmin | super@123  |

### User Accounts (email login)
| Email                | Password |
|----------------------|----------|
| arjun@college.edu    | pass1234 |
| priya@college.edu    | pass1234 |
| ravi@college.edu     | pass1234 |
| sneha@college.edu    | pass1234 |
| mohan@college.edu    | pass1234 |

---

## Sample Console Output

```
╔══════════════════════════════════════════════════════════════╗
║                                                              ║
║      SPORTS EQUIPMENT ISSUE & RETURN MANAGEMENT SYSTEM       ║
║                                                              ║
║                  Powered by Java + MySQL                     ║
║                                                              ║
╠══════════════════════════════════════════════════════════════╣
║    Please select your login type:                            ║
║      1.  Admin Login                                         ║
║      2.  User Login                                          ║
║      0.  Exit                                                ║
╚══════════════════════════════════════════════════════════════╝
  Select login type: 2

╔══════════════════════════════════════════════════════╗
║  USER LOGIN                                          ║
╚══════════════════════════════════════════════════════╝
  Email   : arjun@college.edu
  Password: ********

  ✔  Welcome, Arjun Sharma! Login successful.

╔══════════════════════════════════════════════════════╗
║  Welcome: Arjun Sharma                               ║
║  Currently Issued: 0 item(s)                         ║
╠══════════════════════════════════════════════════════╣
║   1.  View Available Equipment                       ║
║   2.  Search Equipment                               ║
║   3.  Request Equipment Issue                        ║
║   4.  Return Equipment                               ║
...
  Enter choice: 3

  --- Available Equipment ---
┌────────┬───────────────────────┬───────────────┬─────────────┬─────┬──────┬─...
│ ID     │ Name                  │ Category      │ Brand       │ Qty │ Avail│ ...
├────────┼───────────────────────┼───────────────┼─────────────┼─────┼──────┼─...
│ EQ001  │ Cricket Bat           │ Cricket       │ SS          │  10 │    8 │ ...
│ EQ003  │ Badminton Racket      │ Badminton     │ Yonex       │  20 │   18 │ ...
...
  Enter Equipment ID to issue: EQ003
  Expected Return Date (yyyy-MM-dd): 2024-02-15

  Equipment : Badminton Racket
  Issue Date: 2024-01-25
  Return By : 2024-02-15

  Confirm issue? (y/n): y
  ✔  Equipment issued successfully!
  Return by: 2024-02-15 to avoid fine.
```

---

## Fine Calculation

| Scenario | Fine |
|---|---|
| Returned on or before due date | Rs. 0 |
| Returned 3 days late | Rs. 150 |
| Returned 8 days late | Rs. 400 |

**Formula:** Fine = Rs.50 × (Actual Return Date − Expected Return Date)

---

## Validation Rules

| Field | Rule |
|---|---|
| Name | Letters and spaces only |
| Phone | Exactly 10 digits |
| Email | Valid format (user@domain.ext) |
| Password | Minimum 8 characters |
| Equipment Name | Letters and spaces only |
| Quantity | Positive integer > 0 |
| Purchase Date | Not a future date, yyyy-MM-dd |
| Equipment ID | Unique, non-empty |
| Menu Input | Integer only, within valid range |

---

## Security Features
- Maximum 3 login attempts for both Admin and User
- Account locked after 3 failed attempts
- Failed attempt counter resets on successful login
- Admin can only be unlocked via database

---

## Test Cases

| Test | Expected Result |
|---|---|
| Admin login with correct credentials | Login successful |
| Admin login with wrong password 3 times | Account locked |
| Add equipment with duplicate ID | Rejected with error message |
| Add equipment with future purchase date | Rejected |
| Issue equipment with 0 available | Rejected |
| Issue same equipment twice by same user | Rejected (duplicate) |
| Issue beyond limit (3 items) | Rejected with message |
| Return with 5 days overdue | Fine = Rs.250 shown |
| Return equipment not issued by user | Rejected |
| Register user with duplicate email | Rejected |
| Register user with 9-digit phone | Rejected |
