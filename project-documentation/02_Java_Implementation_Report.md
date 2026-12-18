# JAVA PROGRAMMING AND OBJECT-ORIENTED IMPLEMENTATION OF CAMPUS LOST & FOUND MANAGEMENT SYSTEM

**Document Code:** JAVA-OOP-02  
**Project Title:** Campus Lost & Found Management System  
**Academic Module:** Java Programming and Object-Oriented Software Engineering  
**Implementation Platform:** Java SE 17 (LTS), Java Swing, JDBC, MySQL Server 8.4 LTS  
**Target Repository:** `Lost&Found`  

---

## 1. Introduction to Java

### 1.1 What is Java?
Java is a high-level, class-based, object-oriented, strictly typed programming language developed originally by Sun Microsystems (now Oracle Corporation). Java was designed around the guiding philosophy: *"Write Once, Run Anywhere"* (WORA). Rather than compiling directly into machine code targeted at a specific central processing unit (CPU) architecture, Java source code (`.java`) is compiled into an intermediate binary format called **bytecode** (`.class`).

### 1.2 Core Features of the Java Language
The implementation of the Campus Lost & Found Management System leverages several structural features of Java:
- **Object-Oriented:** Everything in the application (except primitives) is encapsulated inside classes modeling domain entities, business services, database access routines, or GUI components.
- **Platform Independence:** The compiled `.jar` executable runs identically across operating systems (Windows, macOS, Linux) without recompilation.
- **Automatic Garbage Collection:** Java manages memory dynamically, allocating heap memory for items, claims, and graphical components, and releasing unreachable objects automatically to avoid manual memory leaks.
- **Robust Exception Handling:** Strongly typed compile-time checked exceptions (`SQLException`, `ClassNotFoundException`) and runtime unchecked exceptions (`IllegalArgumentException`, `IllegalStateException`) enforce error handling at system boundaries.
- **Rich Standard API:** The application uses Java's built-in GUI library (`javax.swing`, `java.awt`), relational database connectivity (`java.sql`), and collection framework (`java.util`).

### 1.3 JVM, JRE, and JDK Architecture
Understanding the distinction between Java's development and execution tiers is essential:
- **Java Development Kit (JDK):** The complete software development package required to write and compile Java applications. It contains the compiler (`javac`), runtime tools (`jar`, `javadoc`), and the Java Runtime Environment. This project is built against **JDK 17 (LTS)**.
- **Java Runtime Environment (JRE):** The execution bundle containing the core class libraries and the virtual machine.
- **Java Virtual Machine (JVM):** The abstract computing machine that executes compiled Java bytecode. The JVM loads `.class` files, verifies bytecode safety, manages heap and stack memory, and converts bytecode into native machine instructions via the Just-In-Time (JIT) compiler.

```
+-----------------------------------------------------------------------------------+
| JDK (Java Development Kit) - Version 17 LTS                                       |
|  [javac Compiler]   [javadoc]   [jar Packager]   [Development & Debug Tools]      |
|  +-----------------------------------------------------------------------------+  |
|  | JRE (Java Runtime Environment)                                              |  |
|  |  +-------------------------------------+  +------------------------------+  |  |
|  |  | Java Standard Class Libraries       |  | JVM (Java Virtual Machine)   |  |  |
|  |  |  - java.lang, java.util, java.io    |  |  - ClassLoader Subsystem     |  |  |
|  |  |  - java.sql (JDBC API)              |  |  - Heap & Stack Memory       |  |  |
|  |  |  - javax.swing, java.awt (GUI)      |  |  - JIT Compiler & GC Engine  |  |  |
|  |  +-------------------------------------+  +------------------------------+  |  |
|  +-----------------------------------------------------------------------------+  |
+-----------------------------------------------------------------------------------+
```

### 1.4 Why Java Was Selected for This Project
Java was selected as the implementation language for the Campus Lost & Found Management System for several specific academic and practical reasons:
1. **Academic Clarity:** Pure Java with Swing and JDBC provides an unobstructed environment to demonstrate fundamental software engineering principles—Object-Oriented Programming (OOP), Model-View-Controller (MVC) architecture, and database transaction control—without framework abstraction (such as Spring Boot or Hibernate).
2. **Native Cross-Platform Desktop GUI:** Java Swing enables the deployment of a desktop client on university administrative workstations and student computer labs without requiring external web servers or client browser configurations.
3. **Enterprise Database Connectivity:** Java's standard JDBC API (`java.sql`) provides standardized, low-level control over database connections, SQL parameterization, transaction lifecycles, and rollback operations.

---

## 2. Java Development Environment

The project environment is specified in the build configuration:

| Component / Tool | Version / Specification | Verification Source |
| :--- | :--- | :--- |
| **Java Platform** | Java Standard Edition 17 (LTS) | `pom.xml` (`<maven.compiler.release>17</maven.compiler.release>`) |
| **Java Language Level** | JDK 17 (supports record patterns, switch expressions) | `pom.xml` (`<maven.compiler.source>17</maven.compiler.source>`) |
| **Character Encoding** | UTF-8 | `pom.xml` (`<project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>`) |
| **Build Automation** | Apache Maven 3.x with Maven Wrapper (`mvnw`, `mvnw.cmd`) | Root project configuration files |
| **Compiler Plugin** | `maven-compiler-plugin` version 3.11.0 | `pom.xml` plugin declaration |
| **Execution Plugin** | `exec-maven-plugin` version 3.1.0 (Main: `com.campus.lostfound.Main`) | `pom.xml` plugin declaration |
| **Packaging Plugin** | `maven-jar-plugin` version 3.3.0 | `pom.xml` plugin declaration |
| **Dependency Plugin** | `maven-dependency-plugin` version 3.6.0 | `pom.xml` (Copies JARs to `target/lib`) |
| **Database Connector** | MySQL Connector/J 8.4.0 (`com.mysql:mysql-connector-j`) | `pom.xml` dependency & `lib/` directory |
| **Cryptographic Library** | jBCrypt 0.4 (`org.mindrot:jbcrypt`) | `pom.xml` dependency & `lib/` directory |
| **Database Engine** | MySQL Server 8.0+ / 8.4 LTS (InnoDB Engine) | `database/schema.sql` |
| **Database Tool** | MySQL Workbench 8.0+ | Project configuration documentation |
| **Recommended IDE** | IntelliJ IDEA / Eclipse IDE | Multi-platform IDE project structure |

