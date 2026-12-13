package com.library.model;

public class Book extends LibraryItem {
    private String author;
    private String genre;

    public Book(int id, String title, int year, String author, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Please enter an author.");
        }
        this.author = author.strip();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Please select a genre.");
        }
        this.genre = genre.strip();
    }

    @Override
    public String getDetails() {
        return getTitle() + " (" + getYear() + ")\n"
                + "Author: " + author + "\n"
                + "Genre: " + genre;
    }
}