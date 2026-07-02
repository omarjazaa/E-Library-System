package com.mycompany.alograthemp.ui;

import com.mycompany.alograthemp.Library;
import com.mycompany.alograthemp.io.DataManager;
import com.mycompany.alograthemp.model.Book;
import com.mycompany.alograthemp.model.BorrowRecord;
import com.mycompany.alograthemp.model.WatingPatron;
import javax.swing.JFrame;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminGUI extends JFrame {
    private Library library;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private DefaultTableModel waitingTableModel;

    public AdminGUI(Library library) {
        this.library = library;
        setTitle("Library Manager - Admin");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        buildUI();
        setVisible(true);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                DataManager.saveLibrary(library);
                new MainMenuGUI(library);
                dispose();
            }
        });
    }

    private void buildUI() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));

        tabs.addTab("Book Managment", buildBooksPanel());
        tabs.addTab("Borrow History", buildBorrowsPanel());
        tabs.addTab("Pending List", buildWaitingPanel());
        tabs.addTab("Reports", buildReportsPanel());

        add(tabs);
        tabs.setBackground(Color.red);
        tabs.setFocusCycleRoot(false);
    }

    // ===== تبويب الكتب =====
    private JPanel buildBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // جدول الكتب
        String[] cols = {"ISBN", "Title", "Author", "Available Copies", "Borrowing Times"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        bookTable.setFont(new Font("Arial", Font.PLAIN, 12));
        bookTable.setRowHeight(25);
        bookTable.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        refreshBookTable();

        JScrollPane scroll = new JScrollPane(bookTable);

        // أزرار العمليات
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

        JButton addBtn = createButton("Add Book", new Color(0, 204, 0));
        JButton editBtn = createButton("Copies Number Edit", new Color(0, 0, 219));
        JButton deleteBtn = createButton("Delete Book", new Color(231, 0, 0));
        JButton searchBtn = createButton("Search", new Color(155, 89, 182));
        JButton refreshBtn = createButton("Refresh", new Color(149, 165, 166));

        addBtn.addActionListener(e -> showAddBookDialog());
        editBtn.addActionListener(e -> showEditCopiesDialog());
        deleteBtn.addActionListener(e -> deleteSelectedBook());
        searchBtn.addActionListener(e -> showSearchDialog());
        refreshBtn.addActionListener(e -> refreshBookTable());

        addBtn.setFocusPainted(false);
        addBtn.setBorderPainted(false);
        
        editBtn.setFocusPainted(false);
        editBtn.setBorderPainted(false);
        
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorderPainted(false);
        
        searchBtn.setFocusPainted(false);
        searchBtn.setBorderPainted(false);
        
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(searchBtn);
        btnPanel.add(refreshBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshBookTable() {
        tableModel.setRowCount(0);
        for (Book b : library.getAllBooks()) {
            tableModel.addRow(new Object[]{b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCopies(), b.getBorrowCount()});
        }
    }

    private void showAddBookDialog() {
        JDialog dialog = new JDialog(this, "Add New Book", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        dialog.getRootPane().setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JTextField isbnF = new JTextField(), titleF = new JTextField(), authorF = new JTextField();
        JSpinner copiesS = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        dialog.add(new JLabel("ISBN:")); dialog.add(isbnF);
        dialog.add(new JLabel("Title:")); dialog.add(titleF);
        dialog.add(new JLabel("Author:")); dialog.add(authorF);
        dialog.add(new JLabel("Copies Number:")); dialog.add(copiesS);

        JButton ok = new JButton("Add");
        JButton cancel = new JButton("Cancel");

        ok.addActionListener(e -> {
            String isbn = isbnF.getText().trim();
            String title = titleF.getText().trim();
            String author = authorF.getText().trim();
            int copies = (int) copiesS.getValue();

            if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All Fields Are Requierd", "ERROR!", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Book newBook = new Book(isbn, title, author, copies);
            if (library.addBook(newBook)) {
                refreshBookTable();
                DataManager.saveLibrary(library);
                JOptionPane.showMessageDialog(dialog, "Book Added Successfully");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Book is Already Exixts", "ERROR!", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancel.addActionListener(e -> dialog.dispose());
        dialog.add(ok); dialog.add(cancel);
        dialog.setVisible(true);
    }

    private void showEditCopiesDialog() {
        int row = bookTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a Book"); return; }
        String isbn = (String) tableModel.getValueAt(row, 0);
        Book book = library.searchBook(isbn);

        String input = JOptionPane.showInputDialog(this, "New Copies Number:", book.getCopies());
        if (input != null) {
            try {
                int n = Integer.parseInt(input.trim());
                if (n < 0) throw new NumberFormatException();
                library.updateCopies(isbn, n);
                refreshBookTable();
                DataManager.saveLibrary(library);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "invalid Number", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedBook() {
        int row = bookTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a Book"); return; }
        String isbn = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are You Sure ?", "Attention", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            library.deleteBook(isbn);
            refreshBookTable();
            DataManager.saveLibrary(library);
            JOptionPane.showMessageDialog(this, "Book Deleted Successfully");
        }
    }

    private void showSearchDialog() {
        String isbn = JOptionPane.showInputDialog(this, "Insert ISBN to Search:");
        if (isbn == null || isbn.trim().isEmpty()) return;
        Book book = library.searchBook(isbn.trim());
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Book Not Found");
        } else {
            JOptionPane.showMessageDialog(this,
                "ISBN: " + book.getIsbn() + "\n" +
                "Title: " + book.getTitle() + "\n" +
                "Author: " + book.getAuthor() + "\n" +
                "Available Copies : " + book.getCopies() + "\n" +
                "Borroweing Times: " + book.getBorrowCount(),
                "Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ===== تبويب الاستعارات =====
    private JPanel buildBorrowsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String[] cols = {"ID", "Borrower Name", "ISBN", "Borrow Date", "Return Date", "returned?"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);

        for (BorrowRecord r : library.getAllBorrowRecords()) {
            model.addRow(new Object[]{r.getRecordId(), r.getPatronName(), r.getIsbn(),
                r.getBorrowDate(), r.getExpectedReturn(), r.isReturned() ? "Yes" : "No"});
        }

        JButton returnBtn = createButton("Return a Book", new Color(46, 204, 113));
        returnBtn.addActionListener(e -> {
            String patron = JOptionPane.showInputDialog(this, "borrower name:");
            if (patron == null || patron.trim().isEmpty()) return;
            String isbnInput = JOptionPane.showInputDialog(this, "ISBN:");
            if (isbnInput == null || isbnInput.trim().isEmpty()) return;

            String result = library.returnBook(patron.trim(), isbnInput.trim());

            // عرض النتيجة (فيها رسالة قائمة الانتظار إذا في حدا)
            JOptionPane.showMessageDialog(this, result,
                "return result", JOptionPane.INFORMATION_MESSAGE);

            DataManager.saveLibrary(library);

            // تحديث جدول الاستعارات
            model.setRowCount(0);
            for (BorrowRecord r : library.getAllBorrowRecords()) {
                model.addRow(new Object[]{
                    r.getRecordId(), r.getPatronName(), r.getIsbn(),
                    r.getBorrowDate(), r.getExpectedReturn(),
                    r.isReturned() ? "returned" : "is borrowed"
                });
            }

            // تحديث تلقائي لتبويب قائمة الانتظار
            refreshWaitingTable();
        });
        
        returnBtn.setFocusPainted(false);
        returnBtn.setBorderPainted(false);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bp.add(returnBtn);
        panel.add(bp, BorderLayout.SOUTH);
        return panel;
    }

    // ===== تبويب قائمة الانتظار =====
    private JPanel buildWaitingPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Student Name", "ISBN", "Graduated"};
        waitingTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(waitingTableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);

        for (WatingPatron wp : library.getWaitingList()) {
            waitingTableModel.addRow(new Object[]{wp.getPatronName(), wp.getIsbn(), wp.isGraduate() ? "Yes" : "No"});
        }

        JButton refreshBtn = createButton("Refresh", new Color(149, 165, 166));
        refreshBtn.addActionListener(e -> {
            waitingTableModel.setRowCount(0);
            for (WatingPatron wp : library.getWaitingList()) {
                waitingTableModel.addRow(new Object[]{wp.getPatronName(), wp.getIsbn(), wp.isGraduate() ? "Yes" : "No"});
            }
        });
        
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bp.add(refreshBtn);
        panel.add(bp, BorderLayout.SOUTH);
        return panel;
    }

    // ===== تبويب التقارير =====
    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea area = new JTextArea();
        area.setFont(new Font("Arial", Font.PLAIN, 13));
        area.setEditable(false);
        area.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JButton generateBtn = createButton("Generate a Report", new Color(52, 152, 219));
        generateBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Library Report ===\n\n");

            sb.append("Avaliable Books Number: ").append(library.getAvailableBooksCount()).append("\n\n");
            sb.append("Most Borrowed Books:\n");
            for (Book b : library.getMostBorrowedBooks(5)) {
                sb.append("  - ").append(b.getTitle()).append(" (").append(b.getBorrowCount()).append(" times)\n");
            }

            sb.append("\nMost readen Authors:\n");
            for (String a : library.getMostReadAuthors(5)) {
                sb.append("  - ").append(a).append("\n");
            }

            sb.append("\nShow all Books:\n");
            for (Book b : library.getAllBooks()) {
                sb.append("  [").append(b.getIsbn()).append("] ").append(b.getTitle())
                  .append(" - ").append(b.getAuthor())
                  .append("Copies: ").append(b.getCopies()).append("\n");
            }

            area.setText(sb.toString());
        });
        generateBtn.setFocusPainted(false);
        generateBtn.setBorderPainted(false);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bp.add(generateBtn);
        panel.add(bp, BorderLayout.SOUTH);
        return panel;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
    
    private void refreshWaitingTable() {
        if (waitingTableModel == null) return;
        waitingTableModel.setRowCount(0);
        for (WatingPatron wp : library.getWaitingList()) {
            waitingTableModel.addRow(new Object[]{
                wp.getPatronName(),
                wp.getIsbn(),
                wp.isGraduate() ? "yes" : "no"
            });
        }
    }
}