---

## 3. Application Architecture

The application adopts a **Layered Architecture** with **Model-View-Controller (MVC)** and **Data Access Object (DAO)** patterns. It separates concerns by segregating database persistence, business rules, presentation logic, and state models into discrete packages under `com.campus.lostfound`.

```mermaid
graph TD
    subgraph View ["Presentation Layer (com.campus.lostfound.ui)"]
        MF[MainFrame]
        LF[LoginFrame]
        RF[RegisterFrame]
        DP[DashboardPanel]
        BP[BrowseItemsPanel]
        RIP[ReportItemPanel]
        MRP[MyReportsPanel]
        MCP[MyClaimsPanel]
        PP[ProfilePanel]
        AP[AdminPanel]
        UT[UITheme]
    end

    subgraph Service ["Service / Business Logic Layer (com.campus.lostfound.service)"]
        AS[AuthService]
        CS[ClaimService]
    end

    subgraph DAO ["Data Access Layer (com.campus.lostfound.dao)"]
        UDAO[UserDAO]
        IDAO[ItemDAO]
        CDAO[CategoryDAO]
        CLDAO[ClaimDAO]
    end

    subgraph Model ["Domain Model Layer (com.campus.lostfound.model)"]
        U[User]
        I[Item]
        C[Category]
        CL[Claim]
    end

    subgraph Util ["Utility & Config Layer (com.campus.lostfound.util & config)"]
        DBC[DatabaseConnection]
        PU[PasswordUtil]
        VU[ValidationUtil]
    end

    subgraph Storage ["Persistent Database Engine"]
        MDB[(MySQL 8.4 LTS Database: campus_lost_found)]
    end

    %% Interactions
    LF --> AS
    RF --> AS
    MF --> AS
    MF --> CS
    DP --> IDAO
    DP --> UDAO
    DP --> CLDAO
    BP --> IDAO
    BP --> CDAO
    BP --> CS
    RIP --> IDAO
    RIP --> CDAO
    MRP --> IDAO
    MCP --> CLDAO
    PP --> AS
    AP --> CLDAO
    AP --> IDAO
    AP --> UDAO
    AP --> CS

    AS --> UDAO
    AS --> PU
    AS --> VU
    CS --> CLDAO
    CS --> IDAO
    CS --> VU

    UDAO --> DBC
    IDAO --> DBC
    CDAO --> DBC
    CLDAO --> DBC

    UDAO -. creates/reads .-> U
    IDAO -. creates/reads .-> I
    CDAO -. creates/reads .-> C
    CLDAO -. creates/reads .-> CL

    DBC -->|JDBC TCP/IP Port 3306| MDB
```

### Package Organization and Architectural Responsibilities

1. **`com.campus.lostfound` (Entry Point):**
   Contains `Main.java`, which applies Swing UI aesthetic themes, verifies database accessibility via `DatabaseConnection.testConnection()`, and displays the initial `LoginFrame`.
2. **`com.campus.lostfound.model` (Model Layer):**
   Encapsulates plain Java domain entities (`User`, `Category`, `Item`, `Claim`). These classes maintain state, enforce basic data validation, and provide getters and setters without database knowledge.
3. **`com.campus.lostfound.dao` (Data Access Object Layer):**
   Encapsulates all direct JDBC interactions (`PreparedStatement`, `ResultSet`, connection lifecycle management). Each DAO class maps to a primary database table (`UserDAO` $\rightarrow$ `users`, `ItemDAO` $\rightarrow$ `items`, `CategoryDAO` $\rightarrow$ `categories`, `ClaimDAO` $\rightarrow$ `claims`).
4. **`com.campus.lostfound.service` (Business Logic / Controller Layer):**
   Orchestrates business workflows, coordinates multiple DAOs, enforces role-based authorization, validates business rules, and manages session state.
   - `AuthService`: Manages user registration, BCrypt password verification, session state (`currentUser`), and profile edits.
   - `ClaimService`: Enforces verification rules (e.g., only `FOUND` items are claimable; self-claiming is blocked; duplicate pending claims are prevented) and restricts claim approval/rejection to administrators.
5. **`com.campus.lostfound.ui` (View / Presentation Layer):**
   Implements graphical desktop components using Java Swing (`JFrame`, `JPanel`, `JTable`). View components capture user actions and delegate processing to service or DAO layers, repainting upon return.
6. **`com.campus.lostfound.config` & `com.campus.lostfound.util` (Infrastructure Layer):**
   - `DatabaseConnection`: Factory managing JDBC connections, reading credentials from `db.properties`.
   - `PasswordUtil`: BCrypt hashing and verification.
   - `ValidationUtil`: Regular expression validation for email, phone numbers, student IDs, and passwords.

---

## 4. Object-Oriented Programming (OOP) Concepts

