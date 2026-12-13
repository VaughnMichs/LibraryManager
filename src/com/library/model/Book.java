package com.library.model;

/**
 * A printed book: a {@link LibraryItem} that also knows its author and genre.
 *
 * <p>This class inherits the shared state and validation from
 * {@code LibraryItem} and adds the two fields that only books have.</p>
 */
public class Book extends LibraryItem {

    private String author;
    private String genre;

    /**
     * @param id     unique identifier
     * @param title  book title
     * @param year   year of publication
     * @param author name of the author
     * @param genre  category, for example {@code "Fantasy"}
     * @throws IllegalArgumentException when any argument is invalid
     */
    public Book(int id, String title, int year, String author, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    /**
     * @param author the new author
     * @throws IllegalArgumentException when the author is {@code null} or blank
     */
    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("The author cannot be empty.");
        }
        this.author = author.trim();
    }

    @Override
    public String getGenre() {
        return genre;
    }

    /**
     * @param genre the new genre
     * @throws IllegalArgumentException when the genre is {@code null} or blank
     */
    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Please choose a genre.");
        }
        this.genre = genre.trim();
    }

    @Override
    public String getKind() {
        return "Book";
    }

    @Override
    public String getDetails() {
        String text = "Type:      Book"
                + "\nTitle:     " + getTitle()
                + "\nAuthor:    " + author
                + "\nYear:      " + getYear()
                + "\nGenre:     " + genre
                + "\nStatus:    " + getStatus();
        if (isBorrowed()) {
            text += "\nBorrower:  " + getBorrowerName();
        }
        return text;
    }
}
