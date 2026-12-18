# Campus Lost & Found Management System

> A professional, production-grade Java Swing desktop application designed for university campuses. Built with pure Core Java (Java 17/21), JDBC, and MySQL Community Server, following a clean MVC-style architecture.

---

## 1. Project Overview

The **Campus Lost & Found Management System** provides a centralized, authenticated platform for university students and administrators to manage misplaced and discovered items across campus.

### Key Objectives
* Provide students with a secure interface to register, sign in, report lost belongings, report found items, search items, and submit ownership verification claims.
* Provide campus security and administration with a dedicated portal to moderate reported belongings and verify claims through a **two-step confidential verification process**.
* Maintain **strict data privacy**: identifying characteristics and private proof submitted by claimants remain confidential and visible **only** to verified administrators.
* Demonstrate core software engineering principles: **Object-Oriented Programming (OOP)**, **Model-View-Controller (MVC) separation**, **JDBC database transactions**, **PreparedStatement injection prevention**, and **BCrypt password security**.

---

## 2. Key Features

### A. Student Portal
* **Registration & Authentication**: Student registration with Student ID, Email, Phone, and BCrypt-hashed password.
* **Interactive Dashboard**: Real-time campus item statistics (Total, Lost, Found, Claimed), quick action buttons, and recently reported belongings.
* **Report Lost Belonging**: Students record missing property specifying name, category dropdown, last seen campus location, date, and description (initial status: `LOST`).
* **Report Found Belonging**: Students record discovered property with found location and date (initial status: `FOUND`).
* **Search & Filter Directory**: Filter items dynamically by keyword/name, category dropdown, location, and status using `PreparedStatement`.
* **My Reports Management**: View personal reports, edit eligible reports, delete unverified reports, or mark a lost belonging as recovered (`FOUND`).
* **Claim Verification Submission**: Submit confidential verification claims for items marked `FOUND` by providing non-public identifying details (e.g., contents, serial numbers, keychains, lock patterns).
* **My Claims Tracking**: Track claim verification statuses (`PENDING`, `APPROVED`, `REJECTED`) and review feedback notes left by administrators.
* **User Profile**: Update profile details and change account passwords securely.

### B. Administrator Portal
* **Pending Claims Verification**: Review claims awaiting verification. Inspect confidential identifying details submitted by claimants.
* **Atomic Claim Approval**: Approving a claim executes a **database transaction** that updates the claim to `APPROVED`, sets the item status to `CLAIMED`, links the reviewing administrator, and rejects any competing pending claims.
* **Claim Rejection**: Rejects claims with custom administrative feedback while keeping the item available in `FOUND` status for other claimants.
* **Campus Items Moderation**: Search, view, and administratively moderate or delete inappropriate item reports.
* **Account & Role Management**: View all registered accounts, filter students, and promote/demote users between `STUDENT` and `ADMIN` roles.
* **Audit History**: Historical audit log of all processed claims.

---

## 3. Technology Stack

| Technology | Purpose |
| :--- | :--- |
| **Java 17 / 21** | Primary programming language (LTS) |
| **Java Swing (javax.swing)** | Graphical User Interface (GUI) desktop components |
| **JDBC (java.sql)** | Direct database communication using `PreparedStatement` & Transactions |
| **MySQL Community Server 8.0 / 8.4 LTS** | Relational database management system |
| **MySQL Connector/J (8.4.0)** | Official JDBC driver for MySQL |
| **jBCrypt (0.4)** | Password hashing algorithm with salted keys |
| **Maven** | Dependency management and build automation |

> **Note**: In compliance with university project specifications, this application strictly avoids heavy external frameworks such as Spring Boot, Hibernate, JPA, or web frameworks, focusing entirely on fundamental Java and relational database concepts.

---

## 4. Project Directory Structure

