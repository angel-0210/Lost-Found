# DATABASE MANAGEMENT SYSTEM AND MYSQL CONNECTIVITY USING JDBC FOR CAMPUS LOST & FOUND MANAGEMENT SYSTEM

**Document Code:** DBMS-JDBC-03  
**Project Title:** Campus Lost & Found Management System  
**Academic Module:** Database Management Systems (DBMS) & JDBC Connectivity  
**Target Database:** MySQL Community Server 8.0+ / 8.4 LTS (InnoDB Storage Engine)  
**Administration Tool:** MySQL Workbench 8.0+  
**Implementation Language:** Java SE 17 (LTS), JDBC (`java.sql`), MySQL Connector/J 8.4.0  
**Target Repository:** `Lost&Found`  

---

## 1. Introduction to DBMS and RDBMS

### 1.1 What is a DBMS?
A **Database Management System (DBMS)** is specialized system software designed to create, define, retrieve, update, and manage persistent data in computer systems. Rather than storing application records in flat text files or operating system file structures, a DBMS provides a systematic environment that manages data concurrency, data integrity, access security, backup procedures, and query execution.

### 1.2 What is an RDBMS?
A **Relational Database Management System (RDBMS)** is an advanced DBMS based on the **relational model** introduced by E. F. Codd. In an RDBMS, data is structured into two-dimensional tables (known mathematically as *relations*) consisting of named columns (*attributes*) and rows (*tuples*). Tables establish logical associations through shared values known as **Primary Keys** and **Foreign Keys**, eliminating unstructured data duplication.

### 1.3 Key Differences Between DBMS and RDBMS

| Feature | Conventional DBMS (Flat/Hierarchical) | Relational DBMS (RDBMS) |
| :--- | :--- | :--- |
| **Data Organization** | Flat files, hierarchical trees, or navigational graphs | Two-dimensional tabular relations (tables) |
| **Data Redundancy** | Common due to lack of normalization rules | Minimized through primary keys and foreign keys |
| **Integrity Constraints** | Implemented through custom application logic | Enforced by the database engine (NOT NULL, UNIQUE, CHECK, FK) |
| **Relationship Modeling** | Weak; relies on pointer navigation | Explicit mathematical relationships through foreign key references |
| **Data Normalization** | Absent or manually coordinated | Built-in support for 1NF, 2NF, 3NF, and BCNF |
| **Transaction Safety (ACID)** | Limited or absent; file locking risks corruption | Full engine support for ACID transactions (e.g., MySQL InnoDB) |
| **Concurrent Access** | File-level locking limits concurrent users | Row-level locking enables high-throughput concurrent access |

### 1.4 Why a Relational Database is Required in This Application
The **Campus Lost & Found Management System** requires persistent, concurrent, multi-user data storage across multiple campus locations. A relational database is necessary because:
1. **Relational Integrity:** Items must belong to a verified registered user (`reported_by` $\rightarrow$ `users.user_id`) and a recognized category (`category_id` $\rightarrow$ `categories.category_id`).
2. **Confidential Claim Verification:** Ownership claims must link a claimant, a found item, and a reviewing administrator without exposing private identifying details to the public.
3. **Transaction Safety:** Approving a claim requires modifying both the item status and the claim status simultaneously. If an error occurs, the changes must roll back to avoid data inconsistencies.
4. **Data Durability:** Campus reports and ownership audit trails must persist reliably across application restarts and power outages.

### 1.5 Why MySQL Was Selected
**MySQL Community Server 8.4 LTS** was selected for several specific reasons:
- **InnoDB Storage Engine:** Provides row-level locking, foreign key constraint enforcement, and full ACID compliance.
- **Enterprise Adoption:** Widely deployed across academic and production environments, making it suitable for university project evaluation.
- **Robust JDBC Driver Support:** Supported by Oracle's official **MySQL Connector/J 8.4.0** driver.
- **Administration Ecosystem:** Supported by **MySQL Workbench**, enabling visual schema design, SQL query profiling, and user privilege administration.

---

## 2. MySQL Database Environment

The application's runtime database environment is configured as follows:

| Environment Property | Configuration Specification | Notes / Documentation Source |
| :--- | :--- | :--- |
| **RDBMS Engine** | MySQL Community Server 8.0+ / 8.4 LTS | Target database specified in `database/schema.sql` |
| **Default Storage Engine** | InnoDB | Declared explicitly on all tables (`ENGINE=InnoDB`) |
| **Character Set & Collation** | `utf8mb4` / `utf8mb4_unicode_ci` | Supports multi-lingual and international campus names |
| **Database Name** | `campus_lost_found` | Created via `database/schema.sql` |
| **Default Hostname** | `localhost` (`127.0.0.1`) | Local Windows loopback adapter |
| **Default Service Port** | `3306` | Standard MySQL TCP/IP port |
| **Windows Service Name** | `MySQL80` / `MySQL84` | Managed via Windows Services (`services.msc`) |
| **Administration Tool** | MySQL Workbench 8.0+ | Visual query tool and script runner |
| **JDBC Driver Class** | `com.mysql.cj.jdbc.Driver` | MySQL Connector/J driver |
| **External Config File** | `src/main/resources/db.properties` | Externalized credentials to avoid hardcoded secrets |

> [!NOTE]
> In accordance with security practices, production database credentials are externalized into `src/main/resources/db.properties`. The credentials file is ignored in version control via `.gitignore`, while a template (`db.properties.example`) is provided for local setup.

---

## 3. Database Design

The relational schema `campus_lost_found` comprises **four normalized tables**: `users`, `categories`, `items`, and `claims`.

```
+---------------------------------------------------------------+
|                       DATABASE SCHEMA                         |
|                      campus_lost_found                        |
+---------------------------------------------------------------+
|  1. users       : User accounts (Students & Administrators)   |
|  2. categories  : Standardized campus item classifications    |
|  3. items       : Reported Lost, Found, and Claimed records   |
|  4. claims      : Confidential verification claim requests    |
+---------------------------------------------------------------+
```

---

### 3.1 Table 1: `users`
Stores registered university accounts for both students and campus administrators.

