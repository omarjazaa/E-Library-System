package com.mycompany.alograthemp.model;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private int copies;
    private int borrowCount; // عدد مرات الاستعارة الكلية

    public Book(String isbn, String title, String author, int copies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.copies = copies;
        this.borrowCount = 0;
    }

    // Getters & Setters
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getCopies() { return copies; }
    public int getBorrowCount() { return borrowCount; }

    public void setCopies(int copies) { this.copies = copies; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void incrementBorrowCount() { this.borrowCount++; }
    public void incrementCopies() { this.copies++; }
    public void decrementCopies() { if (copies > 0) this.copies--; }

    @Override
    public String toString() {
        return isbn + "|" + title + "|" + author + "|" + copies + "|" + borrowCount;
    }

    // لتحميل من الملف
    public static Book fromString(String line) {
        String[] parts = line.split("\\|");
        Book b = new Book(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]));
        b.borrowCount = Integer.parseInt(parts[4]);
        return b;
    }
}
