# APPLICATION OF ADVANCED DATA STRUCTURES AND ALGORITHMS IN CAMPUS LOST & FOUND MANAGEMENT SYSTEM

**Document Code:** ADS-DOC-01  
**Project Title:** Campus Lost & Found Management System  
**Academic Module:** Advanced Data Structures and Algorithms (ADS)  
**Implementation Platform:** Java SE 17 (LTS), Java Swing, JDBC, MySQL Server 8.4 LTS  
**Target Repository:** `Lost&Found`  

---

## 1. Introduction

### 1.1 What Are Data Structures?
A **data structure** is a specialized format for organizing, processing, retrieving, and storing data in computer memory. Rather than treating raw information as unorganized streams of bits, data structures establish mathematical and logical relationships between discrete data elements. Data structures define both structural arrangement and the algorithmic operations permissible upon that data, such as insertion, deletion, lookup, traversal, and sorting.

### 1.2 Importance in Software Engineering
In software development, algorithmic efficiency cannot be separated from data structure design. The performance, memory footprint, scalability, and responsiveness of an application depend on choosing data structures whose operational characteristics match application access patterns. An optimal choice minimizes CPU instruction cycles and asymptotic time complexity ($O(1)$ or $O(\log n)$), whereas a suboptimal choice can cause severe latency bottlenecks ($O(n^2)$) as data volume expands.

### 1.3 Organizing and Processing Application Data
In desktop client-server applications, data structures act as intermediate representation layers bridging external relational database tables (stored on persistent disk) and graphical user interface components (rendered dynamically on screen). Incoming query results must be deserialized into in-memory object collections, filtered against user criteria, transformed into tabular models, and routed through business logic pipelines. Without structured data representations, relational records would require repeated disk access or inefficient string parsing.

### 1.4 Relevance to the Campus Lost & Found Management System
The **Campus Lost & Found Management System** addresses a common university workflow: managing reports of lost belongings, discovered items, claimant verification records, and administrative moderation actions across campus locations (libraries, lecture halls, cafeterias, sports complexes). The application processes heterogeneous entities:
- Standardized categories (e.g., Electronics, Bags, Keys, ID Cards)
- Item records with temporal, spatial, and categorization attributes
- Claimant verification requests containing confidential identifying details
- Aggregated metrics summarizing campus-wide lost-and-found statistics

To manage these entities with responsiveness in a desktop environment, the application combines Java Collection Framework data structures (`ArrayList`, `HashMap`, primitive arrays) with GUI table models (`DefaultTableModel`) and relational database indexing (B+Trees on InnoDB tables).

---

## 2. Data Structures Identified in the Project

A rigorous inspection of the project's Java source code reveals the concrete data structures utilized in the production implementation.

### 2.1 Summary of Evaluated Data Structures

| Data Structure | Implemented in Java Layer? | Primary Java Class / Package | Primary Purpose in System |
| :--- | :---: | :--- | :--- |
| **Arrays (Primitive 1D & 2D)** | **Yes** | Java Language Primitive (`String[]`, `Object[]`) | Table headers, SQL query parameter batches, main arguments |
| **ArrayList (`java.util.ArrayList`)** | **Yes** | `com.campus.lostfound.dao`, `ui` | In-memory entity buffers, dynamic SQL parameter lists, table row collections |
| **List Interface (`java.util.List`)** | **Yes** | `com.campus.lostfound.dao`, `service`, `ui` | Abstract collection interface decoupling DAO layers from callers |
| **HashMap (`java.util.HashMap`)** | **Yes** | `com.campus.lostfound.dao.ItemDAO`, `ui.MainFrame` | Key-value metric aggregations, navigation panel button lookups |
| **Map Interface (`java.util.Map`)** | **Yes** | `com.campus.lostfound.dao`, `ui` | Contract for key-value pair access |
| **Tabular Data Structure (`DefaultTableModel`)** | **Yes** | `javax.swing.table.DefaultTableModel` | Row-and-column 2D vector for Swing `JTable` rendering |
| **String & StringBuilder** | **Yes** | `java.lang.String`, `java.lang.StringBuilder` | Immutable entity descriptors and dynamic SQL query assembly |
| **LinkedList** | **No** | Not implemented | Sequential array lists provide superior cache locality and indexed access |
| **HashSet / TreeSet** | **No** | Not implemented | Unique constraints are enforced at database and SQL level |
| **Queue (Java `Queue` / `Deque`)** | **No (Explicit)** | Conceptual FIFO in SQL (`ORDER BY created_at ASC`) | Pending claims processed in FIFO order via SQL rather than Java Queue |
| **Stack (`java.util.Stack`)** | **No** | Not implemented | No undo/redo stack or LIFO processing required |
| **Tree (AVL, Red-Black, Trie)** | **No (Direct Java)** | Used internally by MySQL InnoDB (B+Tree) | Application layer relies on DB indexing rather than custom Java trees |
| **Graph (Adjacency Matrix/List)** | **No** | Not implemented | Campus locations are managed as discrete string attributes |

---

### 2.2 In-Depth Analysis of Implemented Data Structures

#### 1. Dynamic Array: `java.util.ArrayList<E>`

##### A. Definition
`ArrayList<E>` is a resizable-array implementation of Java's `List<E>` interface. It encapsulates a contiguous object array (`Object[] elementData`) that expands dynamically when capacity is exceeded.

##### B. Purpose
`ArrayList` serves as the primary container for transferring collections of entity objects (`Item`, `User`, `Category`, `Claim`) from JDBC `ResultSet` cursors into memory, and subsequently supplying them to UI components.

##### C. Why It Is Used
- Provides $O(1)$ random access by integer index, required when a user clicks row $i$ in a `JTable` and the application retrieves the corresponding entity from `displayedItems.get(selectedRow)`.
- Contiguous memory allocation minimizes CPU cache misses during sequential iteration.
- Low memory overhead compared to node-based structures like `LinkedList` (no forward/backward pointers).

##### D. How It Works
An `ArrayList` starts with an initial capacity (default 10). When an element is added and the internal array is full, the array undergoes dynamic resizing:
$$\text{newCapacity} = \text{oldCapacity} + (\text{oldCapacity} \gg 1)$$
This grows the array by approximately 50%, allocating a new contiguous block and copying existing references via `System.arraycopy()`. This geometric progression guarantees **amortized $O(1)$** insertion time.