This section explains how the four foundational pillars of Object-Oriented Programming are implemented in the project.

### 4.1 Encapsulation

**Encapsulation** is the bundling of data attributes and the methods that operate on them within a single class, while restricting direct access to internal components from outside the class boundary.

#### Implementation in the Codebase
All model entities (`User`, `Item`, `Category`, `Claim`) encapsulate their fields as `private`. External classes can only access or modify fields via public getters and setters.

```java
// From src/main/java/com/campus/lostfound/model/User.java
public class User {
    private int userId;
    private String fullName;
    private String studentId;
    private String email;
    private String phone;
    private String passwordHash;
    private String role; // "STUDENT" or "ADMIN"
    private Timestamp createdAt;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // Encapsulated business helper method
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }
}
```

#### Encapsulation in Service and Connection Singletons
The `DatabaseConnection` class protects its connection credentials as private static fields, exposing only the controlled factory method `getConnection()`:
```java
// From src/main/java/com/campus/lostfound/config/DatabaseConnection.java
private static String dbUrl;
private static String dbUser;
private static String dbPassword;

public static Connection getConnection() throws SQLException {
    // Validates initialization before providing connection
    return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
}
```

---

### 4.2 Inheritance

**Inheritance** is the mechanism by which a subclass acquires properties and behaviors from a superclass, fostering code reuse and establishing an *is-a* taxonomic hierarchy.

#### Implementation in the Codebase
Inheritance is primarily utilized within the Presentation Layer, where application classes extend Java Swing standard framework classes.

1. **`MainFrame extends JFrame`:**
   `MainFrame`, `LoginFrame`, and `RegisterFrame` inherit all window management behaviors (resizing, title bars, layout managers, close operations, visibility controls) from `javax.swing.JFrame`.
2. **`BrowseItemsPanel extends JPanel`:**
   All view modules (`DashboardPanel`, `BrowseItemsPanel`, `ReportItemPanel`, `MyReportsPanel`, `MyClaimsPanel`, `ProfilePanel`, `AdminPanel`) extend `javax.swing.JPanel`. They inherit container rendering, event dispatching, and border styling capabilities.
3. **`DefaultTableCellRenderer` Inheritance in `UITheme`:**
   Custom cell renderers inherit from `DefaultTableCellRenderer` to override visual display of table cells based on status values:
   ```java
   // From src/main/java/com/campus/lostfound/ui/UITheme.java
   public static class StatusCellRenderer extends DefaultTableCellRenderer {
       @Override
       public Component getTableCellRendererComponent(JTable table, Object value,
                                                      boolean isSelected, boolean hasFocus,
                                                      int row, int column) {
           Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
           String status = value != null ? value.toString() : "";
           if ("LOST".equalsIgnoreCase(status)) {
               c.setForeground(DANGER);
           } else if ("FOUND".equalsIgnoreCase(status)) {
               c.setForeground(SUCCESS);
           } else if ("CLAIMED".equalsIgnoreCase(status)) {
               c.setForeground(TEXT_MUTED);
           }
           return c;
       }
   }
   ```

---

### 4.3 Polymorphism

**Polymorphism** allows objects of different classes to respond to the same method call in class-specific ways, via **Method Overriding** (runtime polymorphism) and **Method Overloading** (compile-time polymorphism).

#### A. Method Overriding (Runtime Dynamic Binding)
1. **`Category.java` overrides standard Object methods:**
   ```java
   // From src/main/java/com/campus/lostfound/model/Category.java
   @Override
   public String toString() {
       return categoryName; // Used by JComboBox to display category name directly
   }

   @Override
   public boolean equals(Object o) {
       if (this == o) return true;
       if (!(o instanceof Category category)) return false;
       return categoryId == category.categoryId;
   }

   @Override
   public int hashCode() {
       return Objects.hash(categoryId);
   }
   ```
   Overriding `toString()` allows `JComboBox<Category>` to display the `categoryName` on screen while storing the underlying object.
2. **`DefaultTableModel` anonymous class overriding:**
   In `BrowseItemsPanel.java`, `isCellEditable` is overridden to prevent direct user editing of table cells:
   ```java
   tableModel = new DefaultTableModel(columns, 0) {
       @Override
       public boolean isCellEditable(int row, int col) {
           return false; // Cell editing disabled across all table cells
       }
   };
   ```

#### B. Method Overloading (Compile-Time Polymorphism)
Method overloading provides multiple constructors or methods with identical names but differing parameter signatures.
```java
// From src/main/java/com/campus/lostfound/model/User.java
public User() {
    // Default no-argument constructor for reflection/mapping
}

public User(String fullName, String studentId, String email, String phone, String passwordHash, String role) {
    // Overloaded constructor for registration creation
    this.fullName = fullName;
    this.studentId = studentId;
    this.email = email;
    this.phone = phone;
    this.passwordHash = passwordHash;
    this.role = role;
}

public User(int userId, String fullName, String studentId, String email, String phone, 
            String passwordHash, String role, Timestamp createdAt) {
    // Overloaded constructor for complete database retrieval mapping
    this(fullName, studentId, email, phone, passwordHash, role);
    this.userId = userId;
    this.createdAt = createdAt;
}
```

---

### 4.4 Abstraction

**Abstraction** focuses on exposing essential interfaces while hiding internal implementation mechanics.

#### Implementation in the Codebase
1. **Separation of Architectural Layers:**
   The presentation views (`BrowseItemsPanel`) interact with data through abstract method signatures such as `itemDAO.searchAndFilterItems(...)` without needing to know:
   - What SQL syntax is constructed.
   - How connection pooling or TCP sockets are opened.
   - Whether the underlying storage engine is MySQL, PostgreSQL, or SQLite.
