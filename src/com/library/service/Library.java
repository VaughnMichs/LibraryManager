package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Owns the collection of items and is the only class that changes it.
 *
 * <p>The GUI asks this class for data and tells it what to do; it never keeps
 * a second copy of the list. That way there is exactly one place where the
 * collection can grow, shrink or be searched.</p>
 */
public class Library {

    private final List<LibraryItem> items;
    private int nextId;

    public Library() {
        items = new ArrayList<>();
        nextId = 1;
    }

    /**
     * Creates a {@link Book} with the next free identifier and stores it.
     *
     * @return the new book
     * @throws IllegalArgumentException when one of the values is invalid
     */
    public Book addBook(String title, int year, String author, String genre) {
        Book book = new Book(nextId, title, year, author, genre);
        add(book);
        return book;
    }

    /**
     * Creates a {@link Magazine} with the next free identifier and stores it.
     *
     * @return the new magazine
     * @throws IllegalArgumentException when one of the values is invalid
     */
    public Magazine addMagazine(String title, int year, String publisher, int issueNumber) {
        Magazine magazine = new Magazine(nextId, title, year, publisher, issueNumber);
        add(magazine);
        return magazine;
    }

    /**
     * Stores an already built item, used by {@code addBook},
     * {@code addMagazine} and by the file loader.
     *
     * @throws IllegalArgumentException when the item is {@code null} or its
     *                                  identifier is already taken
     */
    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add an empty item.");
        }
        if (findById(item.getId()) != null) {
            throw new IllegalArgumentException("An item with id " + item.getId() + " already exists.");
        }
        items.add(item);
        if (item.getId() >= nextId) {
            nextId = item.getId() + 1;
        }
    }

    /**
     * @return the item with this identifier, or {@code null} when there is none
     */
    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * @return {@code true} when an item was removed
     */
    public boolean remove(int id) {
        LibraryItem item = findById(id);
        if (item == null) {
            return false;
        }
        items.remove(item);
        return true;
    }

    /**
     * @return a read-only view of the whole collection, in insertion order
     */
    public List<LibraryItem> getAll() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Case-insensitive search over title and author (publisher, for
     * magazines). An empty keyword returns everything.
     *
     * @param keyword text typed in the search box
     * @return the matching items
     */
    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(items);
        }
        String needle = keyword.trim().toLowerCase(Locale.ROOT);
        List<LibraryItem> matches = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                    || item.getAuthor().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(item);
            }
        }
        return matches;
    }

    /**
     * @return how many items are currently out with a borrower
     */
    public int borrowedCount() {
        int borrowed = 0;
        for (LibraryItem item : items) {
            if (item.isBorrowed()) {
                borrowed++;
            }
        }
        return borrowed;
    }

    public int size() {
        return items.size();
    }

    /**
     * Empties the collection. Used by "New" and before loading a file.
     */
    public void clear() {
        items.clear();
        nextId = 1;
    }
}