##### E. Where It Is Used in the Project
1. `ItemDAO.java`: Storing retrieved items in `searchAndFilterItems()`, `getItemsByReporter()`, `getRecentItems()`.
2. `ItemDAO.java`: Accumulating dynamic SQL bind parameters in `List<Object> params = new ArrayList<>()`.
3. `CategoryDAO.java`: Storing category records in `getAllCategories()`.
4. `UserDAO.java`: Storing user accounts in `getAllUsers()`.
5. `ClaimDAO.java`: Storing claim records in `getClaimsByClaimant()`, `getPendingClaims()`, `getAllClaims()`.
6. UI Panels (`BrowseItemsPanel`, `MyReportsPanel`, `MyClaimsPanel`, `AdminPanel`): Holding local item references for table synchronization.

##### F. Relevant Classes and Methods
- `com.campus.lostfound.dao.ItemDAO.searchAndFilterItems(String, Integer, String, String)`
- `com.campus.lostfound.dao.ClaimDAO.getPendingClaims()`
- `com.campus.lostfound.ui.BrowseItemsPanel.refreshItems()`
- `com.campus.lostfound.ui.AdminPanel.refreshAllAdminData()`

##### G. Actual Code Example
From `src/main/java/com/campus/lostfound/dao/ItemDAO.java`:
```java
public List<Item> searchAndFilterItems(String keyword, Integer categoryId, String location, String status) throws SQLException {
    List<Item> items = new ArrayList<>();
    StringBuilder sql = new StringBuilder("SELECT ... FROM items i JOIN categories c ... WHERE 1=1 ");
    List<Object> params = new ArrayList<>();

    if (keyword != null && !keyword.trim().isEmpty()) {
        sql.append("AND (LOWER(i.item_name) LIKE ? OR LOWER(i.description) LIKE ?) ");
        String term = "%" + keyword.trim().toLowerCase() + "%";
        params.add(term);
        params.add(term);
    }
    // ...
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {

        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
        }
    }
    return items;
}
```

##### H. Input and Output
- **Input:** Dynamic query filter arguments (`keyword="umbrella"`, `categoryId=4`, `location="Library"`, `status="FOUND"`).
- **Output:** An `ArrayList<Item>` containing all matching `Item` entity objects.

##### I. Time Complexity
- Random Access (`get(i)`): $O(1)$
- Append (`add(element)`): Amortized $O(1)$, worst-case $O(n)$ during array reallocation
- Insertion/Deletion at arbitrary index (`add(i, e)`, `remove(i)`): $O(n)$ due to element shifting
- Iteration / Traversal: $O(n)$

##### J. Space Complexity
- Auxiliary Space: $O(n)$, where $n$ is the number of entity elements stored. Internal array holds extra capacity $\le 1.5n$.

---

#### 2. Hash Table / Associative Array: `java.util.HashMap<K, V>`

##### A. Definition
`HashMap<K, V>` is a hash-table-based implementation of Java's `Map<K, V>` interface. It stores entries as key-value pairs (`Map.Entry<K, V>`), mapping unique keys to corresponding values using bucket hashing.

##### B. Purpose
`HashMap` is employed in two distinct layers:
1. **Aggregated Metric Reporting:** To aggregate and return categorized item counts (`TOTAL`, `LOST`, `FOUND`, `CLAIMED`) computed by SQL `GROUP BY` queries in `ItemDAO.getStatistics()`.
2. **UI Navigation Registry:** To maintain a lookup table of active navigation buttons mapped by module identifier keys (`"DASHBOARD"`, `"BROWSE"`, `"ADMIN"`) in `MainFrame.java`.

##### C. Why It Is Used
- Allows $O(1)$ average time complexity for both key insertion and lookup.
- Provides clean semantic retrieval: `stats.get("FOUND")` or `navButtons.get(panelKey)` avoids error-prone index-based lookups or linear branching.
- Decouples statistical aggregation from positional dependencies.

##### D. How It Works
1. When `put(key, value)` is executed, the hash code of the key is computed using `key.hashCode()`.
2. A supplementary bit-mixing hash function spreads bits:
   $$h = \text{hash}(key) = \text{hashCode} \oplus (\text{hashCode} \ggg 16)$$
3. The bucket index is calculated via bitwise AND with table length $M$ (where $M = 2^k$):
   $$\text{index} = (M - 1) \ \& \ h$$
4. In the event of hash collisions, entries in the same bucket form a singly linked list. If a bucket's chain exceeds the threshold (8 elements) and total map capacity $\ge 64$, the bin converts into a Red-Black balanced tree ($O(\log k)$ worst-case lookup).

##### E. Where It Is Used in the Project
1. `ItemDAO.java` in method `getStatistics()`: Returns metric tallies.
2. `MainFrame.java`: Maintains mapping of navigation buttons (`Map<String, JButton> navButtons = new HashMap<>()`).

##### F. Actual Code Example
From `src/main/java/com/campus/lostfound/dao/ItemDAO.java`:
```java
public Map<String, Integer> getStatistics() throws SQLException {
    Map<String, Integer> stats = new HashMap<>();
    stats.put("TOTAL", 0);
    stats.put("LOST", 0);
    stats.put("FOUND", 0);
    stats.put("CLAIMED", 0);

    String sql = "SELECT status, COUNT(*) AS cnt FROM items GROUP BY status";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        int total = 0;
        while (rs.next()) {
            String st = rs.getString("status");
            int count = rs.getInt("cnt");
            stats.put(st.toUpperCase(), count);
            total += count;
        }
        stats.put("TOTAL", total);
    }
    return stats;
}
```

From `src/main/java/com/campus/lostfound/ui/MainFrame.java`:
```java
private final Map<String, JButton> navButtons = new HashMap<>();

private void addNavButton(JPanel sidebar, String label, String panelKey) {
    JButton btn = new JButton(label);
    // ...
    btn.addActionListener(e -> showPanel(panelKey));
    navButtons.put(panelKey, btn);
    sidebar.add(btn);
}
```

##### G. Input and Output
- **Input:** Aggregation query result set mapping `status` $\rightarrow$ `COUNT(*)`.
- **Output:** A `Map<String, Integer>` containing:
  `{"TOTAL": 42, "LOST": 18, "FOUND": 19, "CLAIMED": 5}`.