```text
CampusLostFound/
│
├── pom.xml                               # Maven project dependencies & build configuration
├── README.md                             # Comprehensive project documentation
├── .gitignore                            # Git ignore rules (hides db.properties & build artifacts)
├── run.bat                               # Windows one-click application launcher
├── test.bat                              # Windows one-click automated test runner
│
├── database/
│   ├── schema.sql                        # Complete DDL script creating database and 4 tables
│   ├── seed.sql                          # Standard university item categories
│   └── admin_setup.sql                   # SQL guide for promoting registered users to ADMIN
│
├── lib/
│   ├── mysql-connector-j-8.4.0.jar       # MySQL JDBC Connector
│   └── jbcrypt-0.4.jar                   # BCrypt password hashing library
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── campus/
    │   │           └── lostfound/
    │   │               ├── Main.java                        # Application entry point
    │   │               │
    │   │               ├── config/
    │   │               │   └── DatabaseConnection.java      # JDBC connection factory & error diagnostics
    │   │               │
    │   │               ├── model/
    │   │               │   ├── User.java                    # User entity model (Student / Admin)
    │   │               │   ├── Category.java                # Category entity model
    │   │               │   ├── Item.java                    # Item entity model (Lost, Found, Claimed)
    │   │               │   └── Claim.java                   # Verification claim entity model
    │   │               │
    │   │               ├── dao/
    │   │               │   ├── UserDAO.java                 # User database operations & statistics
    │   │               │   ├── CategoryDAO.java             # Category lookups
    │   │               │   ├── ItemDAO.java                 # Item CRUD, search, and dynamic filtering
    │   │               │   └── ClaimDAO.java                # Claim queries and atomic approval transactions
    │   │               │
    │   │               ├── service/
    │   │               │   ├── AuthService.java             # Authentication, registration, session state
    │   │               │   └── ClaimService.java            # Verification business rules and admin checks
    │   │               │
    │   │               ├── ui/
    │   │               │   ├── UITheme.java                 # Cohesive colors, fonts, and table styling
    │   │               │   ├── LoginFrame.java              # Sign-in window
    │   │               │   ├── RegisterFrame.java           # Student registration form
    │   │               │   ├── MainFrame.java               # Main container with sidebar and header
    │   │               │   ├── DashboardPanel.java          # Metric stat cards and recent items
    │   │               │   ├── ReportItemPanel.java         # Report Lost & Report Found forms
    │   │               │   ├── BrowseItemsPanel.java        # Search, filter, inspect, and claim modal
    │   │               │   ├── MyReportsPanel.java          # View, edit, delete, and mark recovered
    │   │               │   ├── MyClaimsPanel.java           # Student claim tracking & admin notes
    │   │               │   ├── ProfilePanel.java            # Personal info and password updates
    │   │               │   └── AdminPanel.java              # Multi-tab admin control center
    │   │               │
    │   │               └── util/
    │   │                   ├── PasswordUtil.java            # BCrypt hashing and verification
    │   │                   └── ValidationUtil.java          # Input validation helpers
    │   │
    │   └── resources/
    │       ├── db.properties.example                        # Template database properties file
    │       └── db.properties                                # Local database configuration
    │
    └── test/
        └── java/
            └── com/
                └── campus/
                    └── lostfound/
                        └── SystemVerificationRunner.java    # Automated 14-test verification suite
```

---

## 5. Database Architecture

The relational database is named `campus_lost_found` and comprises **four normalized primary tables** engine-backed by InnoDB for ACID transaction safety.

### Entity Relationship Diagram
```text
+------------------+         1:N          +-------------------+
|      users       |--------------------->|       items       |
+------------------+                      +-------------------+
| PK user_id       |                      | PK item_id        |
|    student_id(U) |                      | FK reported_by    |---> users.user_id
|    email (U)     |                      | FK category_id    |---> categories.category_id
|    role          |                      |    item_name      |
+------------------+                      |    status         | (LOST / FOUND / CLAIMED)
         |                                +-------------------+
         |                                          |
         | 1:N (Claimant)                           | 1:N
         |                                          |
         v                                          v
+-------------------------------------------------------------+
|                           claims                            |
+-------------------------------------------------------------+
| PK claim_id                                                 |
| FK item_id          --> items.item_id                       |
| FK claimant_id      --> users.user_id                       |
|    identifying_details (CONFIDENTIAL)                       |
|    claim_status     (PENDING / APPROVED / REJECTED)         |
| FK reviewed_by      --> users.user_id (Nullable)            |
|    admin_note       (Optional reviewer feedback)            |
+-------------------------------------------------------------+
```

