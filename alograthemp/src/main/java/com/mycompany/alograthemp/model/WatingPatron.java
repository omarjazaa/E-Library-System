package com.mycompany.alograthemp.model;

public class WatingPatron
{
    private String patronName;
    private String isbn;
    private boolean isGraduate;

    public WatingPatron(String patronName, String isbn, boolean isGraduate)
    {
        this.patronName = patronName;
        this.isbn = isbn;
        this.isGraduate = isGraduate;
    }

    public String getPatronName()
    { return patronName; }
    public String getIsbn()
    { return isbn; }
    public boolean isGraduate()
    { return isGraduate; }

    @Override
    public String toString() {
        return patronName + "|" + isbn + "|" + isGraduate;
    }

    public static WatingPatron fromString(String line)
    {
        String[] p = line.split("\\|");
        return new WatingPatron(p[0], p[1], Boolean.parseBoolean(p[2]));
    }
}
