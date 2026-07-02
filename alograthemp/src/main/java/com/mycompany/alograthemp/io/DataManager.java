package com.mycompany.alograthemp.io;

import com.mycompany.alograthemp.Library;
import com.mycompany.alograthemp.model.Book;
import com.mycompany.alograthemp.model.BorrowRecord;
import com.mycompany.alograthemp.model.WatingPatron;
import java.io.*;
import java.util.*;

public class DataManager {
    // مسار المجلد على سطح المكتب
    private static final String DESKTOP = System.getProperty("user.home") + File.separator + "Desktop" + File.separator + "LibraryData";
    private static final String BOOKS_FILE = DESKTOP + File.separator + "books.txt";
    private static final String BORROW_FILE = DESKTOP + File.separator + "borrows.txt";
    private static final String WAITING_FILE = DESKTOP + File.separator + "waiting.txt";
    private static final String PATRON_FILE = DESKTOP + File.separator + "patrons.txt";

    public static void initDirectory() {
        File dir = new File(DESKTOP);
        if (!dir.exists()) dir.mkdirs();
    }

    public static void saveLibrary(Library library) {
        initDirectory();
        saveBooks(library);
        saveBorrows(library);
        saveWaiting(library);
        savePatrons(library);
    }

    private static void saveBooks(Library library) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKS_FILE))) {
            for (Book b : library.getAllBooks()) pw.println(b.toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void saveBorrows(Library library) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BORROW_FILE))) {
            for (BorrowRecord r : library.getAllBorrowRecords()) pw.println(r.toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void saveWaiting(Library library) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(WAITING_FILE))) {
            for (WatingPatron wp : library.getWaitingList()) pw.println(wp.toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void savePatrons(Library library) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PATRON_FILE))) {
            for (Map.Entry<String, Integer> entry : library.getPatronBorrowCount().entrySet())
                pw.println(entry.getKey() + "|" + entry.getValue());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void loadLibrary(Library library) {
        initDirectory();
        loadBooks(library);
        loadBorrows(library);
        loadWaiting(library);
        loadPatrons(library);
    }

    private static void loadBooks(Library library) {
        File f = new File(BOOKS_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) library.addBook(Book.fromString(line));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void loadBorrows(Library library) {
        File f = new File(BORROW_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) library.getBorrowTree().insert(BorrowRecord.fromString(line));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void loadWaiting(Library library) {
        File f = new File(WAITING_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) library.getWaitingQueue().enqueue(WatingPatron.fromString(line));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void loadPatrons(Library library) {
        File f = new File(PATRON_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            Map<String, Integer> map = new HashMap<>();
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split("\\|");
                    map.put(parts[0], Integer.parseInt(parts[1]));
                }
            }
            library.setPatronBorrowCount(map);
        } catch (IOException e) { e.printStackTrace(); }
    }
}