2. **Interface Abstraction via Java Collections:**
   DAOs declare their method return types using the abstract interface `java.util.List<Item>` rather than the concrete implementation `java.util.ArrayList<Item>`:
   ```java
   public List<Item> getAllItems() throws SQLException { ... }
   public List<User> getAllUsers() throws SQLException { ... }
   ```
   This adheres to the design principle of *programming to an interface, not an implementation*.

---

## 5. Java Classes and Their Responsibilities

The following table documents the core classes in the codebase.

| Class Name | Full Package | Structural Role | Primary Responsibilities & Key Methods |
| :--- | :--- | :--- | :--- |
| **`Main`** | `com.campus.lostfound` | Application Entry Point | Launches desktop app; calls `UITheme.setupLookAndFeel()`, checks `DatabaseConnection.testConnection()`, instantiates `LoginFrame`. |
| **`DatabaseConnection`** | `com.campus.lostfound.config` | JDBC Factory & Config | Loads credentials from `db.properties`; registers MySQL driver; provides `getConnection()`, `testConnection()`, `buildFriendlyErrorMessage()`. |
| **`User`** | `com.campus.lostfound.model` | Domain Model Entity | Encapsulates student and admin user accounts (`userId`, `fullName`, `studentId`, `email`, `phone`, `passwordHash`, `role`). Methods: `isAdmin()`. |
| **`Category`** | `com.campus.lostfound.model` | Domain Model Entity | Represents standard category classifications (`categoryId`, `categoryName`). Overrides: `toString()`, `equals()`, `hashCode()`. |
| **`Item`** | `com.campus.lostfound.model` | Domain Model Entity | Models lost, found, and claimed belongings. Stores core attributes and joined display fields (`categoryName`, `reporterName`). Methods: `isFound()`, `isLost()`. |
| **`Claim`** | `com.campus.lostfound.model` | Domain Model Entity | Models ownership verification claims. Holds confidential `identifyingDetails`, `claimStatus`, `adminNote`, reviewer IDs. Methods: `isPending()`. |
| **`UserDAO`** | `com.campus.lostfound.dao` | Data Access Object | Manages CRUD for `users` table via JDBC. Methods: `createUser()`, `getUserById()`, `getUserByEmailOrStudentId()`, `isEmailTaken()`, `getAllUsers()`. |
| **`CategoryDAO`** | `com.campus.lostfound.dao` | Data Access Object | Reads standardized categories from database. Methods: `getAllCategories()`, `getCategoryById()`, `getCategoryByName()`. |
| **`ItemDAO`** | `com.campus.lostfound.dao` | Data Access Object | Performs CRUD and dynamic multi-criteria search on `items` table. Methods: `createItem()`, `getItemById()`, `searchAndFilterItems()`, `getStatistics()`. |
| **`ClaimDAO`** | `com.campus.lostfound.dao` | Data Access Object | Manages claim submission and transactional approval. Methods: `createClaim()`, `getPendingClaims()`, `approveClaimTransaction()`, `rejectClaim()`. |
| **`AuthService`** | `com.campus.lostfound.service` | Business Service (Singleton) | Enforces registration validation, BCrypt password matching, profile updates, and active session management (`currentUser`). |
| **`ClaimService`** | `com.campus.lostfound.service` | Business Service (Singleton) | Enforces claim eligibility rules (FOUND-only, no self-claiming, duplicate prevention) and administrator verification authority. |
| **`UITheme`** | `com.campus.lostfound.ui` | Design & Component Factory | Defines unified color palettes, typography, card panel styling, button styling, and JTable renderers. |
| **`LoginFrame`** | `com.campus.lostfound.ui` | Top-Level Window (`JFrame`) | Student and admin sign-in form; captures identifier and password; handles login submission via `AuthService`. |
| **`RegisterFrame`** | `com.campus.lostfound.ui` | Top-Level Window (`JFrame`) | Student account registration form; validates fields; displays registration errors; invokes `AuthService.register()`. |
| **`MainFrame`** | `com.campus.lostfound.ui` | Top-Level Window (`JFrame`) | Main desktop shell containing header, sidebar navigation, dynamic `CardLayout` content container, and sign-out handler. |
| **`DashboardPanel`** | `com.campus.lostfound.ui` | View Panel (`JPanel`) | Displays welcome banner, statistics cards (Total, Lost, Found, Claimed), and recent activity table. |
| **`BrowseItemsPanel`** | `com.campus.lostfound.ui` | View Panel (`JPanel`) | Search and filtering interface for public directory; contains `JTable`, full details dialog, and claim submission modal. |
| **`ReportItemPanel`** | `com.campus.lostfound.ui` | View Panel (`JPanel`) | Form for submitting `LOST` or `FOUND` item reports with category dropdown, location, date, and description fields. |
| **`MyReportsPanel`** | `com.campus.lostfound.ui` | View Panel (`JPanel`) | Student personal reports management; supports editing, deleting unverified reports, and marking lost items as found. |
| **`MyClaimsPanel`** | `com.campus.lostfound.ui` | View Panel (`JPanel`) | Displays student claim tracking table with statuses (`PENDING`, `APPROVED`, `REJECTED`) and administrator feedback notes. |
| **`ProfilePanel`** | `com.campus.lostfound.ui` | View Panel (`JPanel`) | Profile management; allows editing full name and phone number, and changing passwords. |
| **`AdminPanel`** | `com.campus.lostfound.ui` | View Panel (`JPanel`) | Multi-tab administrator control center for claim verification, private details inspection, item moderation, and user management. |
| **`PasswordUtil`** | `com.campus.lostfound.util` | Cryptographic Utility | Encapsulates jBCrypt operations: `hashPassword()` with 12 rounds of salt, and `checkPassword()`. |
| **`ValidationUtil`** | `com.campus.lostfound.util` | Input Validation Utility | Provides regular expression validation methods for email, phone numbers, student IDs, and passwords. |
| **`SystemVerificationRunner`** | `com.campus.lostfound` | Automated Test Suite | Automated verification runner containing all 14 end-to-end integration test scenarios. |

