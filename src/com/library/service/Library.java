package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Library {
    private final ArrayList<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    public void addBook(String title, int year, String author, String genre) {
        Book book = new Book(nextId, title, year, author, genre);
        items.add(book);
        nextId++;
    }

    public void addMagazine(String title, int year, int issueNumber) {
        Magazine magazine = new Magazine(nextId, title, year, issueNumber);
        items.add(magazine);
        nextId++;
    }

    public List<LibraryItem> getAll() {
        return List.copyOf(items);
    }

    public List<LibraryItem> search(String keyword) {
        String query = keyword.strip().toLowerCase(Locale.ROOT);
        ArrayList<LibraryItem> results = new ArrayList<>();

        for (LibraryItem item : items) {
            boolean titleMatches =
                    item.getTitle().toLowerCase(Locale.ROOT).contains(query);
            boolean authorMatches = item instanceof Book book
                    && book.getAuthor().toLowerCase(Locale.ROOT).contains(query);

            if (titleMatches || authorMatches) {
                results.add(item);
            }
        }
        return results;
    }

    private LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new IllegalArgumentException("Item not found.");
    }

    public void update(int id, LibraryItem changes) {
        LibraryItem item = findById(id);

        if (item instanceof Book book && changes instanceof Book edited) {
            book.setAuthor(edited.getAuthor());
            book.setGenre(edited.getGenre());
        } else if (item instanceof Magazine magazine && changes instanceof Magazine edited) {
            magazine.setIssueNumber(edited.getIssueNumber());
        } else {
            throw new IllegalArgumentException("The item type must stay the same.");
        }

        item.setTitle(changes.getTitle());
        item.setYear(changes.getYear());
    }

    public void remove(int id) {
        items.remove(findById(id));
    }

    public void borrow(int id, String name) {
        findById(id).borrow(name);
    }

    public void returnItem(int id) {
        findById(id).returnItem();
    }
}