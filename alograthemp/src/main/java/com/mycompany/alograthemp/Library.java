package com.mycompany.alograthemp;

import com.mycompany.alograthemp.algorithm.AVLTree;
import com.mycompany.alograthemp.algorithm.BorrowAVLTree;
import com.mycompany.alograthemp.algorithm.PriorityQueue;
import com.mycompany.alograthemp.io.DataManager;
import com.mycompany.alograthemp.model.Book;
import com.mycompany.alograthemp.model.BorrowRecord;
import com.mycompany.alograthemp.model.WatingPatron;
import java.util.*;

public class Library {
    private AVLTree bookTree;
    private BorrowAVLTree borrowTree;
    private PriorityQueue waitingQueue;
    private Map<String, Integer> patronBorrowCount; // اسم المستعير -> عدد الكتب الحالية
    private static final int MAX_BORROWS = 3;

    public Library() {
        bookTree = new AVLTree();
        borrowTree = new BorrowAVLTree();
        waitingQueue = new PriorityQueue();
        patronBorrowCount = new HashMap<>();
    }

    // === إدارة الكتب ===
    public boolean addBook(Book book) {
        if (bookTree.search(book.getIsbn()) != null) 
            return false; // موجود مسبقاً
        bookTree.insert(book);
        return true;
    }

    public Book searchBook(String isbn) {
        return bookTree.search(isbn);
    }

    public boolean updateCopies(String isbn, int newCopies) {
        Book b = bookTree.search(isbn);
        if (b == null) return false;
        b.setCopies(newCopies);
        return true;
    }

    public boolean deleteBook(String isbn) {
        if (bookTree.search(isbn) == null) return false;
        bookTree.delete(isbn);
        return true;
    }

    public List<Book> getAllBooks() {
        return bookTree.getAllBooks();
    }

    // === الاستعارة ===
    public String borrowBook(String patronName, String isbn, String borrowDate, String returnDate, boolean isGraduate) {
        Book book = bookTree.search(isbn);
        if (book == null) return "Book is unavailable";

        int currentBorrows = patronBorrowCount.getOrDefault(patronName, 0);
        if (currentBorrows >= MAX_BORROWS)
            return "you arrive to maximum number of borrowing (" + MAX_BORROWS + " book)";

        // تحقق إذا كان الكتاب مستعار مسبقاً من نفس الشخص
        String recordId = isbn + "_" + patronName;
        BorrowRecord existing = borrowTree.search(recordId);
        if (existing != null && !existing.isReturned())
            return "book is already borrowed";

        if (book.getCopies() <= 0) {
            // أضف لقائمة الانتظار
            waitingQueue.enqueue(new WatingPatron(patronName, isbn, isGraduate));
            return "no available copies, you've been added to waiting patron list";
        }

        // استعارة الكتاب
        book.decrementCopies();
        book.incrementBorrowCount();
        BorrowRecord record = new BorrowRecord(patronName, isbn, borrowDate, returnDate);
        borrowTree.insert(record);
        patronBorrowCount.put(patronName, currentBorrows + 1);
        return "book is successfully borrowed";
    }

    public String returnBook(String patronName, String isbn) {
        String recordId = isbn + "_" + patronName;
        BorrowRecord record = borrowTree.search(recordId);
        if (record == null || record.isReturned())
            return "no active borrow history for this book";

        Book book = bookTree.search(isbn);
        if (book == null) 
            return "book is unavailable";

        record.setReturned(true);
        book.incrementCopies();
        int curr = patronBorrowCount.getOrDefault(patronName, 1);
        patronBorrowCount.put(patronName, Math.max(0, curr - 1));

        // تحقق من قائمة الانتظار
        String waitingMsg = checkWaitingQueue(isbn);
        DataManager.saveLibrary(this);
        
        if (waitingMsg != null)
            return "book returned successfully\n" + waitingMsg;

        return "book returned successfully";
    }

    private String checkWaitingQueue(String isbn) {
        // ابحث عن أول شخص ينتظر هذا الكتاب
        List<WatingPatron> all = waitingQueue.getAll();
        WatingPatron nextPatron = null;
        for (WatingPatron wp : all) {
            if (wp.getIsbn().equals(isbn)) {
                nextPatron = wp;
                break;
            }
        }
        if (nextPatron == null) 
            return null; // ما في أحد ينتظر

        // أزله من القائمة واعمله استعارة تلقائية
        waitingQueue.remove(nextPatron.getPatronName(), isbn);

        Book book = bookTree.search(isbn);
        book.decrementCopies();
        book.incrementBorrowCount();

        String today = java.time.LocalDate.now().toString();
        String returnDate = java.time.LocalDate.now().plusDays(14).toString();

        BorrowRecord newRecord = new BorrowRecord(
            nextPatron.getPatronName(), isbn, today, returnDate
        );
        borrowTree.insert(newRecord);

        int curr = patronBorrowCount.getOrDefault(nextPatron.getPatronName(), 0);
        patronBorrowCount.put(nextPatron.getPatronName(), curr + 1);

        return "the copy has been automatically borrowed by: "
                + nextPatron.getPatronName()
                + " from the waiting patron";
    }

    // === التقارير ===
    public List<Book> getMostBorrowedBooks(int top) {
        List<Book> books = bookTree.getAllBooks();
        books.sort((a, b) -> b.getBorrowCount() - a.getBorrowCount());
        return books.subList(0, Math.min(top, books.size()));
    }
    
    public List<String> getMostReadAuthors(int top) {
        Map<String, Integer> authorCount = new HashMap<>();
        for (Book b : bookTree.getAllBooks()) {
            authorCount.merge(b.getAuthor(), b.getBorrowCount(), Integer::sum);
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(authorCount.entrySet());
        entries.sort((a, b) -> b.getValue() - a.getValue());
        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(top, entries.size()); i++) {
            result.add(entries.get(i).getKey() + " (" + entries.get(i).getValue() + " borrows)");
        }
        return result;
    }

    public int getAvailableBooksCount() {
        int count = 0;
        for (Book b : bookTree.getAllBooks()) if (b.getCopies() > 0) count++;
        return count;
    }

    // === Getters للـ DataManager ===
    public AVLTree getBookTree() { return bookTree; }
    public BorrowAVLTree getBorrowTree() { return borrowTree; }
    public PriorityQueue getWaitingQueue() { return waitingQueue; }
    public Map<String, Integer> getPatronBorrowCount() { return patronBorrowCount; }

    public void setPatronBorrowCount(Map<String, Integer> map) { this.patronBorrowCount = map; }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowTree.getAllRecords();
    }

    public List<WatingPatron> getWaitingList() {
        return waitingQueue.getAll();
    }
}
