package com.library.model;

import java.time.Year;

/**
 * The base class of everything the library owns.
 *
 * <p>It holds the state every item shares (identifier, title, year) and it is
 * declared {@code abstract} because a "library item" on its own does not
 * describe a real thing: it only becomes useful through a subclass such as
 * {@link Book} or {@link Magazine}, which supply the missing
 * {@link #getDetails()} text.</p>
 *
 * <p>All fields are private. Every write goes through a setter that refuses
 * bad values, so an object can never be put into an invalid state by the GUI
 * or by the file loader.</p>
 */
public abstract class LibraryItem implements Borrowable {

    /** The year Gutenberg printed his first book; nothing can be older. */
    public static final int EARLIEST_YEAR = 1450;

    private final int id;
    private String title;
    private int year;
    private String borrowerName;

    /**
     * @param id    unique, positive identifier chosen by {@link com.library.service.Library}
     * @param title item title, must not be blank
     * @param year  year of publication, between {@value #EARLIEST_YEAR} and the current year
     * @throws IllegalArgumentException when any argument is invalid
     */
    protected LibraryItem(int id, String title, int year) {
        if (id <= 0) {
            throw new IllegalArgumentException("The identifier must be a positive number.");
        }
        this.id = id;
        setTitle(title);
        setYear(year);
        this.borrowerName = null;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    /**
     * @param title the new title
     * @throws IllegalArgumentException when the title is {@code null} or blank
     */
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("The title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    /**
     * @param year the new year of publication
     * @throws IllegalArgumentException when the year is outside the allowed range
     */
    public void setYear(int year) {
        int currentYear = Year.now().getValue();
        if (year < EARLIEST_YEAR || year > currentYear) {
            throw new IllegalArgumentException(
                    "The year must be between " + EARLIEST_YEAR + " and " + currentYear + ".");
        }
        this.year = year;
    }

    @Override
    public boolean isBorrowed() {
        return borrowerName != null;
    }

    @Override
    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public void borrow(String borrowerName) {
        String name = borrowerName == null ? "" : borrowerName.trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("The borrower's name cannot be empty.");
        }
        if (isBorrowed()) {
            throw new IllegalStateException(
                    "\"" + title + "\" is already borrowed by " + this.borrowerName + ".");
        }
        this.borrowerName = name;
    }

    @Override
    public void returnItem() {
        if (!isBorrowed()) {
            throw new IllegalStateException("\"" + title + "\" is not borrowed at the moment.");
        }
        borrowerName = null;
    }

    /**
     * @return short text for the status column of the table
     */
    public String getStatus() {
        return isBorrowed() ? "Borrowed by " + borrowerName : "Available";
    }

    /**
     * @return {@code "Book"} or {@code "Magazine"}, used by the table, the
     *         CSV file and the details dialog
     */
    public abstract String getKind();

    /**
     * The person or company responsible for the item. This is deliberately
     * abstract: a book has an author, a magazine has a publisher, and each
     * subclass reports its own field.
     *
     * @return author or publisher of this item
     */
    public abstract String getAuthor();

    /**
     * @return category of this item, for example {@code "Fantasy"}
     */
    public abstract String getGenre();

    /**
     * Short text for the "Issue" column, for example {@code "No. 31"}.
     * Books have no issue number, so the default is an empty string.
     *
     * @return the issue label, or an empty string when the item has none
     */
    public String getIssueLabel() {
        return "";
    }

    /**
     * Polymorphic method: every subclass builds its own description.
     *
     * @return a multi-line description shown when a row is double-clicked
     */
    public abstract String getDetails();

    @Override
    public String toString() {
        return getKind() + " #" + id + " \"" + title + "\" (" + year + ") - " + getStatus();
    }
}
