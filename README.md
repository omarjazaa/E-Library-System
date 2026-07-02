# E-Library System

A professional, high-performance desktop application for managing library books, patrons, and borrowing records. This project is built using **Java Swing** for the GUI and implements custom **data structures and algorithms** (such as AVL Trees and Binary Max-Heaps) to ensure optimal time complexity for all core operations.

---

## 🚀 Key Features

*   **Admin Panel:** 
    *   Full Book Catalog Management (Add, Search, Update copies, and Delete books).
    *   Track active borrowing history.
    *   Generate real-time analytics reports (Most borrowed books, most read authors).
*   **Patron Panel:**
    *   Borrow books with built-in limit checks (max 3 books per patron).
    *   Return borrowed books.
    *   Browse available library collection.
*   **Automated Priority Waiting List:**
    *   If a book copy is unavailable, patrons can join a waiting list.
    *   When the book is returned, it is **automatically checked out** to the highest-priority waiting patron.
*   **Persistent Storage:**
    *   All records (Books, Borrows, Waiting Queue, Patrons) are automatically saved to text files under the `Desktop/LibraryData` directory for offline persistence.

---

## 🧠 Algorithms & Data Structures Used

To achieve maximum performance and avoid standard linear searches ($O(N)$), the system implements custom data structures:

### 1. AVL Tree (Balanced Binary Search Tree)
*   **Usage:** Used to store and manage the **Book Catalog** (indexed by ISBN) and the **Borrowing Records** (indexed by a unique composite key `ISBN_patronName`).
*   **Why?** Normal Binary Search Trees can become skewed, leading to $O(N)$ worst-case performance. The AVL Tree self-balances after insertions and deletions, guaranteeing **$O(\log N)$** time complexity for searches, insertions, and deletions.

### 2. Priority Queue (Binary Max-Heap)
*   **Usage:** Manages the reservation waiting list for out-of-stock books.
*   **Prioritization Rule:** Patrons are prioritized based on academic status:
    *   **Graduate Students:** Given higher priority (Level 2).
    *   **Undergraduate Students/Regular Patrons:** Given standard priority (Level 1).
*   **Implementation:** Implemented using a custom Binary Max-Heap array, ensuring enqueue and dequeue operations run in **$O(\log N)$** time complexity.

### 3. HashMap
*   **Usage:** Tracks the number of books currently borrowed by each patron to enforce the maximum checkout limit (3 books).
*   **Why?** Provides **$O(1)$** average time complexity for checking and updating patron borrow counts.

---

## 📂 Project Structure

```text
E-Library System
├── alograthemp
│   ├── pom.xml                               # Maven project configuration
│   └── src
│       └── main
│           └── java
│               └── com
│                   └── mycompany
│                       └── alograthemp
│                           ├── Alograthemp.java  # Main Application Entry Point
│                           ├── Library.java       # Library Business Logic & Orchestrator
│                           ├── algorithm          # Custom Algorithms
│                           │   ├── AVLNode.java
│                           │   ├── AVLTree.java
│                           │   ├── BorrowAVLNode.java
│                           │   ├── BorrowAVLTree.java
│                           │   └── PriorityQueue.java
│                           ├── io                 # File Persistence
│                           │   └── DataManager.java
│                           ├── model              # Data Entities
│                           │   ├── Book.java
│                           │   ├── BorrowRecord.java
│                           │   └── WatingPatron.java
│                           └── ui                 # Java Swing GUIs
│                               ├── AdminGUI.java
│                               ├── MainMenuGUI.java
│                               └── PatronGUI.java
└── .gitignore                                # Git configuration to ignore system/build outputs
```

---

## 🛠️ How to Run the Project

### Prerequisites
*   **Java Development Kit (JDK):** Version 21 or higher installed on your system.
*   **Maven:** Installed (or run via IDE support).

### Method 1: Using your favorite IDE (Recommended)
1. Open the project folder `E-Library System` in **IntelliJ IDEA**, **NetBeans**, or **Eclipse**.
2. Run the main class: `com.mycompany.alograthemp.Alograthemp`.

### Method 2: Command Line (Maven)
Navigate to the subfolder `alograthemp` containing `pom.xml` and run:
```bash
mvn compile exec:java
```

---

## 💾 Local Storage Info
Upon running, the application will create a directory called `LibraryData` on your **Desktop** containing the following flat files:
*   `books.txt` - Store book details.
*   `borrows.txt` - Stores borrow records.
*   `waiting.txt` - Stores waiting patrons.
*   `patrons.txt` - Tracks patron borrow counts.