##### H. Time Complexity
- Insertion (`put`): $O(1)$ average, $O(n)$ worst-case under catastrophic hash collisions
- Lookup (`get`): $O(1)$ average, $O(\log k)$ with treeified bins, $O(n)$ worst-case
- Deletion (`remove`): $O(1)$ average

##### I. Space Complexity
- Auxiliary Space: $O(k)$, where $k$ is the number of distinct keys stored (e.g., 4 metric categories or 8 navigation buttons).

---

#### 3. Primitive Arrays: `T[]`

##### A. Definition
A primitive array in Java is a fixed-size, contiguous memory structure holding elements of a uniform data type (`String[]`, `Object[]`).

##### B. Purpose
Used for fixed-dimension data structures known at compile time:
1. Column name headers for GUI table construction (`String[] cols`).
2. Main method execution parameters (`String[] args`).
3. Static status option sets for combo boxes (`new String[]{"All Statuses", "LOST", "FOUND", "CLAIMED"}`).

##### C. Why It Is Used
- Has minimal memory overhead with zero object wrapper cost.
- Fixed length provides immutable dimensions for table headers.
- Direct pointer arithmetic guarantees constant-time $O(1)$ access.

##### D. Where It Is Used in the Project
- `BrowseItemsPanel.java`: `String[] columns = {"ID", "Item Name", "Category", "Description", "Location", "Date", "Status", "Reporter"};`
- `MyReportsPanel.java`: `String[] cols = {"ID", "Item Name", "Category", "Location", "Date", "Status", "Last Updated"};`
- `MyClaimsPanel.java`: `String[] cols = {"Claim ID", "Item ID", "Item Name", "Category", "Location", "Claim Status", "Submitted", "Admin Reviewer", "Admin Notes"};`
- `AdminPanel.java`: Column arrays for pending claims, items, accounts, and history.

##### E. Time and Space Complexity
- Element Access (`arr[i]`): $O(1)$
- Memory Overhead: Fixed $O(c)$ contiguous allocation where $c$ is the fixed length.

---

#### 4. Tabular Model: `javax.swing.table.DefaultTableModel`

##### A. Definition
`DefaultTableModel` is a concrete implementation of `TableModel` that stores tabular data using a nested collection: a `Vector<Vector<Object>>` (two-dimensional dynamic array).

##### B. Purpose
Serves as the data-binding model connecting in-memory Java entity lists to the visual Swing `JTable` component.

##### C. How It Works
When items or claims are fetched from the database:
1. The table model's row count is cleared (`tableModel.setRowCount(0)`).
2. Each entity from the `ArrayList` is transformed into an `Object[]` row representation:
   ```java
   tableModel.addRow(new Object[]{
       item.getItemId(),
       item.getItemName(),
       item.getCategoryName(),
       item.getDescription(),
       item.getLocation(),
       item.getItemDate(),
       item.getStatus(),
       item.getReporterName()
   });
   ```
3. The model fires a `TableModelEvent` that causes the `JTable` to repaint with the updated rows.

##### D. Time and Space Complexity
- Clear Rows (`setRowCount(0)`): $O(r)$ where $r$ is the previous row count
- Append Row (`addRow`): Amortized $O(1)$ per row; $O(r \cdot c)$ for entire table population
- Space Complexity: $O(r \cdot c)$ where $r$ is rows and $c$ is columns

---

## 3. Application of Data Structures Across Modules

### 3.1 Displaying Item Records (`BrowseItemsPanel`)
When a student opens the Browse Belongings module:
1. `ItemDAO.searchAndFilterItems()` fetches records and serializes each row into an `Item` object stored within an `ArrayList<Item>`.
2. The `ArrayList<Item>` is held in member variable `displayedItems`.
3. Simultaneously, each `Item` is decomposed into an array of cell values (`Object[]`) and inserted into `DefaultTableModel`.
4. When the user clicks row index $k$, `displayedItems.get(k)` retrieves the exact `Item` object in $O(1)$ time, enabling the "View Full Details" or "Claim This Item" actions.

```
+------------------+         +---------------------+         +---------------------+
|   MySQL Result   | ------> |  ArrayList<Item>    | ------> |  DefaultTableModel  |
|   (JDBC Wire)    |         |  (Memory Cache)     |         |  (JTable Visuals)   |
+------------------+         +---------------------+         +---------------------+
                                       |
                                       | User selects row k
                                       v
                              displayedItems.get(k) -> O(1)
```

### 3.2 Managing User Records (`AdminPanel`)
In the administrator panel:
- `userDAO.getAllUsers()` returns `List<User>` implemented as an `ArrayList<User>`.
- Client-side linear filtering searches through `allUsersList` when the administrator types into `userSearchField`:
  ```java
  for (User u : allUsersList) {
      if (u.getFullName().toLowerCase().contains(query) ||
          u.getStudentId().toLowerCase().contains(query) ||
          u.getEmail().toLowerCase().contains(query)) {
          // add to table model
      }
  }
  ```
- This maintains responsive interactive search without executing repetitive database queries on every keystroke.

### 3.3 Dashboard Metric Aggregation (`DashboardPanel`)
The dashboard retrieves campus-wide item metrics using `Map<String, Integer>`:
- The SQL query performs `GROUP BY status`.
- Results are mapped directly into a `HashMap<String, Integer>`.
- The GUI extracts each metric using keys (`"TOTAL"`, `"LOST"`, `"FOUND"`, `"CLAIMED"`) in $O(1)$ time:
  ```java
  Map<String, Integer> stats = itemDAO.getStatistics();
  totalItemsVal.setText(String.valueOf(stats.getOrDefault("TOTAL", 0)));
  lostItemsVal.setText(String.valueOf(stats.getOrDefault("LOST", 0)));
  ```

### 3.4 Claim Records and Verification Pipeline (`ClaimDAO` & `AdminPanel`)
Verification claims pass through an in-memory queue representation:
- Pending claims are fetched via `getPendingClaims()`, sorted chronologically by `created_at ASC`.
- Stored as `ArrayList<Claim> pendingClaimsList`.
- When an administrator selects a claim, its confidential field `claim.getIdentifyingDetails()` is rendered into a non-editable `JTextArea` for private examination.

