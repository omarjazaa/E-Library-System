package com.mycompany.alograthemp.model;

public class BorrowRecord {   
    private String recordId;      // ISBN + "_" + patronName
    private String patronName;
    private String isbn;
    private String borrowDate;
    private String expectedReturn;
    private boolean returned;

    public BorrowRecord(String patronName, String isbn, String borrowDate, String expectedReturn) {
        this.patronName = patronName;
        this.isbn = isbn;
        this.borrowDate = borrowDate;
        this.expectedReturn = expectedReturn;
        this.returned = false;
        this.recordId = isbn + "_" + patronName;
    }

    public String getRecordId() { return recordId; }
    public String getPatronName() { return patronName; }
    public String getIsbn() { return isbn; }
    public String getBorrowDate() { return borrowDate; }
    public String getExpectedReturn() { return expectedReturn; }
    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }

    @Override
    public String toString() {
        return recordId + "|" + patronName + "|" + isbn + "|" + borrowDate + "|" + expectedReturn + "|" + returned;
    }

    public static BorrowRecord fromString(String line) {
        String[] parts = line.split("\\|");
        BorrowRecord r = new BorrowRecord(parts[1], parts[2], parts[3], parts[4]);
        r.returned = Boolean.parseBoolean(parts[5]);
        return r;
    }
}