---

## 6. Java Swing GUI Implementation

The graphical user interface is built with Java Swing (`javax.swing.*`) and Abstract Window Toolkit (`java.awt.*`).

### 6.1 Swing Components Utilized

| Swing Component | Concrete Usage in Application |
| :--- | :--- |
| **`JFrame`** | Primary top-level application windows: `MainFrame`, `LoginFrame`, `RegisterFrame`. |
| **`JPanel`** | Structural containers, module screens (`DashboardPanel`, `BrowseItemsPanel`), card containers, and toolbars. |
| **`JLabel`** | Headings, status badges, statistical metric counters, and input field labels. |
| **`JButton`** | Form submissions, navigation sidebar buttons, claim approvals, and filters. |
| **`JTextField`** | Single-line text input fields (item name, location, email, student ID, search bars). |
| **`JPasswordField`** | Masked password entry fields in login, registration, and profile change forms. |
| **`JTextArea`** | Multi-line text input for item descriptions and confidential claim identifying details. |
| **`JComboBox<E>`** | Dropdown selection components for item categories and status filters. |
| **`JTable`** | Tabular display of item records, claims queues, and user directories. |
| **`JScrollPane`** | Scrollable viewports wrapping tables and multi-line text areas. |
| **`JOptionPane`** | Modal dialog boxes displaying error alerts, success confirmations, and approval prompts. |
| **`JTabbedPane`** | Multi-tab container in `AdminPanel` dividing administrative workflows. |

### 6.2 Layout Managers
The project combines multiple layout managers to achieve responsive UI layouts:
- **`CardLayout`:** Used in `MainFrame.java` to switch between module panels (`DASHBOARD`, `BROWSE`, `REPORT_LOST`, `REPORT_FOUND`, `MY_REPORTS`, `MY_CLAIMS`, `PROFILE`, `ADMIN`) without reloading top-level windows.
- **`BorderLayout`:** Used in `MainFrame` (NORTH: Header, WEST: Sidebar, CENTER: Content) and in panel headers and table cards.
- **`GridBagLayout`:** Used in `ReportItemPanel`, `LoginFrame`, and filter bars for aligned form grid layouts.
- **`BoxLayout`:** Used in the navigation sidebar to arrange menu buttons vertically (`BoxLayout.Y_AXIS`).
- **`FlowLayout`:** Used in button bars and header badge containers for aligned inline layouts.

---

## 7. Event Handling

Java Swing follows an **Event-Driven Architecture**. User interactions (button clicks, table selections, keyboard presses) trigger event objects that are dispatched through registered listener interfaces.

### 7.1 Implemented Event Listeners
The application uses several event listener mechanisms:
1. **`ActionListener`:** Handles button clicks and `Enter` key presses in input fields.
2. **`ListSelectionListener`:** Monitors row selection changes in `JTable` components to enable or disable contextual action buttons.
3. **`MouseAdapter`:** Adds hover color transitions to buttons in `UITheme`.
4. **`WindowAdapter`:** Manages window lifecycle events, such as restoring the login frame when the registration window closes.

### 7.2 Event-Handling Code Examples

#### A. User Login Event (`LoginFrame.java`)
```java
loginButton.addActionListener(e -> handleLogin());
passwordField.addActionListener(e -> handleLogin()); // Allows sign-in via Enter key

private void handleLogin() {
    String identifier = identifierField.getText().trim();
    String password = new String(passwordField.getPassword());

    try {
        User user = AuthService.getInstance().login(identifier, password);
        // Successful authentication launches MainFrame on Swing Event Dispatch Thread
        MainFrame mainFrame = new MainFrame(user);
        mainFrame.setVisible(true);
        dispose(); // Close login window
    } catch (IllegalArgumentException ex) {
        statusLabel.setText(ex.getMessage());
        statusLabel.setVisible(true);
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
```

#### B. Dynamic Table Row Selection Event (`BrowseItemsPanel.java`)
```java
// Updates action button states based on table row selection
itemTable.getSelectionModel().addListSelectionListener(e -> {
    if (!e.getValueIsAdjusting()) {
        updateActionButtonsState();
    }
});

private void updateActionButtonsState() {
    int selectedRow = itemTable.getSelectedRow();
    if (selectedRow >= 0 && selectedRow < displayedItems.size()) {
        Item item = displayedItems.get(selectedRow);
        detailsButton.setEnabled(true);
        // "Claim" button enabled only if item is FOUND and NOT reported by the current user
        claimButton.setEnabled(item.isFound() && item.getReportedBy() != currentUser.getUserId());
    } else {
        detailsButton.setEnabled(false);
        claimButton.setEnabled(false);
    }
}
```

---

## 8. JDBC Implementation in Java

Java Database Connectivity (JDBC) is the low-level bridge between the Java runtime and the MySQL relational database. The implementation uses pure JDBC without object-relational mapping (ORM) frameworks.

### 8.1 Driver Loading and Connection Lifecycle
The MySQL JDBC driver (`com.mysql.cj.jdbc.Driver`) is registered dynamically in `DatabaseConnection.java`:
```java
// Driver registration
Class.forName("com.mysql.cj.jdbc.Driver");

// Obtaining connection with parameterized options
Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
```