---

## 4. Searching Algorithms

The application combines **database-side index/pattern searching** with **in-memory linear filtering**.

### 4.1 Searching Mechanisms Implemented

| Search Target | Mechanism | Executing Layer | Algorithmic Technique | Time Complexity |
| :--- | :--- | :--- | :--- | :--- |
| **Item Name & Description** | Dynamic SQL `LIKE ?` | MySQL InnoDB Engine | Parameterized B+Tree / Full Scan | $O(N)$ table scan |
| **Item Category** | SQL Equality `i.category_id = ?` | MySQL InnoDB Engine | Secondary B+Tree Index Lookup (`idx_items_category`) | $O(\log N + M)$ |
| **Item Status** | SQL Equality `i.status = ?` | MySQL InnoDB Engine | Secondary B+Tree Index Lookup (`idx_items_status`) | $O(\log N + M)$ |
| **Location** | Dynamic SQL `LIKE ?` | MySQL InnoDB Engine | Parameterized Pattern Scan | $O(N)$ |
| **Registered User Search** | In-Memory Substring Scan | Java Application Layer | Sequential Linear Search (`String.contains`) | $O(U \cdot L)$ |
| **Admin Item Search** | In-Memory Substring Scan | Java Application Layer | Sequential Linear Search (`String.contains`) | $O(I \cdot L)$ |

---

### 4.2 Database-Side Dynamic Multi-Criteria Search (`ItemDAO`)

#### A. Explanation
When browsing items, a user can enter a keyword, select a category from a dropdown, choose an item status (`LOST`, `FOUND`, `CLAIMED`), and specify a campus location. The application dynamically constructs a SQL query using a `StringBuilder` and binds arguments through a parameterized `PreparedStatement`.

#### B. Algorithmic Steps
1. Initialize base query with join predicates: `WHERE 1=1`.
2. Instantiate `List<Object> params = new ArrayList<>()`.
3. Check `keyword`: If present, append `AND (LOWER(i.item_name) LIKE ? OR LOWER(i.description) LIKE ?)` and add `"%keyword%"` to `params` twice.
4. Check `categoryId`: If $> 0$, append `AND i.category_id = ?` and add `categoryId` to `params`.
5. Check `location`: If present, append `AND LOWER(i.location) LIKE ?` and add `"%location%"` to `params`.
6. Check `status`: If not `"ALL"`, append `AND i.status = ?` and add `status` to `params`.
7. Append `ORDER BY i.created_at DESC`.
8. Loop through `params` and call `ps.setObject(index, value)`.
9. Execute query via `ps.executeQuery()` and parse the cursor.

#### C. Concrete Execution Example
- **User Inputs:** Keyword: `"wallet"`, Category: `Bags (ID: 4)`, Location: `"Library"`, Status: `"LOST"`.
- **Generated Query:**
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
  ORDER BY i.created_at DESC
  ```
- **Bound Parameters:**
  `[1: "%wallet%", 2: "%wallet%", 3: 4, 4: "%library%", 5: "LOST"]`

#### D. Time and Space Complexity
- **Application Level:** $O(p)$ to assemble string and bind parameters, where $p \le 5$.
- **Database Level:** Because wildcard `%` is prefixed (`%wallet%`), the database cannot perform a leading-edge index seek on `idx_items_name`. Instead, the database uses secondary B+Tree indexes on `category_id` and `status` to narrow candidate rows, followed by evaluation of the `LIKE` pattern on the remainder. Total DB time complexity is $O(N)$ worst-case (table scan) or $O(\log N + K)$ when filtered via indexed category/status.
- **Space Complexity:** $O(M)$ where $M$ is the number of matching records loaded into memory.

---

### 4.3 In-Memory Linear Search (`AdminPanel`)

#### A. Explanation
In the administrator panel's "Registered Accounts" tab, the complete user directory is loaded once into `allUsersList = new ArrayList<User>()`. When the administrator types into `userSearchField`, the client performs in-memory sequential filtering without re-querying the database.

#### B. Java Source Implementation
From `src/main/java/com/campus/lostfound/ui/AdminPanel.java`:
```java
private void filterUsersTable(String query) {
    usersModel.setRowCount(0);
    String q = query != null ? query.trim().toLowerCase() : "";

    for (User u : allUsersList) {
        if (q.isEmpty() ||
            u.getFullName().toLowerCase().contains(q) ||
            u.getStudentId().toLowerCase().contains(q) ||
            u.getEmail().toLowerCase().contains(q)) {

            usersModel.addRow(new Object[]{
                u.getUserId(),
                u.getFullName(),
                u.getStudentId(),
                u.getEmail(),
                u.getPhone(),
                u.getRole(),
                u.getCreatedAt()
            });
        }
    }
}
```

#### C. Complexity Analysis
- **Algorithm:** Linear Sequential Scan with Boyer-Moore / Knuth-Morris-Pratt substring matching embedded within Java's `String.contains()` / `String.indexOf()`.
- **Time Complexity:** $O(U \cdot L)$ where $U$ is total users in memory and $L$ is average string length. Given campus user volumes ($U \approx 1,000$ to $10,000$), this runs in $< 5 \text{ ms}$, ensuring zero keystroke lag in the GUI.
- **Space Complexity:** $O(1)$ auxiliary space beyond the filtered table rows.

---

## 5. Sorting Algorithms

The project architecture relies on **database-level sorting** via SQL `ORDER BY` clauses rather than executing manual sorting algorithms (such as QuickSort, MergeSort, or BubbleSort) in Java.

### 5.1 Sorting Operations Implemented

| Operation | Sorting Attribute | Direction | Technique / Engine | Justification |
| :--- | :--- | :---: | :--- | :--- |
| **All Belongings Browsing** | `i.created_at` | DESC | Database B+Tree / Filesort | Most recent items appear first |
| **Personal Student Reports** | `i.created_at` | DESC | Database B+Tree / Filesort | Latest reports visible at top |
| **Category Dropdowns** | `category_name` | ASC | Database B+Tree (`UNIQUE` index) | Alphabetical order for UI dropdown |
| **Pending Claims Queue** | `c.created_at` | ASC | Database B+Tree / Filesort | FIFO order: oldest claims reviewed first |
| **Audit Claims History** | `c.created_at` | DESC | Database B+Tree / Filesort | Historical logs displayed chronologically |
| **User Directory** | `u.created_at` | DESC | Database B+Tree / Filesort | Newly registered users appear first |

### 5.2 Technical Analysis of SQL Sorting vs. In-Memory Java Sorting
1. **Offloading CPU Cycles:** Relational database engines (MySQL InnoDB) optimize `ORDER BY` using index-ordered scans. When an index exists on the sorting column (e.g., `INDEX idx_items_date` or `category_name UNIQUE`), the engine traverses leaf pages of the B+Tree in sequential order, achieving sorting in **$O(N)$** linear time without extra sorting steps.
2. **Filesort Mechanism:** In the absence of an applicable index, MySQL uses an optimized external merge sort algorithm (**Filesort**). Filesort allocates memory buffers (`sort_buffer_size`) and performs multi-way merge sort ($O(N \log N)$), which is optimized in C++ and outperforms un-indexed Java-side collection sorting.
3. **Paging and Limiting:** In queries such as `ItemDAO.getRecentItems(int limit)`, appending `ORDER BY i.created_at DESC LIMIT ?` enables MySQL to terminate index scanning immediately after retrieving `limit` tuples, achieving $O(k)$ time complexity rather than sorting all records.

---

## 6. Algorithmic Workflow

Below are the algorithmic step-by-step procedures and matching pseudocode for the primary operations in the application.

### 6.1 User Registration Workflow

```
[Start]
   │
   ▼