### Table Breakdown
1. **`users`**: Stores user authentication credentials, Student IDs, contact details, and system roles (`STUDENT` or `ADMIN`).
2. **`categories`**: Standard item classifications (Electronics, Bags, Keys, ID Cards, Books, Clothing, Accessories, Other).
3. **`items`**: Lost and found records with foreign keys to `users` and `categories`. Supports statuses `LOST`, `FOUND`, and `CLAIMED`.
4. **`claims`**: Verification submissions for found property. Stores confidential identifying information accessible solely to administrators.

---

## 6. Installation & Setup Guide

### Step 1: Software Prerequisites
Ensure the following are installed on your Windows machine:
1. **Java JDK 17 or JDK 21** (e.g., Eclipse Adoptium Temurin or Oracle JDK).
   * Verify via command line:
     ```cmd
     java -version
     ```
2. **MySQL Server 8.0 or 8.4 LTS**.
   * Verify that the Windows MySQL service is running (`MySQL80`).
3. **MySQL Workbench** or MySQL CLI.

---

### Step 2: Initialize Database and Tables
1. Open **MySQL Workbench** and connect to your local MySQL instance (`localhost:3306`).
2. Open and execute the schema initialization script:
   ```cmd
   database/schema.sql
   ```
   *This creates the `campus_lost_found` database and all 4 tables with foreign key constraints and indexes.*
3. Open and execute the seed data script:
   ```cmd
   database/seed.sql
   ```
   *This inserts the 8 standardized item categories.*

Alternatively, execute via PowerShell or Command Prompt:
```powershell
Get-Content "database/schema.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
Get-Content "database/seed.sql"   | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
```

---

### Step 3: Configure Database Credentials
In `src/main/resources/db.properties`, specify your local MySQL username and password:
```properties
db.url=jdbc:mysql://localhost:3306/campus_lost_found?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
db.user=root
db.password=root
```
*(Replace `root` with your MySQL password if different).*

---

### Step 4: Running the Application

#### Option A: One-Click Windows Launcher
Double-click `run.bat` located in the project root directory.

#### Option B: Run via Maven
```cmd
mvn clean compile exec:java
```

#### Option C: Run directly using Java CLI
```cmd
javac -encoding UTF-8 -cp "lib/*;src/main/resources" -d target/classes src/main/java/com/campus/lostfound/**/*.java
java -cp "lib/*;target/classes;src/main/resources" com.campus.lostfound.Main
```

#### Option D: In IntelliJ IDEA or Eclipse
1. Open IntelliJ IDEA or Eclipse.
2. Select **File > Open** and choose the `Lost&Found` project directory.
3. Allow the IDE to recognize the `pom.xml` Maven project.
4. Set the Project SDK to **Java 17** or **Java 21**.
5. Locate `src/main/java/com/campus/lostfound/Main.java`, right-click and select **Run 'Main.main()'**.

---

## 7. Creating Your First Administrator Account

To preserve role segregation, all new registrations via the application form receive the `STUDENT` role by default.

To promote an account to `ADMIN`:
1. Launch the application and click **"Register New Student Account"**.
2. Register an account with your university email (e.g., `admin@campus.edu`).
3. Open MySQL Workbench or MySQL CLI and run:
   ```sql
   USE campus_lost_found;

   UPDATE users
   SET role = 'ADMIN'
   WHERE email = 'admin@campus.edu';
   ```
4. Log in with `admin@campus.edu`. The sidebar will automatically display the **"Admin Control Panel"** with elevated privileges.

---

## 8. Manual Demonstration Testing Checklist

Use this checklist during your faculty project demonstration:

| Test # | Workflow Test Scenario | Expected Result | Verified |
| :---: | :--- | :--- | :---: |
| **TEST 1** | Register a new student account | Account created with role `STUDENT`; duplicate emails or IDs are rejected with clean validation messages. | **PASS** |
| **TEST 2** | Login with valid credentials | User dashboard loads with personal greeting, statistics cards, and recent items. | **PASS** |
| **TEST 3** | Login with incorrect password | Informative error dialog: *"Invalid password. Please check your credentials."* No crash. | **PASS** |
| **TEST 4** | Report a lost belonging | Record inserted into MySQL with status `LOST` and tied to the student's `user_id`. | **PASS** |
| **TEST 5** | Report a found belonging | Record inserted into MySQL with status `FOUND`. Appears on public directory. | **PASS** |
| **TEST 6** | Search by item name | Filter dynamically retrieves matching items using SQL `LIKE` with PreparedStatement. | **PASS** |
| **TEST 7** | Filter by category and status | Table updates to display items meeting the combined criteria. | **PASS** |
| **TEST 8** | Edit / Delete own report | Student edits details or deletes unverified report. Claimed items are locked against edits/deletions. | **PASS** |
| **TEST 9** | Submit verification claim | Student enters private identifying details for a `FOUND` item. Stored as `PENDING`. | **PASS** |
| **TEST 10** | Administrator login | System detects `ADMIN` role, reveals the **Administration** sidebar section and badge. | **PASS** |
| **TEST 11** | Approve claim (Atomic Transaction) | Admin inspects private details and approves claim. Claim becomes `APPROVED`, item becomes `CLAIMED`, competing claims are rejected. | **PASS** |
| **TEST 12** | Reject claim | Claim marked `REJECTED` with admin feedback note. Item remains `FOUND` for other claimants. | **PASS** |
| **TEST 13** | Role-based access control | Students cannot access `AdminPanel` or execute administrative approval methods. | **PASS** |
| **TEST 14** | Data persistence check | Restarting the application retains all database records, claims, and role assignments. | **PASS** |

### Automated Test Runner
You can run all 14 tests programmatically at any time:
* Double-click `test.bat`, or
* Run via command line:
  ```cmd
  java -cp "lib/*;target/classes;target/test-classes;src/main/resources" com.campus.lostfound.SystemVerificationRunner
  ```

---

## 9. Academic Viva & Demonstration Talking Points

When presenting this project to faculty members, highlight the following design decisions:

1. **Model-View-Controller (MVC) Separation**:
   * **Model** (`com.campus.lostfound.model`): Encapsulates entity state and validation rules.
   * **View** (`com.campus.lostfound.ui`): Pure Java Swing components presenting information cleanly without direct SQL queries.
   * **Controller / DAO / Service** (`com.campus.lostfound.dao`, `service`): Isolates database communication, transaction boundaries, and business logic.
2. **Object-Oriented Programming (OOP) Principles**:
   * **Encapsulation**: Private fields accessed through public getters and setters with validation.
   * **Polymorphism**: Standardized `JComponent` rendering and custom `DefaultTableCellRenderer` implementations.
   * **Single Responsibility Principle**: Separate DAOs handle distinct database tables.
3. **Database Security & Injection Prevention**:
   * All dynamic SQL queries utilize `java.sql.PreparedStatement` with parameterized placeholders (`?`). String concatenation is strictly prohibited.
4. **Password Cryptography**:
   * Passwords are never stored in plaintext. Passwords are salted and hashed using `jBCrypt` (12 rounds of Key Stretching).
5. **ACID Transactions in Claim Verification**:
   * Approving a claim requires updating both the `claims` table and the `items` table atomically. By setting `connection.setAutoCommit(false)`, the application ensures that either both records update successfully, or both rollback in case of an error.
6. **Relational Integrity & Foreign Keys**:
   * Foreign keys link `items.reported_by` to `users.user_id` and `claims.item_id` to `items.item_id` with `ON DELETE CASCADE` to prevent orphaned child records.