### 8.2 Parameterized Statements and SQL Injection Defense
To prevent SQL injection vulnerabilities, all dynamic SQL statements are executed through `java.sql.PreparedStatement` using `?` placeholders:
```java
// From src/main/java/com/campus/lostfound/dao/ItemDAO.java
String sql = "INSERT INTO items (reported_by, category_id, item_name, description, location, item_date, status) " +
             "VALUES (?, ?, ?, ?, ?, ?, ?)";

try (Connection conn = DatabaseConnection.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

    ps.setInt(1, item.getReportedBy());
    ps.setInt(2, item.getCategoryId());
    ps.setString(3, item.getItemName());
    ps.setString(4, item.getDescription());
    ps.setString(5, item.getLocation());
    ps.setDate(6, item.getItemDate());
    ps.setString(7, item.getStatus());

    ps.executeUpdate();
    // Retrieve auto-generated primary key
    try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
        if (generatedKeys.next()) {
            item.setItemId(generatedKeys.getInt(1));
        }
    }
}
```

### 8.3 Automatic Resource Management (`try-with-resources`)
All database operations use Java's **`try-with-resources`** statement (`java.lang.AutoCloseable`). This pattern guarantees that `Connection`, `PreparedStatement`, and `ResultSet` handles are closed when the block exits, even if a `SQLException` occurs. This prevents database connection leaks and socket exhaustion.

---

## 9. Exception Handling

The application uses an exception-handling strategy that separates runtime validation exceptions from lower-level database errors:

### 9.1 Exception Classification in the Codebase

```
                  +-------------------+
                  | java.lang.Throwable|
                  +-------------------+
                            |
            +---------------+---------------+
            |                               |
    +---------------+               +---------------+
    |   Exception   |               |     Error     |
    +---------------+               +---------------+
            |
    +-------+-------------------------------+
    |                                       |
+--------------------------+    +-------------------------------+
| Checked Exceptions       |    | Unchecked (Runtime) Exceptions|
| - java.sql.SQLException  |    | - IllegalArgumentException    |
| - ClassNotFoundException |    | - IllegalStateException       |
| - DateTimeParseException |    | - SecurityException           |
+--------------------------+    +-------------------------------+
```

### 9.2 Concrete Handling Examples
1. **User Input Validation Failures:** Methods in `AuthService` and `ClaimService` throw `IllegalArgumentException` when form inputs violate constraints (e.g., password too short, invalid email format). View controllers catch these exceptions and display user-facing error dialogs without terminating the application.
2. **Database Errors (`SQLException`):** Caught by `DatabaseConnection.buildFriendlyErrorMessage()`, which inspects vendor-specific error messages and translates raw errors into actionable diagnostic guidance:
   ```java
   // From src/main/java/com/campus/lostfound/config/DatabaseConnection.java
   private static String buildFriendlyErrorMessage(SQLException e) {
       String msg = e.getMessage() != null ? e.getMessage() : "";
       if (msg.contains("Communications link failure") || msg.contains("Connection refused")) {
           return "Cannot connect to MySQL Server.\n\n" +
                  "Please verify that:\n" +
                  "1. MySQL Server is running (service 'MySQL80' in Windows Services).\n" +
                  "2. MySQL is listening on port 3306.\n" +
                  "3. Your network or local firewall allows local loopback connections.";
       } else if (msg.contains("Access denied for user")) {
           return "MySQL Authentication Failed.\n\n" +
                  "Access denied for user '" + dbUser + "'.\n" +
                  "Please update 'src/main/resources/db.properties' with the correct username and password.";
       } else if (msg.contains("Unknown database")) {
           return "Database 'campus_lost_found' does not exist.\n\n" +
                  "Please run the SQL initialization script 'database/schema.sql' in MySQL Workbench.";
       }
       return "Database Error: " + msg;
   }
   ```
3. **Date Parsing Protection:** In `ReportItemPanel.java`, parsing dates with `LocalDate.parse()` is wrapped in a `try-catch` block for `DateTimeParseException`, preventing malformed user dates from causing application crashes.

---

## 10. Collections and Data Management

The application uses standard components from the Java Collections Framework:

```
                  +-----------------------+
                  |   java.util.Collection |
                  +-----------------------+
                              |
               +--------------+--------------+
               |                             |
      +-----------------+           +-----------------+
      |  java.util.List |           |  java.util.Map  | (Independent Root)
      +-----------------+           +-----------------+
               |                             |
      +-----------------+           +-----------------+
      |    ArrayList    |           |     HashMap     |
      +-----------------+           +-----------------+
```

- **`ArrayList<E>`:** Serves as the primary in-memory container for entity collections (`List<Item>`, `List<User>`, `List<Category>`, `List<Claim>`).
- **`HashMap<K, V>`:** Used for associative key-value mapping:
  - Aggregating dashboard status counts (`Map<String, Integer>` in `ItemDAO.getStatistics()`).
  - Managing navigation panel button states (`Map<String, JButton>` in `MainFrame.java`).
- **Primitive Arrays (`T[]`):** Used for fixed compile-time definitions such as column headers (`String[] columns`) and combo box value sets.

---

## 11. Authentication and Security

### 11.1 Cryptographic Password Hashing with jBCrypt
Plaintext passwords are never stored in the database. When a student registers or changes their password, `PasswordUtil.hashPassword()` processes the string using **jBCrypt** with 12 rounds of key stretching (`BCRYPT_LOG_ROUNDS = 12`).