Enter: Full Name, Student ID, Email, Phone, Password, Confirm Password
   │
   ▼
[Step 1: Client Validation]
   ├── Is any field empty? ──> Yes ──> Throw IllegalArgumentException
   ├── Email matches RFC 5322 regex? ──> No ──> Throw IllegalArgumentException
   ├── Student ID length in [3, 50]? ──> No ──> Throw IllegalArgumentException
   ├── Phone matches numeric regex? ──> No ──> Throw IllegalArgumentException
   ├── Password length >= 6? ──> No ──> Throw IllegalArgumentException
   └── Password == Confirm Password? ──> No ──> Throw IllegalArgumentException
   │
   ▼ (Valid Input)
[Step 2: Database Uniqueness Verification]
   ├── UserDAO.isEmailTaken(email)? ──> Yes ──> Error: Email Already Registered
   └── UserDAO.isStudentIdTaken(studentId)? ──> Yes ──> Error: Student ID Already Registered
   │
   ▼ (Unique)
[Step 3: Password Cryptographic Hashing]
   hash = BCrypt.hashpw(password, BCrypt.gensalt(12))
   │
   ▼
[Step 4: Persistence via JDBC]
   UserDAO.createUser(User[fullName, studentId, email, phone, hash, role='STUDENT'])
   INSERT INTO users VALUES (?, ?, ?, ?, ?, 'STUDENT')
   Retrieve auto-generated user_id
   │
   ▼
[End: Account Created Successfully]
```

#### Pseudocode: User Registration
```text
ALGORITHM StudentRegistration(fullName, studentId, email, phone, password, confirmPassword)
BEGIN
    IF IsNullOrEmpty(fullName) THEN
        RAISE EXCEPTION "Full Name is required"
    IF NOT MatchesPattern(email, "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$") THEN
        RAISE EXCEPTION "Invalid university email format"
    IF Length(Trim(studentId)) < 3 OR Length(Trim(studentId)) > 50 THEN
        RAISE EXCEPTION "Student ID must be between 3 and 50 characters"
    IF Length(password) < 6 THEN
        RAISE EXCEPTION "Password must be at least 6 characters"
    IF password != confirmPassword THEN
        RAISE EXCEPTION "Passwords do not match"

    // Verify uniqueness
    IF UserDAO.isEmailTaken(email) THEN
        RAISE EXCEPTION "Email already registered"
    IF UserDAO.isStudentIdTaken(studentId) THEN
        RAISE EXCEPTION "Student ID already registered"

    // Key stretching hashing
    passwordHash <- BCrypt.hashPassword(password, logRounds = 12)

    newUser <- NEW User(fullName, studentId, email, phone, passwordHash, "STUDENT")
    userId <- UserDAO.createUser(newUser)

    RETURN userId
END
```

---

### 6.2 User Authentication Workflow

```
[Start]
   │
   ▼
Input: Identifier (Email OR Student ID), Plaintext Password
   │
   ▼
[Step 1: Check Non-Empty Inputs]
   └── Identifier or Password empty? ──> Yes ──> Reject with Error
   │
   ▼
[Step 2: Database Record Retrieval]
   Query: SELECT * FROM users WHERE LOWER(email)=? OR LOWER(student_id)=?
   ├── User Record Found? ──> No ──> Error: User not found
   │
   ▼ (User Found)
[Step 3: BCrypt Hash Verification]
   valid = BCrypt.checkpw(plaintextPassword, user.getPasswordHash())
   ├── valid == true? ──> No ──> Error: Invalid password
   │
   ▼ (Valid Credentials)
[Step 4: Session State & Navigation]
   AuthService.getInstance().setCurrentUser(user)
   IF user.role == 'ADMIN' THEN
       Enable Administration Sidebar Tab & Elevated Badge
   ELSE
       Render Standard Student Portal
   Open MainFrame; Dispose LoginFrame
   │
   ▼
[End: User Logged In]
```

#### Pseudocode: User Login
```text
ALGORITHM AuthenticateUser(identifier, plaintextPassword)
BEGIN
    IF IsNullOrEmpty(identifier) OR IsNullOrEmpty(plaintextPassword) THEN
        RAISE EXCEPTION "Credentials cannot be empty"

    user <- UserDAO.getUserByEmailOrStudentId(Trim(identifier))
    IF user IS NULL THEN
        RAISE EXCEPTION "Invalid login credentials. User not found."

    // Verify salted cryptographic hash
    isValid <- BCrypt.checkPassword(plaintextPassword, user.passwordHash)
    IF NOT isValid THEN
        RAISE EXCEPTION "Invalid password. Please check your credentials."

    AuthService.setCurrentUser(user)
    RETURN user