| Column Name | Data Type | Constraint(s) | Description |
| :--- | :--- | :--- | :--- |
| `user_id` | `INT` | `AUTO_INCREMENT`, `PRIMARY KEY` | Unique surrogate key identifying each registered user |
| `full_name` | `VARCHAR(100)` | `NOT NULL` | Legal full name of the student or administrator |
| `student_id` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique institutional identification number (e.g., `STU10293`) |
| `email` | `VARCHAR(100)` | `NOT NULL`, `UNIQUE` | Institutional email address used for login authentication |
| `phone` | `VARCHAR(20)` | `NOT NULL` | Contact telephone number for notification purposes |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | 60-character salted cryptographic BCrypt password hash |
| `role` | `ENUM('STUDENT', 'ADMIN')` | `NOT NULL`, `DEFAULT 'STUDENT'` | Access authorization role in the system |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | System timestamp recorded when the user registers |

**Indexes on `users`:**
- Primary Key Index on `user_id`
- Unique Index on `student_id` (`idx_user_student_id`)
- Unique Index on `email` (`idx_user_email`)
- Secondary B+Tree Index on `role` (`idx_user_role`)

---

### 3.2 Table 2: `categories`
Maintains standardized classifications for campus belongings, facilitating structured searching and filtering.

| Column Name | Data Type | Constraint(s) | Description |
| :--- | :--- | :--- | :--- |
| `category_id` | `INT` | `AUTO_INCREMENT`, `PRIMARY KEY` | Unique surrogate key identifying each classification |
| `category_name` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique descriptor (e.g., `Electronics`, `Bags`, `Keys`) |

**Seed Data (from `database/seed.sql`):**
`Electronics`, `ID Cards`, `Books and Notes`, `Bags`, `Keys`, `Accessories`, `Clothing`, `Other`.

---

### 3.3 Table 3: `items`
Stores reports of misplaced (`LOST`), discovered (`FOUND`), or resolved (`CLAIMED`) belongings across university facilities.