```java
// From src/main/java/com/campus/lostfound/util/PasswordUtil.java
public class PasswordUtil {
    private static final int BCRYPT_LOG_ROUNDS = 12;

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_LOG_ROUNDS));
    }

    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
```

The resulting 60-character BCrypt string embeds the algorithm identifier (`$2a$`), cost factor (`12`), a cryptographically secure 128-bit salt, and the key hash. This protects credentials against rainbow table attacks and brute-force cracking.

### 11.2 Role-Based Access Control (RBAC)
The application enforces strict role segregation between students and administrators:
- **Default Registration Role:** All accounts created through the UI receive the `STUDENT` role by default.
- **Administrative Elevation:** Accounts can only be elevated to `ADMIN` through direct database updates (e.g., executing `database/admin_setup.sql`), preventing student self-elevation.
- **UI Guarding:** In `MainFrame.java`, the administrator sidebar option and navigation path are rendered only if `currentUser.isAdmin()` returns true. Attempting to switch to the `"ADMIN"` card triggers an authorization check:
  ```java
  if ("ADMIN".equals(panelKey) && !currentUser.isAdmin()) {
      JOptionPane.showMessageDialog(this, "Access Denied: Administrator role required.", 
                                    "Unauthorized", JOptionPane.ERROR_MESSAGE);
      return;
  }
  ```
- **Service Layer Security Enforcement:** In `ClaimService.java`, verification methods enforce authorization checks independently of the UI:
  ```java
  public void approveClaim(int claimId, User adminUser, String adminNote) throws SQLException {
      if (adminUser == null || !adminUser.isAdmin()) {
          throw new SecurityException("Unauthorized: Only administrators can approve verification claims.");
      }
      // ...
  }
  ```

---

## 12. Java Application Workflow

The following flowchart illustrates the complete runtime lifecycle of the application:

```mermaid
flowchart TD
    A([Launch Application: Main.main]) --> B[Initialize UITheme Look & Feel]
    B --> C{DatabaseConnection.testConnection}
    C -- Succeeded --> D[Open LoginFrame Window]
    C -- Failed --> C1[Display Warning Dialog] --> D

    D --> E{User Selection}
    E -- New Student --> F[Open RegisterFrame]
    F --> F1[Submit Registration Form]
    F1 --> F2[AuthService.register: Validate & jBCrypt Hash]
    F2 --> F3[UserDAO.createUser: INSERT INTO users]
    F3 --> D

    E -- Existing User --> G[Submit Login Credentials]
    G --> H[AuthService.login: UserDAO Lookup & BCrypt Verification]
    H -- Invalid --> H1[Display Error Notice on Form] --> D
    H -- Valid --> I[Set AuthService.currentUser]

    I --> J[Initialize MainFrame Container]
    J --> K{currentUser.isAdmin?}
    K -- Yes --> L[Render Student Menus + Administration Sidebar Tab]
    K -- No --> M[Render Student Menus Only]

    L --> N[Load DashboardPanel with Real-Time Metrics]
    M --> N

    N --> O{User Menu Navigation}
    O -- Browse Items --> P[BrowseItemsPanel: Search & Filter Directory]
    P --> P1{Select FOUND Item & Claim}
    P1 --> P2[Submit Confidential Details Modal]
    P2 --> P3[ClaimService.submitClaim: INSERT INTO claims Status PENDING]

    O -- Report Item --> Q[ReportItemPanel: Lost or Found Submission Form]
    Q --> Q1[ItemDAO.createItem: INSERT INTO items]

    O -- My Reports --> R[MyReportsPanel: View / Edit / Delete Reports]
    O -- My Claims --> S[MyClaimsPanel: Track Verification & Admin Notes]
    O -- Administration --> T[AdminPanel: Pending Claims Verification Queue]
    T --> T1[Inspect Private Identifying Details]
    T1 --> T2{Admin Decision}
    T2 -- Approve --> T3[ClaimService.approveClaim: ACID Transaction Commit]
    T2 -- Reject --> T4[ClaimService.rejectClaim: Update Status REJECTED]

    O -- Sign Out --> U[AuthService.setCurrentUser null]
    U --> D
```

---

## 13. Maven Build Configuration

The project build lifecycle is automated using **Apache Maven**. The build configuration in `pom.xml` manages dependencies, compiler flags, and execution tasks.

### 13.1 Build Lifecycle Configuration (`pom.xml`)
- **Compilation:** Uses `maven-compiler-plugin` version 3.11.0 set to Java 17 release targets.
- **Direct Execution:** Configures `exec-maven-plugin` version 3.1.0 targeting `com.campus.lostfound.Main`.
- **Packaging:** Packages compiled code into an executable JAR (`target/campus-lost-found.jar`) using `maven-jar-plugin` version 3.3.0 with `Class-Path: lib/` manifests.
- **Dependency Isolation:** `maven-dependency-plugin` version 3.6.0 copies external JARs (`mysql-connector-j`, `jbcrypt`) into `target/lib`.

### 13.2 Build and Run Commands

#### Clean and Compile
```bash
mvn clean compile
```

#### Run Directly via Maven
```bash
mvn exec:java
```

#### Package Executable JAR and Dependencies
```bash
mvn clean package
```

#### Run Packaged JAR via Java CLI
```bash
java -jar target/campus-lost-found.jar
```

#### One-Click Windows Launcher (`run.bat`)
```cmd
run.bat
```

---

## 14. Advantages of Java in This Project

