package com.library.model;
public abstract class LibraryItem {
    private int id;
    private String title;

    public LibraryItem(int id, String title, int year) {
        this.id = id;
        setTitle(title);
        setYear(year);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        int currentYear = java.time.Year.now().getValue();

        if (year < 1450 || year > currentYear) {
            throw new IllegalArgumentException("Enter a year between 1450 and " + currentYear + ".");
        }

        this.year = year;
    }


    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Please enter a title.");
        }
        this.title = title.strip();
    }
    public abstract String getDetails();

    @Override
    public String toString() {
        return title + " (" + year + ")";
    }

    private int year;
}