END
```

---

### 6.3 Reporting a Lost or Found Item

```text
ALGORITHM ReportItem(currentUser, mode, itemName, categoryId, description, location, itemDateStr)
BEGIN
    IF currentUser IS NULL THEN
        RAISE EXCEPTION "Authentication required"

    IF IsNullOrEmpty(itemName) OR Length(Trim(itemName)) < 3 THEN
        RAISE EXCEPTION "Item name must be at least 3 characters"
    IF categoryId IS NULL OR categoryId <= 0 THEN
        RAISE EXCEPTION "Please select a valid item category"
    IF IsNullOrEmpty(description) OR Length(Trim(description)) < 5 THEN
        RAISE EXCEPTION "Description must provide at least 5 characters"
    IF IsNullOrEmpty(location) THEN
        RAISE EXCEPTION "Location is required"

    TRY
        parsedDate <- ParseLocalDate(itemDateStr, "yyyy-MM-dd")
    CATCH DateTimeParseException
        RAISE EXCEPTION "Invalid date format. Use YYYY-MM-DD"

    IF parsedDate > CurrentLocalDate() THEN
        RAISE EXCEPTION "Date cannot be in the future"

    itemStatus <- (mode == "FOUND") ? "FOUND" : "LOST"

    newItem <- NEW Item(
        reportedBy  <- currentUser.userId,
        categoryId  <- categoryId,
        itemName    <- Trim(itemName),
        description <- Trim(description),
        location    <- Trim(location),
        itemDate    <- ConvertToSqlDate(parsedDate),
        status      <- itemStatus
    )

    itemId <- ItemDAO.createItem(newItem)
    RETURN itemId
END
```

---

## 7. Claim Verification Algorithm

The verification of ownership claims is the core business process of the application. It preserves claimant privacy while preventing fraudulent and duplicate claims.

### 7.1 Confidential Verification Architecture
1. **Two-Step Privacy Model:** In public item listings (`BrowseItemsPanel`), found belongings display general descriptors (e.g., *"Black Apple iPhone found on Level 2 Library"*). 
2. **Private Identifying Details:** When a claimant submits a claim, they must supply non-public verification details (e.g., lock-screen wallpaper, unique scratches, serial numbers, case contents).
3. **Restricted Visibility:** The `identifying_details` column is hidden from regular students. It is queryable and visible **only** to users with the `ADMIN` role via `AdminPanel.java`.

---

### 7.2 Claim Submission Algorithm (`ClaimService.submitClaim`)

```
[Student clicks "Claim This Item" on selected FOUND item]
   │
   ▼
[Precondition Checks]
   ├── User is logged in? ──> No ──> Reject: Must be logged in
   ├── Identifying details length >= 10? ──> No ──> Reject: Details too brief
   ├── Item exists in database? ──> No ──> Reject: Item not found
   ├── Item status == 'FOUND'? ──> No ──> Reject: Only FOUND items claimable
   ├── item.reportedBy == claimant.userId? ──> Yes ──> Reject: Cannot claim self-reported item
   └── hasPendingClaim(itemId, claimantId)? ──> Yes ──> Reject: Duplicate pending claim
   │
   ▼ (All Rules Passed)
INSERT INTO claims (item_id, claimant_id, identifying_details, claim_status)
VALUES (?, ?, ?, 'PENDING')
   │
   ▼
[Claim Registered: Status PENDING]
```

#### Pseudocode: Claim Submission
```text
ALGORITHM SubmitClaim(itemId, claimant, identifyingDetails)
BEGIN
    IF claimant IS NULL THEN
        RAISE EXCEPTION "You must be logged in to submit a claim."
    IF IsNullOrEmpty(identifyingDetails) OR Length(Trim(identifyingDetails)) < 10 THEN
        RAISE EXCEPTION "Provide detailed identifying information (at least 10 characters)."

    item <- ItemDAO.getItemById(itemId)
    IF item IS NULL THEN
        RAISE EXCEPTION "The selected item no longer exists."
    IF item.status != "FOUND" THEN
        RAISE EXCEPTION "Only items currently marked as 'FOUND' can be claimed."
    IF item.reportedBy == claimant.userId THEN
        RAISE EXCEPTION "You cannot submit a claim for an item you reported finding."
    IF ClaimDAO.hasPendingClaim(itemId, claimant.userId) THEN
        RAISE EXCEPTION "You already have an active pending claim for this item."

    newClaim <- NEW Claim(itemId, claimant.userId, Trim(identifyingDetails))
    claimId  <- ClaimDAO.createClaim(newClaim)
    RETURN claimId
END
```

---

### 7.3 Atomic Claim Approval Algorithm (`ClaimDAO.approveClaimTransaction`)

Approving a claim changes multiple database entities. To prevent race conditions (such as two administrators approving different claims for the same item simultaneously), the approval operates inside a **strict ACID transaction** with pessimistic row locking.

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Campus Administrator
    participant UI as AdminPanel
    participant Service as ClaimService
    participant DAO as ClaimDAO
    participant DB as MySQL InnoDB

    Admin->>UI: Selects Pending Claim & Clicks "Approve Claim"
    UI->>Service: approveClaim(claimId, adminUser, adminNote)
    Service->>Service: Check adminUser.isAdmin() == true
    Service->>DAO: approveClaimTransaction(claimId, itemId, adminId, note)
    
    DAO->>DB: Connection.setAutoCommit(false) [BEGIN TRANSACTION]
    
    rect rgb(240, 248, 255)
        Note over DAO,DB: Step 1: Pessimistic Row Lock
        DAO->>DB: SELECT status FROM items WHERE item_id = ? FOR UPDATE
        DB-->>DAO: status = 'FOUND' (Item locked)
    end

    rect rgb(230, 255, 230)
        Note over DAO,DB: Step 2: Update Claim to APPROVED
        DAO->>DB: UPDATE claims SET claim_status='APPROVED', reviewed_by=?, admin_note=?, reviewed_at=NOW() WHERE claim_id=?
        DB-->>DAO: 1 row updated
    end

    rect rgb(255, 255, 230)
        Note over DAO,DB: Step 3: Update Item Status to CLAIMED
        DAO->>DB: UPDATE items SET status='CLAIMED' WHERE item_id=?
        DB-->>DAO: 1 row updated
    end

    rect rgb(255, 240, 240)
        Note over DAO,DB: Step 4: Cascade Rejection of Competing Claims
        DAO->>DB: UPDATE claims SET claim_status='REJECTED', reviewed_by=?, admin_note='Item claimed by another verified claimant.' WHERE item_id=? AND claim_id!=? AND claim_status='PENDING'
        DB-->>DAO: K rows updated (competing claims closed)
    end

    DAO->>DB: Connection.commit() [COMMIT TRANSACTION]
    DAO->>DB: Connection.setAutoCommit(true)
    DAO-->>Service: Return true (Success)
    Service-->>UI: Approval Completed
    UI->>Admin: Display Success Dialog & Refresh Pending Queue
```