| Column Name | Data Type | Constraint(s) | Description |
| :--- | :--- | :--- | :--- |
| `item_id` | `INT` | `AUTO_INCREMENT`, `PRIMARY KEY` | Unique identifier for each reported item |
| `reported_by` | `INT` | `NOT NULL`, `FOREIGN KEY` | References `users(user_id)` of the reporting user |
| `category_id` | `INT` | `NOT NULL`, `FOREIGN KEY` | References `categories(category_id)` classification |
| `item_name` | `VARCHAR(150)` | `NOT NULL` | Descriptive title (e.g., *"Dell Inspiron 15 Laptop"*) |
| `description` | `TEXT` | `NOT NULL` | Public description of general item appearance |
| `location` | `VARCHAR(150)` | `NOT NULL` | Campus location where lost or found (e.g., *"Library Floor 2"*) |
| `item_date` | `DATE` | `NOT NULL` | Calendar date when the item was lost or found |
| `status` | `ENUM('LOST', 'FOUND', 'CLAIMED')` | `NOT NULL` | Current operational lifecycle status of the item |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Initial database record insertion timestamp |
| `updated_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Timestamp updated automatically upon row modification |

**Foreign Key Definitions on `items`:**
- `CONSTRAINT fk_items_reported_by FOREIGN KEY (reported_by) REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE`
- `CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE RESTRICT ON UPDATE CASCADE`

**Indexes on `items`:**
- Primary Key Index on `item_id`
- Secondary Indexes: `idx_items_status (status)`, `idx_items_category (category_id)`, `idx_items_name (item_name)`, `idx_items_location (location)`, `idx_items_date (item_date)`.

---

### 3.4 Table 4: `claims`
Stores ownership verification claims submitted by students for items reported as `FOUND`. Private details are kept confidential from public listings.

| Column Name | Data Type | Constraint(s) | Description |
| :--- | :--- | :--- | :--- |
| `claim_id` | `INT` | `AUTO_INCREMENT`, `PRIMARY KEY` | Unique identifier for each verification claim |
| `item_id` | `INT` | `NOT NULL`, `FOREIGN KEY` | References the target `items(item_id)` being claimed |
| `claimant_id` | `INT` | `NOT NULL`, `FOREIGN KEY` | References `users(user_id)` of the claimant student |
| `identifying_details` | `TEXT` | `NOT NULL` | **Confidential** proof details (visible only to administrators) |
| `claim_status` | `ENUM('PENDING', 'APPROVED', 'REJECTED')` | `NOT NULL`, `DEFAULT 'PENDING'` | Operational status of the verification review |
| `reviewed_by` | `INT` | `NULL`, `FOREIGN KEY` | References `users(user_id)` of the reviewing administrator |
| `admin_note` | `TEXT` | `NULL` | Feedback, collection instructions, or rejection reasons |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Submission timestamp recorded by the system |
| `reviewed_at` | `TIMESTAMP` | `NULL` | Timestamp when an administrator approved or rejected the claim |

**Foreign Key Definitions on `claims`:**
- `CONSTRAINT fk_claims_item FOREIGN KEY (item_id) REFERENCES items(item_id) ON DELETE CASCADE ON UPDATE CASCADE`
- `CONSTRAINT fk_claims_claimant FOREIGN KEY (claimant_id) REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE`
- `CONSTRAINT fk_claims_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(user_id) ON DELETE SET NULL ON UPDATE CASCADE`

**Indexes on `claims`:**
- Primary Key Index on `claim_id`
- Secondary Indexes: `idx_claims_item (item_id)`, `idx_claims_claimant (claimant_id)`, `idx_claims_status (claim_status)`.

---

## 4. Primary Keys and Foreign Keys

### 4.1 Primary Key Constraints
A **Primary Key (PK)** is an attribute or combination of attributes that uniquely identifies each tuple within a relation. It enforces both the **Entity Integrity Rule** (no component of a primary key may be `NULL`) and uniqueness.
- `users.user_id`, `categories.category_id`, `items.item_id`, `claims.claim_id` are configured as integer primary keys generated via `AUTO_INCREMENT`.

### 4.2 Foreign Key Constraints
A **Foreign Key (FK)** is an attribute in one table whose values must match the Primary Key of another table, enforcing the **Referential Integrity Rule**. The schema configures specific referential actions:

#### 1. `ON DELETE CASCADE`
Configured on `items.reported_by`, `claims.item_id`, and `claims.claimant_id`.
- *Operational Behavior:* If a student account is removed from `users`, all item reports and verification claims filed by that user are automatically removed, preventing orphaned records. Similarly, if an item is deleted, its associated claims are cleaned up.

#### 2. `ON DELETE RESTRICT`
Configured on `items.category_id` referencing `categories.category_id`.
- *Operational Behavior:* Prevents an administrator or script from deleting a category (e.g., `Electronics`) while item records still reference it, preventing broken classifications.

#### 3. `ON DELETE SET NULL`
Configured on `claims.reviewed_by` referencing `users.user_id`.
- *Operational Behavior:* If an administrator user account is removed, the verification history of approved or rejected claims remains intact; the reviewer reference simply updates to `NULL`.

---

## 5. Entity Relationship (ER) Diagram

The following Mermaid Entity-Relationship diagram illustrates the relational database model:

```mermaid
erDiagram
    users ||--o{ items : "reports (1:N)"
    categories ||--o{ items : "classifies (1:N)"
    items ||--o{ claims : "subject_of (1:N)"
    users ||--o{ claims : "submits_as_claimant (1:N)"
    users ||--o{ claims : "reviews_as_admin (1:N, Nullable)"

    users {
        int user_id PK "AUTO_INCREMENT"
        varchar full_name "NOT NULL"
        varchar student_id UK "NOT NULL, UNIQUE"
        varchar email UK "NOT NULL, UNIQUE"
        varchar phone "NOT NULL"
        varchar password_hash "NOT NULL"
        enum role "STUDENT, ADMIN (DEFAULT: STUDENT)"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    categories {
        int category_id PK "AUTO_INCREMENT"
        varchar category_name UK "NOT NULL, UNIQUE"
    }

    items {
        int item_id PK "AUTO_INCREMENT"
        int reported_by FK "REFERENCES users(user_id) ON DELETE CASCADE"
        int category_id FK "REFERENCES categories(category_id) ON DELETE RESTRICT"
        varchar item_name "NOT NULL"
        text description "NOT NULL"
        varchar location "NOT NULL"
        date item_date "NOT NULL"
        enum status "LOST, FOUND, CLAIMED"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
        timestamp updated_at "ON UPDATE CURRENT_TIMESTAMP"
    }

    claims {
        int claim_id PK "AUTO_INCREMENT"
        int item_id FK "REFERENCES items(item_id) ON DELETE CASCADE"
        int claimant_id FK "REFERENCES users(user_id) ON DELETE CASCADE"
        text identifying_details "NOT NULL (CONFIDENTIAL)"
        enum claim_status "PENDING, APPROVED, REJECTED"
        int reviewed_by FK "REFERENCES users(user_id) ON DELETE SET NULL"
        text admin_note "NULLABLE"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
        timestamp reviewed_at "NULLABLE"
    }
```

### Relationship Cardinalities Explained
1. **`users` to `items` (1:N):** One registered user can report zero, one, or many items. Each item must be reported by exactly one user.
2. **`categories` to `items` (1:N):** One category can categorize multiple items. Each item must belong to exactly one category.
3. **`items` to `claims` (1:N):** A single `FOUND` item may receive zero, one, or multiple claims from different claimants.
4. **`users` to `claims` as Claimant (1:N):** A student can submit multiple claims across different items.
5. **`users` to `claims` as Reviewer (1:N, Nullable):** An administrator can review and adjudicate multiple claims. A pending claim initially has `reviewed_by = NULL`.

---

## 6. Database Normalization

Normalization organizes relational schemas to reduce data redundancy and eliminate update, insertion, and deletion anomalies.

### 6.1 First Normal Form (1NF)
A relation is in 1NF if:
- Every attribute contains only **atomic (indivisible)** values.
- There are no repeating groups or multi-valued arrays.
- Each tuple is uniquely identifiable via a primary key.

*Verification:*
- In all four tables (`users`, `categories`, `items`, `claims`), every column holds a single scalar value.
- Contact numbers, locations, and status enumerations are stored as single scalar values.
- Unique primary keys (`user_id`, `category_id`, `item_id`, `claim_id`) are established on every table.
- **Result: Fully Compliant with 1NF.**

### 6.2 Second Normal Form (2NF)
A relation is in 2NF if:
- It is in 1NF.
- It contains **no partial dependencies** (every non-key attribute must depend on the entire primary key, rather than a subset).

*Verification:*
- All four tables utilize single-column integer surrogate primary keys (`AUTO_INCREMENT`).
- Because no table relies on a composite primary key, partial functional dependencies are mathematically impossible.
- **Result: Fully Compliant with 2NF.**

### 6.3 Third Normal Form (3NF)
A relation is in 3NF if:
- It is in 2NF.
- It contains **no transitive dependencies** (non-key attributes must not depend on other non-key attributes: $X \rightarrow Y$ where $Y \rightarrow Z$).

*Verification:*
- Category names (`category_name`) are factored out into a dedicated `categories` table. The `items` table references only the surrogate key `category_id`, preventing repetitive storage of category names across item rows.
- User profile information (name, email, phone) is stored once in `users`. The `items` and `claims` tables store only the foreign key `user_id`.
- **Result: Fully Compliant with 3NF.**

---

## 7. SQL Commands Used

The application implementation uses both Data Definition Language (DDL) and Data Manipulation Language (DML) commands:

### 7.1 Data Definition Language (DDL)

#### A. `CREATE DATABASE`
```sql
CREATE DATABASE IF NOT EXISTS campus_lost_found
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```
- **Meaning/Purpose:** Creates the schema container if it does not already exist, specifying UTF-8 4-byte encoding for complete character support.
- **Location:** `database/schema.sql` (Line 8).

#### B. `CREATE TABLE` with Constraints
```sql
CREATE TABLE IF NOT EXISTS items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    reported_by INT NOT NULL,
    category_id INT NOT NULL,
    item_name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(150) NOT NULL,
    item_date DATE NOT NULL,
    status ENUM('LOST', 'FOUND', 'CLAIMED') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_reported_by FOREIGN KEY (reported_by) REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_items_status (status),
    INDEX idx_items_category (category_id),
    INDEX idx_items_name (item_name),
    INDEX idx_items_location (location),
    INDEX idx_items_date (item_date)
) ENGINE=InnoDB;
```
- **Meaning/Purpose:** Defines the `items` relation with primary keys, foreign keys, cascading rules, and secondary B+Tree indexes.
- **Location:** `database/schema.sql` (Lines 45-69).

---

### 7.2 Data Manipulation Language (DML)

#### A. `INSERT` with `Statement.RETURN_GENERATED_KEYS`
```sql
INSERT INTO users (full_name, student_id, email, phone, password_hash, role) 
VALUES (?, ?, ?, ?, ?, ?);
```
- **Meaning/Purpose:** Inserts a registered user account into `users`. The JDBC layer retrieves the generated `user_id`.
- **Location:** `UserDAO.createUser()` (Line 24).

#### B. `SELECT` with Multi-Table `JOIN` and Dynamic Predicates
```sql
SELECT i.item_id, i.reported_by, i.category_id, i.item_name, i.description,
       i.location, i.item_date, i.status, i.created_at, i.updated_at,
       c.category_name, u.full_name AS reporter_name, u.student_id AS reporter_student_id,
       u.email AS reporter_email, u.phone AS reporter_phone
FROM items i
JOIN categories c ON i.category_id = c.category_id
JOIN users u ON i.reported_by = u.user_id
WHERE 1=1
  AND (LOWER(i.item_name) LIKE ? OR LOWER(i.description) LIKE ?)
  AND i.category_id = ?
  AND LOWER(i.location) LIKE ?
  AND i.status = ?
ORDER BY i.created_at DESC;
```
- **Meaning/Purpose:** Retrieves item records matching search and filter criteria while resolving foreign key IDs into human-readable names.
- **Location:** `ItemDAO.searchAndFilterItems()` (Lines 182-218).

#### C. `UPDATE` within Multi-Step Operations
```sql
UPDATE items SET status = 'CLAIMED' WHERE item_id = ?;
```
- **Meaning/Purpose:** Updates an item's status to `CLAIMED` when an administrator approves an ownership claim.
- **Location:** `ClaimDAO.approveClaimTransaction()` (Line 265).

#### D. `DELETE`
```sql
DELETE FROM items WHERE item_id = ?;
```
- **Meaning/Purpose:** Removes an item record by primary key (restricted to reports without approved claims).
- **Location:** `ItemDAO.deleteItem()` (Line 125).

#### E. `GROUP BY` and `COUNT`
```sql
SELECT status, COUNT(*) AS cnt FROM items GROUP BY status;
```
- **Meaning/Purpose:** Aggregates item counts by status (`LOST`, `FOUND`, `CLAIMED`) for dashboard metric cards.
- **Location:** `ItemDAO.getStatistics()` (Line 245).

#### F. Pessimistic Row Locking (`FOR UPDATE`)
```sql
SELECT status FROM items WHERE item_id = ? FOR UPDATE;
```
- **Meaning/Purpose:** Acquires an exclusive write lock on the target item row within a transaction, preventing race conditions during claim verification.
- **Location:** `ClaimDAO.approveClaimTransaction()` (Line 234).

---

## 8. CRUD Operations

The table below outlines the primary CRUD (Create, Read, Update, Delete) operations across modules:

| CRUD Operation | Domain Entity | Application Action | Java DAO Method | SQL Statement |
| :--- | :--- | :--- | :--- | :--- |
| **CREATE** | User | Student Registration | `UserDAO.createUser` | `INSERT INTO users (full_name, student_id, email, phone, password_hash, role) VALUES (?, ?, ?, ?, ?, ?)` |
| **CREATE** | Item | Report Lost/Found Item | `ItemDAO.createItem` | `INSERT INTO items (reported_by, category_id, item_name, description, location, item_date, status) VALUES (?, ?, ?, ?, ?, ?, ?)` |
| **CREATE** | Claim | Submit Verification Claim | `ClaimDAO.createClaim` | `INSERT INTO claims (item_id, claimant_id, identifying_details, claim_status) VALUES (?, ?, ?, 'PENDING')` |
| **READ** | User | Login Verification | `UserDAO.getUserByEmailOrStudentId` | `SELECT * FROM users WHERE LOWER(email) = LOWER(?) OR LOWER(student_id) = LOWER(?)` |
| **READ** | Item | Browse & Filter Items | `ItemDAO.searchAndFilterItems` | `SELECT i.*, c.category_name, u.* FROM items i JOIN categories c ... JOIN users u ... WHERE ...` |
| **READ** | Item | Dashboard Metrics | `ItemDAO.getStatistics` | `SELECT status, COUNT(*) AS cnt FROM items GROUP BY status` |
| **READ** | Claim | Pending Claims Queue | `ClaimDAO.getPendingClaims` | `SELECT c.*, i.*, cat.*, u.* FROM claims c JOIN items i ... WHERE c.claim_status = 'PENDING' ORDER BY c.created_at ASC` |
| **UPDATE** | User | Edit Personal Profile | `UserDAO.updateUser` | `UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?` |
| **UPDATE** | User | Change Password | `UserDAO.updatePassword` | `UPDATE users SET password_hash = ? WHERE user_id = ?` |
| **UPDATE** | Item | Student Edit Report | `ItemDAO.updateItem` | `UPDATE items SET category_id = ?, item_name = ?, description = ?, location = ?, item_date = ?, status = ? WHERE item_id = ?` |
| **UPDATE** | Item & Claim | Admin Approve Claim | `ClaimDAO.approveClaimTransaction` | `UPDATE claims SET claim_status = 'APPROVED' ...; UPDATE items SET status = 'CLAIMED' ...` |
| **UPDATE** | Claim | Admin Reject Claim | `ClaimDAO.rejectClaim` | `UPDATE claims SET claim_status = 'REJECTED', reviewed_by = ?, admin_note = ?, reviewed_at = CURRENT_TIMESTAMP WHERE claim_id = ?` |
| **DELETE** | Item | Delete Own Item Report | `ItemDAO.deleteItem` | `DELETE FROM items WHERE item_id = ?` |

---

## 9. SQL Joins and Relationships

The application uses SQL `JOIN` operations to assemble related data from multiple tables in single queries.

### 9.1 Two-Table Inner Join: Items and Categories
```sql
SELECT i.item_id, i.item_name, c.category_name 
FROM items i
JOIN categories c ON i.category_id = c.category_id;
```
- **Explanation:** Merges item rows with their corresponding category name, substituting the foreign key integer `category_id` with its textual description (`Electronics`, `Bags`, etc.).

### 9.2 Three-Table Inner Join: Item Details with Reporter Context
```sql
SELECT i.item_id, i.item_name, i.location, c.category_name,
       u.full_name AS reporter_name, u.email AS reporter_email
FROM items i
JOIN categories c ON i.category_id = c.category_id
JOIN users u ON i.reported_by = u.user_id
WHERE i.item_id = ?;
```
- **Explanation:** Merges the item record with both its category and the profile details of the student who reported it.

### 9.3 Four-Table Multi-Way Join with `LEFT JOIN` in Claim Review
From `ClaimDAO.java` (`getClaimById()`, `getPendingClaims()`, `getAllClaims()`):
```sql
SELECT c.claim_id, c.item_id, c.claimant_id, c.identifying_details, c.claim_status,
       c.reviewed_by, c.admin_note, c.created_at, c.reviewed_at,
       i.item_name, i.location AS item_location, i.item_date, i.status AS item_status,
       cat.category_name,
       u.full_name AS claimant_name, u.student_id AS claimant_student_id,
       u.email AS claimant_email, u.phone AS claimant_phone,
       admin_u.full_name AS reviewer_name
FROM claims c
JOIN items i ON c.item_id = i.item_id
JOIN categories cat ON i.category_id = cat.category_id
JOIN users u ON c.claimant_id = u.user_id
LEFT JOIN users admin_u ON c.reviewed_by = admin_u.user_id
WHERE c.claim_status = 'PENDING'
ORDER BY c.created_at ASC;
```

#### Why `LEFT JOIN` is Used for `reviewed_by`:
The foreign key column `claims.reviewed_by` is nullable (`INT NULL`) because pending claims have not yet been evaluated by an administrator. An `INNER JOIN` against `users admin_u` would omit all pending claims because `reviewed_by` is `NULL`. Using `LEFT JOIN` preserves all claim rows while joining administrator details when available.

---

## 10. JDBC Connectivity Architecture

Java Database Connectivity (JDBC) is a standardized Java API (`java.sql`) that provides uniform database access independently of the underlying RDBMS vendor.

```
+-------------------------------------------------------------+
|               Java Application Code (DAO Layer)             |
|         UserDAO  •  ItemDAO  •  CategoryDAO  •  ClaimDAO     |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|                     Standard JDBC API                       |
|  java.sql.Connection • PreparedStatement • ResultSet       |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|                 JDBC Driver Manager Factory                 |
|                   java.sql.DriverManager                    |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|               MySQL Connector/J 8.4.0 Driver                |
|                  com.mysql.cj.jdbc.Driver                   |
+-------------------------------------------------------------+
                              |
                              | Native MySQL Wire Protocol (TCP/IP)
                              v
+-------------------------------------------------------------+
|            MySQL Community Server 8.4 LTS Engine            |
|                   campus_lost_found (Port 3306)             |
+-------------------------------------------------------------+
```

### 10.1 JDBC Connection URL Parameters
The connection URL configured in `db.properties` is:
```properties
db.url=jdbc:mysql://localhost:3306/campus_lost_found?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
```

#### Parameter Breakdown:
- `jdbc:mysql://`: The JDBC protocol and sub-protocol designating MySQL.
- `localhost:3306/campus_lost_found`: Hostname, port, and target database catalog.
- `useSSL=false`: Disables SSL/TLS handshakes for local development environments without custom certificates.
- `allowPublicKeyRetrieval=true`: Enables RSA public key retrieval for SHA-256 user authentication (`caching_sha2_password`).
- `serverTimezone=UTC`: Synchronizes time zones between JVM timestamps and the MySQL server.
- `characterEncoding=UTF-8`: Enforces UTF-8 encoding across client-server socket exchanges.

### 10.2 Database Connection Factory Implementation
From `src/main/java/com/campus/lostfound/config/DatabaseConnection.java`:
```java
public class DatabaseConnection {
    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;

    public static Connection getConnection() throws SQLException {
        if (!initialized || initializationError != null) {
            loadProperties();
            if (initializationError != null) {
                throw new SQLException(initializationError);
            }
        }
        try {
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } catch (SQLException e) {
            String friendlyMessage = buildFriendlyErrorMessage(e);
            throw new SQLException(friendlyMessage, e.getSQLState(), e.getErrorCode(), e);
        }
    }
}
```

---

## 11. PreparedStatement and SQL Injection Defense

### 11.1 The Vulnerability of String Concatenation
When SQL statements are constructed via direct string concatenation, unescaped user inputs can alter the query's syntactic structure:
```java
// INSECURE VULNERABILITY (Never used in this project)
String sql = "SELECT * FROM users WHERE email = '" + userInput + "'";
// If userInput is: admin@campus.edu' OR '1'='1
// The executed query returns all records, bypassing authentication!
```

### 11.2 How `PreparedStatement` Prevents SQL Injection
A `PreparedStatement` precompiles the SQL query template on the database server before user parameters are bound:
1. **Compilation Phase:** The query template (e.g., `SELECT * FROM users WHERE email = ?`) is parsed, validated, and compiled into an execution plan. The `?` placeholders represent data parameters, not executable SQL syntax.
2. **Binding Phase:** Parameter values are transmitted through `ps.setString(1, email)` using the binary wire protocol. Special characters (such as `'`, `--`, `;`) are treated as literal string data rather than executable SQL syntax.

```java
// SECURE IMPLEMENTATION in UserDAO.java
String sql = "SELECT user_id, full_name, student_id, email, phone, password_hash, role, created_at " +
             "FROM users WHERE LOWER(email) = LOWER(?)";

try (Connection conn = DatabaseConnection.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {

    ps.setString(1, email != null ? email.trim() : "");
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return mapResultSetToUser(rs);
        }
    }
}
```

---

## 12. Database Transactions and ACID Compliance

### 12.1 The ACID Principles in Database Operations
1. **Atomicity:** All operations within a transaction either execute completely or roll back entirely.
2. **Consistency:** The database transitions from one valid state to another, preserving all referential integrity constraints.
3. **Isolation:** Concurrent transactions execute without cross-contamination.
4. **Durability:** Once committed, transaction modifications persist even across unexpected system failures.

### 12.2 Implementation in Claim Approval (`ClaimDAO.approveClaimTransaction`)

Approving a claim involves multiple dependent modifications:
1. Verifying that the item is still `FOUND` and not already `CLAIMED`.
2. Setting the target claim status to `APPROVED` and recording the reviewing administrator ID.
3. Updating the target item status to `CLAIMED`.
4. Automatically rejecting any competing `PENDING` claims for the same item.

If a failure occurs between these steps, leaving the claim `APPROVED` while the item remains `FOUND` would introduce a data inconsistency. The application wraps these steps in an atomic transaction:

```java
// From src/main/java/com/campus/lostfound/dao/ClaimDAO.java
public boolean approveClaimTransaction(int claimId, int itemId, int adminId, String adminNote) throws SQLException {
    Connection conn = null;
    try {
        conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false); // 1. Begin Transaction

        // 2. Lock item row and verify status
        String checkItemSql = "SELECT status FROM items WHERE item_id = ? FOR UPDATE";
        try (PreparedStatement checkPs = conn.prepareStatement(checkItemSql)) {
            checkPs.setInt(1, itemId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    conn.rollback();
                    throw new SQLException("Associated item (ID: " + itemId + ") not found.");
                }
                String currentStatus = rs.getString("status");
                if ("CLAIMED".equalsIgnoreCase(currentStatus)) {
                    conn.rollback();
                    throw new SQLException("This item has already been claimed and closed.");
                }
            }
        }

        // 3. Update target claim to APPROVED
        String approveSql = "UPDATE claims SET claim_status = 'APPROVED', reviewed_by = ?, " +
                            "admin_note = ?, reviewed_at = CURRENT_TIMESTAMP WHERE claim_id = ?";
        try (PreparedStatement approvePs = conn.prepareStatement(approveSql)) {
            approvePs.setInt(1, adminId);
            approvePs.setString(2, adminNote != null ? adminNote.trim() : "Claim approved by administrator.");
            approvePs.setInt(3, claimId);
            approvePs.executeUpdate();
        }

        // 4. Update item status to CLAIMED
        String updateItemSql = "UPDATE items SET status = 'CLAIMED' WHERE item_id = ?";
        try (PreparedStatement itemPs = conn.prepareStatement(updateItemSql)) {
            itemPs.setInt(1, itemId);
            itemPs.executeUpdate();
        }

        // 5. Automatically reject competing pending claims for this item
        String rejectOtherSql = "UPDATE claims SET claim_status = 'REJECTED', reviewed_by = ?, " +
                                "admin_note = 'Item claimed by another verified claimant.', reviewed_at = CURRENT_TIMESTAMP " +
                                "WHERE item_id = ? AND claim_id != ? AND claim_status = 'PENDING'";
        try (PreparedStatement rejectPs = conn.prepareStatement(rejectOtherSql)) {
            rejectPs.setInt(1, adminId);
            rejectPs.setInt(2, itemId);
            rejectPs.setInt(3, claimId);
            rejectPs.executeUpdate();
        }

        conn.commit(); // 6. Commit Transaction
        return true;
    } catch (SQLException e) {
        if (conn != null) {
            try {
                conn.rollback(); // 7. Rollback on failure
            } catch (SQLException ignored) {}
        }
        throw e;
    } finally {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {}
        }
    }
}
```

---

## 13. MySQL Workbench Implementation

### 13.1 MySQL Server vs. MySQL Workbench
- **MySQL Community Server:** The background database engine service (`mysqld`) responsible for data storage, index maintenance, socket listening on port 3306, and query execution.
- **MySQL Workbench:** A graphical desktop client used by database administrators to design schemas, inspect tables, execute SQL scripts, monitor server performance, and manage user accounts.

```
+----------------------------------------------------+
|            MySQL Workbench (Client GUI)            |
|       - Visual Query Editor                        |
|       - Schema & Index Inspector                   |
|       - Table Data Viewer / Editor                 |
+----------------------------------------------------+
                          |
                          | TCP/IP Port 3306 Connection
                          v
+----------------------------------------------------+
|        MySQL Community Server 8.4 (Engine)         |
|       - Windows Background Service (MySQL80)       |
|       - InnoDB Storage Engine                      |
|       - Persistent Disk Catalogs                   |
+----------------------------------------------------+
```

### 13.2 Practical Steps for Windows Users

#### Step A: Establishing a Local Database Connection
1. Launch **MySQL Workbench**.
2. Click the **`+`** icon next to *MySQL Connections*.
3. Configure the connection parameters:
   - **Connection Name:** `CampusLostFound_Local`
   - **Hostname:** `127.0.0.1` (or `localhost`)
   - **Port:** `3306`
   - **Username:** `root`
4. Click **Test Connection**, enter your root password, and click **OK** to save.

#### Step B: Executing SQL Scripts
1. Open the saved connection.
2. Go to **File > Open SQL Script...** (or press `Ctrl + Shift + O`).
3. Select `database/schema.sql` and click **Open**.
4. Click the **Execute (Lightning Bolt)** icon to execute the script. The Output panel should show green checkmarks for table creation.
5. Repeat for `database/seed.sql` to populate standard categories.

#### Step C: Inspecting Tables and Running Verification Queries
1. In the left **Navigator** pane, expand the **Schemas** tab.
2. Right-click inside the pane and select **Refresh All**. The schema `campus_lost_found` will appear.
3. Expand **campus_lost_found > Tables** to view all four tables: `users`, `categories`, `items`, and `claims`.
4. Right-click `items` and select **Select Rows - Limit 1000** to inspect stored records.

---

## 14. Complete Database Setup Instructions

Follow this step-by-step setup procedure on a Windows environment:

### Step 1: Install MySQL Community Server
Download and run the **MySQL Community Installer** (`mysql-installer-community-*.msi`) from the official MySQL website. Install **MySQL Server 8.0** or **8.4 LTS**.

### Step 2: Configure Server Instance
During setup:
- Choose **Development Computer** configuration.
- Retain the default port: **3306**.
- Set the root password and confirm that the Windows Service is set to start automatically (service name: `MySQL80` or `MySQL84`).

### Step 3: Install MySQL Workbench
From the MySQL Installer, select and install **MySQL Workbench 8.0+**.

### Step 4: Verify MySQL Windows Service Status
Open PowerShell as Administrator and verify that the service is running:
```powershell
Get-Service -Name "MySQL*"
```
If the status is `Stopped`, start the service:
```powershell
Start-Service -Name "MySQL80"
```

### Step 5: Execute Database Schema Script
In MySQL Workbench (or MySQL Command Line Client), execute `database/schema.sql`:
```powershell
Get-Content "database/schema.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
```

### Step 6: Execute Standard Category Seed Script
Execute `database/seed.sql`:
```powershell
Get-Content "database/seed.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
```

### Step 7: (Optional) Configure a Dedicated Database User
For production environments, create a dedicated application user with scoped permissions:
```sql
CREATE USER IF NOT EXISTS 'campus_app'@'localhost' IDENTIFIED BY 'SecureCampusPassword123!';
GRANT SELECT, INSERT, UPDATE, DELETE ON campus_lost_found.* TO 'campus_app'@'localhost';
FLUSH PRIVILEGES;
```

### Step 8: Configure Database Credentials in Application
Open `src/main/resources/db.properties` and verify local database settings:
```properties
db.url=jdbc:mysql://localhost:3306/campus_lost_found?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
db.user=root
db.password=YOUR_MYSQL_ROOT_PASSWORD
```

### Step 9: Launch the Application
Run `run.bat` or execute via Maven:
```cmd
mvn clean compile exec:java
```

### Step 10: Register Initial Administrator Account
1. On the application sign-in screen, click **"Register New Student Account"**.
2. Register an account with your university email (e.g., `admin@campus.edu`).
3. In MySQL Workbench, execute `database/admin_setup.sql`:
   ```sql
   USE campus_lost_found;
   UPDATE users SET role = 'ADMIN' WHERE email = 'admin@campus.edu';
   ```
4. Log out and log back in to access the administrator panel.

---

## 15. Database Security

1. **Defense Against SQL Injection:** All dynamic SQL queries use `PreparedStatement` with typed parameter binding. String concatenation is avoided across all DAOs.
2. **Cryptographic Password Storage:** Passwords are saved as salted, 60-character BCrypt hashes generated using jBCrypt (12 rounds of key stretching).
3. **Restricted Confidential Data Access:** Claimant identifying details are stored in `claims.identifying_details` and are only displayed to users with verified `ADMIN` roles in `AdminPanel.java`.
4. **Credential Externalization:** Database credentials reside in `db.properties` outside compiled code and are ignored by version control.
5. **Referential Integrity Enforcement:** Foreign keys with `ON DELETE CASCADE` and `ON DELETE RESTRICT` prevent orphaned records and protect category references.

---

## 16. Database Testing & Verification Queries

Use these queries in MySQL Workbench to verify database state during system testing:

```sql
USE campus_lost_found;

-- 1. Verify Registered Users and Roles
SELECT user_id, full_name, student_id, email, phone, role, created_at 
FROM users 
ORDER BY created_at DESC;

-- 2. Verify All Reported Items with Categories and Reporters
SELECT i.item_id, i.item_name, c.category_name, i.location, i.item_date, i.status,
       u.full_name AS reporter_name, u.role AS reporter_role
FROM items i
JOIN categories c ON i.category_id = c.category_id
JOIN users u ON i.reported_by = u.user_id
ORDER BY i.created_at DESC;

-- 3. Verify Active Found Belongings Eligible for Claiming
SELECT item_id, item_name, location, item_date, status 
FROM items 
WHERE status = 'FOUND';

-- 4. Verify Active Lost Belongings
SELECT item_id, item_name, location, item_date, status 
FROM items 
WHERE status = 'LOST';

-- 5. Verify Pending Claims Awaiting Administrator Verification
SELECT c.claim_id, c.item_id, i.item_name, u.full_name AS claimant_name,
       c.identifying_details, c.claim_status, c.created_at
FROM claims c
JOIN items i ON c.item_id = i.item_id
JOIN users u ON c.claimant_id = u.user_id
WHERE c.claim_status = 'PENDING'
ORDER BY c.created_at ASC;

-- 6. Verify Approved Claims and Confirm Item Status Synchronization
SELECT c.claim_id, c.item_id, i.item_name, i.status AS item_status,
       u.full_name AS claimant_name, admin_u.full_name AS reviewed_by_admin,
       c.admin_note, c.reviewed_at
FROM claims c
JOIN items i ON c.item_id = i.item_id
JOIN users u ON c.claimant_id = u.user_id
JOIN users admin_u ON c.reviewed_by = admin_u.user_id
WHERE c.claim_status = 'APPROVED';

-- 7. Verify Rejected Claims
SELECT c.claim_id, c.item_id, i.item_name, i.status AS item_status,
       u.full_name AS claimant_name, c.admin_note, c.reviewed_at
FROM claims c
JOIN items i ON c.item_id = i.item_id
JOIN users u ON c.claimant_id = u.user_id
WHERE c.claim_status = 'REJECTED';
```

---

## 17. Common Errors and Troubleshooting

| Diagnostic Error Message | Root Cause Analysis | Resolution Procedure |
| :--- | :--- | :--- |
| **`Communications link failure`** / **`Connection refused`** | The MySQL Server Windows service is stopped or port 3306 is inaccessible. | Open Windows Services (`services.msc`), find `MySQL80` (or `MySQL84`), and click **Start**. Ensure no firewall blocks loopback port 3306. |
| **`Access denied for user 'root'@'localhost'`** | Incorrect password configured in `db.properties`. | Update `db.password` in `src/main/resources/db.properties` with the correct local MySQL root password. |
| **`Unknown database 'campus_lost_found'`** | The schema has not been initialized. | Open MySQL Workbench, open `database/schema.sql`, and execute the script to create the database and tables. |
| **`Table 'campus_lost_found.items' doesn't exist`** | Schema creation was interrupted or skipped. | Re-execute `database/schema.sql` to build all four tables. |
| **`Cannot add or update a child row: a foreign key constraint fails`** | Attempting to insert an item with an invalid `category_id` or `reported_by`. | Ensure `seed.sql` has been executed to populate categories, and verify the user exists before reporting. |
| **`Cannot delete or update a parent row: a foreign key constraint fails`** | Attempted deletion of a category that still has associated items. | `categories` uses `ON DELETE RESTRICT`. Reassign or delete associated items before deleting the category. |
| **`Public Key Retrieval is not allowed`** | MySQL 8.0+ `caching_sha2_password` requires public key transfer over non-SSL connections. | Ensure `allowPublicKeyRetrieval=true` is present in the JDBC URL in `db.properties`. |
| **`ClassNotFoundException: com.mysql.cj.jdbc.Driver`** | MySQL Connector/J driver is missing from runtime classpath. | Run `mvn clean compile` or ensure `mysql-connector-j-8.4.0.jar` is present in the `lib/` directory. |

---

## 18. Limitations and Future Improvements

1. **Connection Pooling:**
   - *Current Status:* Individual DAO methods obtain and close discrete connections via `DriverManager.getConnection()`.
   - *Improvement:* Introduce a connection pool (such as **HikariCP**) to reuse active connections and reduce handshake overhead.
2. **Full-Text Search Indexing:**
   - *Current Status:* Substring searches use `LIKE '%keyword%'`, which prevents standard B+Tree index seeks.
   - *Improvement:* Add a MySQL `FULLTEXT` index on `items(item_name, description)` to support fast indexed keyword searches via `MATCH ... AGAINST`.
3. **Database Migration Versioning:**
   - *Current Status:* Schema initialization relies on manual script execution.
   - *Improvement:* Integrate schema migration tools like **Flyway** or **Liquibase** to automate versioned database updates.
4. **Historical Audit Tables:**
   - *Current Status:* State modifications overwrite existing table rows.
   - *Improvement:* Introduce an `audit_logs` table with database triggers to record historical changes for security review.

---

## 19. Conclusion

The database layer of the **Campus Lost & Found Management System** implements relational data management principles using **MySQL Community Server 8.4 LTS**, **InnoDB**, and **JDBC**. 

The schema enforces referential integrity across four normalized tables (`users`, `categories`, `items`, `claims`) using appropriate cascading constraints (`CASCADE`, `RESTRICT`, `SET NULL`). The Java DAO layer uses `PreparedStatement` to prevent SQL injection vulnerabilities, while jBCrypt protects student passwords. Multi-table SQL `JOIN` operations support clear data reporting in the UI, and ACID transactions with row-level locking protect the multi-step claim verification process against race conditions and inconsistent states.

---

## 20. Source and SQL References

| Database Table | SQL Script / File | Java DAO Class | Relevant Method | Primary SQL Operation | Functional Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`users`** | `database/schema.sql` | `UserDAO.java` | `createUser()` | `INSERT INTO users` | Persists registered user credentials and role. |
| **`users`** | `database/schema.sql` | `UserDAO.java` | `getUserByEmailOrStudentId()` | `SELECT ... WHERE email=? OR student_id=?` | Authenticates users during sign-in. |
| **`users`** | `database/admin_setup.sql`| `UserDAO.java` | `updateUserRole()` | `UPDATE users SET role=? WHERE user_id=?` | Promotes user to administrator role. |
| **`categories`**| `database/seed.sql` | `CategoryDAO.java`| `getAllCategories()` | `SELECT ... ORDER BY category_name ASC` | Populates category dropdown selection lists. |
| **`items`** | `database/schema.sql` | `ItemDAO.java` | `createItem()` | `INSERT INTO items` | Records new lost or found item reports. |
| **`items`** | `database/schema.sql` | `ItemDAO.java` | `searchAndFilterItems()` | `SELECT ... JOIN ... WHERE [dynamic] ORDER BY created_at DESC` | Powers multi-criteria directory search and filtering. |
| **`items`** | `database/schema.sql` | `ItemDAO.java` | `getStatistics()` | `SELECT status, COUNT(*) GROUP BY status` | Computes aggregated metric tallies for the dashboard. |
| **`claims`** | `database/schema.sql` | `ClaimDAO.java` | `createClaim()` | `INSERT INTO claims ... VALUES (?, ?, ?, 'PENDING')` | Submits ownership claims with confidential details. |
| **`claims`** | `database/schema.sql` | `ClaimDAO.java` | `hasPendingClaim()` | `SELECT COUNT(*) ... WHERE claim_status='PENDING'` | Prevents duplicate pending claims on the same item. |
| **`claims` / `items`** | `database/schema.sql` | `ClaimDAO.java` | `approveClaimTransaction()` | `SELECT ... FOR UPDATE`, `UPDATE claims`, `UPDATE items` | Atomically approves claim, marks item claimed, and rejects competing claims. |
| **`claims`** | `database/schema.sql` | `ClaimDAO.java` | `rejectClaim()` | `UPDATE claims SET claim_status='REJECTED' ...` | Rejects claim with administrator feedback while leaving item available. |