1. **Object-Oriented Clarity:** Java's explicit type system, encapsulation, and class hierarchies directly model university domain entities (`User`, `Item`, `Claim`, `Category`).
2. **Reliable Exception Handling:** Checked exceptions force explicit handling of database and network failures at development time.
3. **Built-in Desktop GUI:** Java Swing provides complete, native desktop windowing without external browser engines, Node.js dependencies, or web servers.
4. **Strong Transaction Control:** Standard JDBC connection objects provide low-level methods (`setAutoCommit(false)`, `commit()`, `rollback()`) to implement ACID transaction boundaries cleanly.
5. **Cryptographic Integration:** Java's standard architecture allows libraries like jBCrypt to integrate directly for secure password hashing.

---

## 15. Limitations and Future Improvements

1. **Native Look-and-Feel Constraints:**
   - *Current Limitation:* Standard Java Swing can appear dated compared to modern operating system styling.
   - *Future Improvement:* Adopt modern Swing styling libraries such as **FlatLaf** (Flat Look and Feel) to provide modern dark/light themes.
2. **Synchronous Database Calls on Event Dispatch Thread:**
   - *Current Limitation:* Certain complex queries execute synchronously on the Swing Event Dispatch Thread (EDT), which could briefly pause UI animations during high database latency.
   - *Future Improvement:* Offload database operations to background worker threads using `javax.swing.SwingWorker<T, V>`.
3. **Direct DAO Connection Instantiation:**
   - *Current Limitation:* Each DAO method opens a new physical database connection via `DriverManager.getConnection()`.
   - *Future Improvement:* Introduce a lightweight JDBC connection pool (such as **HikariCP**) to reuse persistent database sockets and reduce connection overhead.
4. **Dependency Injection:**
   - *Current Limitation:* DAOs are instantiated manually inside service constructors.
   - *Future Improvement:* Introduce constructor-based dependency injection to simplify unit testing with mock objects.

---

## 16. Conclusion

The **Campus Lost & Found Management System** demonstrates core Java programming and object-oriented software engineering principles. The application avoids external framework abstractions, using pure Core Java (Java 17 LTS), Swing, and JDBC to demonstrate:
- Clean Layered Architecture separating Model, View, Service, and Data Access layers.
- Strict Object-Oriented design adhering to Encapsulation, Inheritance, Polymorphism, and Abstraction.
- Secure, parameterized database access preventing SQL injection vulnerabilities.
- Cryptographic password protection using jBCrypt.
- Robust exception handling and ACID transaction boundaries during claim verification.

---

## 17. Source Code References

| Source File Path | Java Class | Relevant Method | Concept Demonstrated | Explanation |
| :--- | :--- | :--- | :--- | :--- |
| `src/main/java/com/campus/lostfound/Main.java` | `Main` | `main(String[])` | Application Entry Point & EDT | Configures UI look-and-feel and launches GUI inside `SwingUtilities.invokeLater()`. |
| `src/main/java/com/campus/lostfound/config/DatabaseConnection.java` | `DatabaseConnection` | `getConnection()` | Encapsulation & Resource Management | Loads credentials from `db.properties` and acts as a factory for JDBC `Connection` instances. |
| `src/main/java/com/campus/lostfound/model/User.java` | `User` | `isAdmin()`, getters/setters | Encapsulation & Overloading | Private domain fields, multiple constructor overloads, and role-checking helpers. |
| `src/main/java/com/campus/lostfound/model/Category.java` | `Category` | `toString()`, `equals()` | Polymorphism (Method Overriding) | Overrides `toString()` for clean rendering inside `JComboBox<Category>`. |
| `src/main/java/com/campus/lostfound/dao/ItemDAO.java` | `ItemDAO` | `searchAndFilterItems()` | JDBC & Dynamic PreparedStatement | Uses `StringBuilder` and `ps.setObject()` to construct parameterized queries safely. |
| `src/main/java/com/campus/lostfound/dao/ClaimDAO.java` | `ClaimDAO` | `approveClaimTransaction()` | Database Transactions & ACID | Implements atomic multi-table updates using `conn.setAutoCommit(false)` and `rollback()`. |
| `src/main/java/com/campus/lostfound/service/AuthService.java` | `AuthService` | `register()`, `login()` | Business Logic & Session State | Singleton service managing user lifecycle, input validation, and active login state. |
| `src/main/java/com/campus/lostfound/service/ClaimService.java` | `ClaimService` | `submitClaim()`, `approveClaim()` | Role-Based Authorization | Enforces business rules and restricts claim approval to users with `ADMIN` privileges. |
| `src/main/java/com/campus/lostfound/ui/MainFrame.java` | `MainFrame` | `showPanel()`, `initUI()` | Inheritance & `CardLayout` | Extends `JFrame` and coordinates module panels using Swing's `CardLayout`. |
| `src/main/java/com/campus/lostfound/ui/BrowseItemsPanel.java` | `BrowseItemsPanel` | `initUI()`, `refreshItems()` | GUI Design & Event Handling | Integrates `JTable`, `DefaultTableModel`, and `ListSelectionListener` for item claiming. |
| `src/main/java/com/campus/lostfound/ui/UITheme.java` | `UITheme` | `StatusCellRenderer` | Inheritance & Custom UI Rendering | Extends `DefaultTableCellRenderer` to color-code item statuses dynamically. |
| `src/main/java/com/campus/lostfound/util/PasswordUtil.java` | `PasswordUtil` | `hashPassword()`, `checkPassword()` | Cryptography & Security | Encapsulates jBCrypt hashing with 12 rounds of salt to secure student passwords. |
| `src/main/java/com/campus/lostfound/util/ValidationUtil.java` | `ValidationUtil` | `isValidEmail()`, `isValidStudentId()` | Regular Expressions & Utility Design | Static helper methods for validating form inputs across registration and profile screens. |

