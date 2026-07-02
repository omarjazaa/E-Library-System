package com.mycompany.alograthemp.ui;

import com.mycompany.alograthemp.Library;
import com.mycompany.alograthemp.io.DataManager;
import com.mycompany.alograthemp.model.Book;
import com.mycompany.alograthemp.model.BorrowRecord;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;

public class PatronGUI extends JFrame {
    private Library library;
    private String patronName;

    public PatronGUI(Library library, String patronName) {
        this.library = library;
        this.patronName = patronName;
        setTitle("Welcome, " + patronName + " to Library System");
        setSize(800, 600);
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
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));
        tabs.addTab("Book Search", buildSearchPanel());
        tabs.addTab("Borrow a Book", buildBorrowPanel());
        tabs.addTab("Borrowed Books", buildMyBorrowsPanel());
        add(tabs);
    }

    // ===== تبويب البحث =====
    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Searching using ISBN:");
        searchBtn.setFont(new Font("Arial", Font.BOLD, 12));
        searchBtn.setBackground(new Color(52, 152, 219));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFocusPainted(false);
        searchBtn.setBorderPainted(false);

        JButton showAllBtn = new JButton("Show all Books");
        showAllBtn.setFont(new Font("Arial", Font.BOLD, 12));
        showAllBtn.setBackground(new Color(46, 204, 113));
        showAllBtn.setForeground(Color.BLACK);
        showAllBtn.setFocusPainted(false);
        showAllBtn.setBorderPainted(false);

        topPanel.add(searchBtn);
        topPanel.add(searchField);
        topPanel.add(showAllBtn);

        String[] cols = {"ISBN", "Title", "Author", "Available Copies"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);

        searchBtn.addActionListener(e -> {
            model.setRowCount(0);
            String isbn = searchField.getText().trim();
            if (isbn.isEmpty()) { JOptionPane.showMessageDialog(this, "insert ISBN"); return; }
            Book b = library.searchBook(isbn);
            if (b == null) JOptionPane.showMessageDialog(this, "Book is unavailable");
            else model.addRow(new Object[]{b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCopies()});
        });

        showAllBtn.addActionListener(e -> {
            model.setRowCount(0);
            for (Book b : library.getAllBooks())
                model.addRow(new Object[]{b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCopies()});
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ===== تبويب الاستعارة =====
    private JPanel buildBorrowPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        panel.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JTextField isbnField = new JTextField();
        JCheckBox graduateCheck = new JCheckBox("Graduated Student");
        graduateCheck.setFont(new Font("Arial", Font.PLAIN, 13));
        
        // تاريخ الاستعارة واليوم الحالي
        String today = LocalDate.now().toString();
        String returnDate = LocalDate.now().plusDays(14).toString();

        JLabel borrowDateLabel = new JLabel(today);
        JLabel returnDateLabel = new JLabel(returnDate);

        panel.add(new JLabel("ISBN:")); panel.add(isbnField);
        panel.add(new JLabel("Borrow Date:")); panel.add(borrowDateLabel);
        panel.add(new JLabel("Predictable Return Date:")); panel.add(returnDateLabel);
        panel.add(graduateCheck); panel.add(new JLabel(""));

        JButton borrowBtn = new JButton("Confirm Borrowing");
        borrowBtn.setFont(new Font("Arial", Font.BOLD, 14));
        borrowBtn.setBackground(new Color(46, 204, 113));
        borrowBtn.setForeground(Color.BLACK);
        borrowBtn.setFocusPainted(false);

        borrowBtn.addActionListener(e -> {
            String isbn = isbnField.getText().trim();
            if (isbn.isEmpty()) { JOptionPane.showMessageDialog(this, "Insert ISBN"); return; }
            boolean isGrad = graduateCheck.isSelected();
            String result = library.borrowBook(patronName, isbn, today, returnDate, isGrad);
            JOptionPane.showMessageDialog(this, result);
            if (result.startsWith("Done Successfully")) DataManager.saveLibrary(library);
            isbnField.setText("");
        });

        panel.add(borrowBtn); panel.add(new JLabel(""));
        return panel;
    }

    // ===== كتبي المستعارة =====
    private JPanel buildMyBorrowsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ISBN", "Borrow Date", "Return Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 12));
        refreshBtn.setBackground(new Color(149, 165, 166));
        refreshBtn.setForeground(Color.BLACK);
        refreshBtn.setFocusPainted(false);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (BorrowRecord r : library.getAllBorrowRecords()) {
                if (r.getPatronName().equals(patronName)) {
                    model.addRow(new Object[]{r.getIsbn(), r.getBorrowDate(),
                        r.getExpectedReturn(), r.isReturned() ? "Returned" : "is Borrowed"});
                }
            }
        };

        refreshBtn.addActionListener(e -> refresh.run());
        refresh.run();

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bp.add(refreshBtn);
        panel.add(bp, BorderLayout.SOUTH);
        return panel;
    }
}