#### Pseudocode: Atomic Approval Transaction
```text
ALGORITHM ApproveClaimTransaction(claimId, itemId, adminId, adminNote)
BEGIN
    conn <- DatabaseConnection.getConnection()
    TRY
        conn.setAutoCommit(FALSE) // Begin ACID Transaction

        // Step 1: Lock row and verify current availability
        stmt1 <- conn.prepareStatement("SELECT status FROM items WHERE item_id = ? FOR UPDATE")
        stmt1.setInt(1, itemId)
        rs <- stmt1.executeQuery()
        IF NOT rs.next() THEN
            conn.rollback()
            RAISE EXCEPTION "Associated item not found."
        currentStatus <- rs.getString("status")
        IF currentStatus == "CLAIMED" THEN
            conn.rollback()
            RAISE EXCEPTION "Item has already been claimed and resolved."

        // Step 2: Mark claim as APPROVED
        stmt2 <- conn.prepareStatement(
            "UPDATE claims SET claim_status = 'APPROVED', reviewed_by = ?, " +
            "admin_note = ?, reviewed_at = CURRENT_TIMESTAMP WHERE claim_id = ?"
        )
        stmt2.setInt(1, adminId)
        stmt2.setString(2, adminNote)
        stmt2.setInt(3, claimId)
        affected <- stmt2.executeUpdate()
        IF affected == 0 THEN
            conn.rollback()
            RAISE EXCEPTION "Claim update failed."

        // Step 3: Mark item as CLAIMED
        stmt3 <- conn.prepareStatement("UPDATE items SET status = 'CLAIMED' WHERE item_id = ?")
        stmt3.setInt(1, itemId)
        stmt3.executeUpdate()

        // Step 4: Automatically reject all other pending claims on this item
        stmt4 <- conn.prepareStatement(
            "UPDATE claims SET claim_status = 'REJECTED', reviewed_by = ?, " +
            "admin_note = 'Item claimed by another verified claimant.', " +
            "reviewed_at = CURRENT_TIMESTAMP " +
            "WHERE item_id = ? AND claim_id != ? AND claim_status = 'PENDING'"
        )
        stmt4.setInt(1, adminId)
        stmt4.setInt(2, itemId)
        stmt4.setInt(3, claimId)
        stmt4.executeUpdate()

        conn.commit() // Commit All Operations Atomically
        RETURN TRUE

    CATCH SQLException e
        IF conn IS NOT NULL THEN
            conn.rollback() // Rollback on any failure
        RAISE e
    FINALLY
        IF conn IS NOT NULL THEN
            conn.setAutoCommit(TRUE)
            conn.close()
    END
END
```

---

## 8. Time and Space Complexity Analysis

The following complexity table reflects the actual project implementation, distinguishing between Java-side application complexity and MySQL database execution complexity.

| Operational Task | Implementation Method / Class | Java-Side Time Complexity | Database Execution Time Complexity | Total Space Complexity | Performance Influenced By |
| :--- | :--- | :---: | :---: | :---: | :--- |
| **User Registration** | `UserDAO.createUser` | $O(1)$ | $O(\log U)$ | $O(1)$ | Unique B+Tree indexes on `email` and `student_id` |
| **Password Hashing** | `PasswordUtil.hashPassword` | $O(2^{12}) \approx O(1)$ | N/A (CPU bound) | $O(1)$ | BCrypt key stretching cost factor (12 rounds) |
| **User Authentication** | `AuthService.login` | $O(1)$ | $O(\log U)$ | $O(1)$ | B+Tree secondary index seek on `email` / `student_id` |
| **Category Retrieval** | `CategoryDAO.getAllCategories` | $O(C)$ | $O(C)$ | $O(C)$ | Small constant table size ($C = 8$ standard categories) |
| **Item Reporting** | `ItemDAO.createItem` | $O(1)$ | $O(\log I)$ | $O(1)$ | Clustered index insert on auto-increment `item_id` |
| **Search by Item Name** | `ItemDAO.searchAndFilterItems` | $O(M)$ | $O(I)$ worst-case | $O(M)$ | Full table scan due to leading wildcard `%name%` |
| **Filter by Category & Status** | `ItemDAO.searchAndFilterItems` | $O(M)$ | $O(\log I + M)$ | $O(M)$ | Secondary B+Tree indexes `idx_items_category`, `idx_items_status` |
| **Dashboard Metrics** | `ItemDAO.getStatistics` | $O(1)$ | $O(I)$ or $O(S \log I)$ | $O(S)$ | `GROUP BY status` leveraging `idx_items_status` ($S \le 3$) |
| **Recent Items Retrieval** | `ItemDAO.getRecentItems(limit)` | $O(k)$ | $O(k \log I)$ | $O(k)$ | `ORDER BY created_at DESC LIMIT k` ($k = 5$) |
| **Claim Submission** | `ClaimDAO.createClaim` | $O(1)$ | $O(\log C_l)$ | $O(1)$ | Clustered index insert on `claims` table |
| **Duplicate Claim Check** | `ClaimDAO.hasPendingClaim` | $O(1)$ | $O(\log C_l)$ | $O(1)$ | Composite index evaluation on `(item_id, claimant_id, status)` |
| **Atomic Claim Approval** | `ClaimDAO.approveClaimTransaction` | $O(1)$ | $O(\log I + \log C_l + K)$ | $O(1)$ | Row locking (`FOR UPDATE`) and batch rejection of $K$ competing claims |
| **Claim Rejection** | `ClaimDAO.rejectClaim` | $O(1)$ | $O(\log C_l)$ | $O(1)$ | Direct primary key update on `claim_id` |
| **Admin User Filtering** | `AdminPanel.filterUsersTable` | $O(U \cdot L)$ | $O(1)$ (In-Memory) | $O(1)$ | Sequential scan of in-memory `ArrayList<User>` |
| **JTable Population** | `DefaultTableModel.addRow` | $O(R \cdot C_{cols})$ | N/A | $O(R \cdot C_{cols})$ | Swing GUI 2D vector allocation in client memory |

*Note: In the notation above, $U = \text{total users}$, $I = \text{total items}$, $C_l = \text{total claims}$, $M = \text{matching items returned}$, $C = \text{categories count}$, $R = \text{table rows rendered}$, and $L = \text{average string character length}$.*

---

## 9. Advantages of the Selected Data Structures

1. **Simplicity and Maintainability:** Standard Java Collections (`ArrayList`, `HashMap`) avoid the complexity and overhead of external collection libraries.
2. **Predictable Memory Footprint:** The combination of `ArrayList` and `DefaultTableModel` allocates memory proportionally to query result size ($O(n)$) without pointer indirection overhead.
3. **Cache-Friendly Traversals:** `ArrayList` stores contiguous references in memory, maximizing hardware L1/L2 cache locality during table rendering and list traversals.
4. **Index-Based UI Synchronization:** When a user clicks a row in `JTable`, the row index matches the `ArrayList` index, enabling constant-time $O(1)$ object resolution (`displayedItems.get(row)`).
5. **Separation of Architectural Roles:** Memory-intensive sorting and multi-attribute filtering are delegated to MySQL's storage engine (which uses optimized C++ B+Tree structures), keeping the Java desktop application lightweight.

---

## 10. Limitations and Possible Improvements

1. **Leading Wildcard Inefficiency in Substring Search:**
   - *Current Limitation:* `ItemDAO.searchAndFilterItems` uses SQL `LIKE '%keyword%'`. The leading `%` prevents the database engine from using standard B+Tree indexes on `item_name`, triggering a full table scan ($O(N)$).
   - *Improvement:* Implement a MySQL **FULLTEXT Index** on `(item_name, description)` using `MATCH(...) AGAINST(...)`, or integrate an in-memory **Trie / Inverted Index** structure in Java for instant prefix searching.
2. **Lack of In-Memory Entity Caching:**
   - *Current Limitation:* `CategoryDAO.getAllCategories()` queries the database whenever dropdown forms are initialized.
   - *Improvement:* Introduce a thread-safe in-memory cache (`Map<Integer, Category>` or `ConcurrentHashMap`) to serve static category lookups with $O(1)$ access without repeated JDBC queries.
3. **Absence of UI Pagination:**
   - *Current Limitation:* Browsing queries return all matching items (`SELECT ... WHERE ...`). With tens of thousands of items, populating a `DefaultTableModel` with all rows could consume significant JVM heap space.
   - *Improvement:* Introduce database-level pagination using `LIMIT ? OFFSET ?`, coupled with a page-navigation data structure in Swing.
4. **Unindexed Location Searches:**
   - *Current Limitation:* Although `idx_items_location` exists, location queries use `LIKE '%loc%'`, bypassing the index.
   - *Improvement:* Standardize campus locations into a dedicated relational lookup table or enumerated data structure (`LocationDAO`) to enable exact equality indexing ($O(\log N)$).

---

## 11. Conclusion

The **Campus Lost & Found Management System** uses a focused set of data structures tailored to a university desktop application. By pairing standard Java collections (`ArrayList`, `HashMap`, primitive arrays) with Swing's `DefaultTableModel` and MySQL's relational indexing, the application balances memory efficiency and computational performance. 

Delegating sorting and indexed joins to the relational database engine avoids redundant data structures in Java. The multi-step claim verification process uses transactions with row-level locking to maintain ACID consistency across dependent tables, preventing race conditions during claim resolution.

---

## 12. Source Code References

| Source File Path | Java Class | Relevant Method | Data Structure Used | Functional Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `src/main/java/com/campus/lostfound/dao/ItemDAO.java` | `ItemDAO` | `searchAndFilterItems()` | `ArrayList<Item>`, `ArrayList<Object>`, `StringBuilder` | Dynamic query building, parameter binding, entity result collection |
| `src/main/java/com/campus/lostfound/dao/ItemDAO.java` | `ItemDAO` | `getStatistics()` | `HashMap<String, Integer>` | Key-value mapping of item status metrics for dashboard cards |
| `src/main/java/com/campus/lostfound/dao/ItemDAO.java` | `ItemDAO` | `getItemsByReporter()` | `ArrayList<Item>` | Dynamic storage of items reported by a specific student |
| `src/main/java/com/campus/lostfound/dao/ClaimDAO.java` | `ClaimDAO` | `getPendingClaims()` | `ArrayList<Claim>` | In-memory queue of pending claims for administrator review |
| `src/main/java/com/campus/lostfound/dao/ClaimDAO.java` | `ClaimDAO` | `approveClaimTransaction()` | Atomic Transaction / Row Locks | Multi-table state modification maintaining ACID guarantees |
| `src/main/java/com/campus/lostfound/dao/CategoryDAO.java` | `CategoryDAO` | `getAllCategories()` | `ArrayList<Category>` | In-memory storage of standard categories for dropdown rendering |
| `src/main/java/com/campus/lostfound/dao/UserDAO.java` | `UserDAO` | `getAllUsers()` | `ArrayList<User>` | Collection of registered user entities for administrative management |
| `src/main/java/com/campus/lostfound/ui/BrowseItemsPanel.java` | `BrowseItemsPanel` | `initUI()`, `refreshItems()` | `DefaultTableModel`, `String[]`, `ArrayList<Item>` | 2D tabular data model and synchronized entity lookup list |
| `src/main/java/com/campus/lostfound/ui/MainFrame.java` | `MainFrame` | `addNavButton()`, `showPanel()` | `HashMap<String, JButton>` | Key-value navigation button mapping for menu state toggling |
| `src/main/java/com/campus/lostfound/ui/AdminPanel.java` | `AdminPanel` | `filterUsersTable()` | `ArrayList<User>`, `DefaultTableModel` | In-memory linear search filtering user accounts without DB calls |

