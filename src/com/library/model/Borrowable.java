package com.library.model;

/**
 * A contract for anything in the library that can leave the shelf and come
 * back again.
 *
 * <p>Keeping this behaviour in an interface means the rest of the program can
 * ask "can this be borrowed?" without caring whether the item is a {@link Book}
 * or a {@link Magazine}.</p>
 */
public interface Borrowable {

    /**
     * Lends the item to somebody.
     *
     * @param borrowerName full name of the person taking the item
     * @throws IllegalArgumentException when the name is empty
     * @throws IllegalStateException    when the item is already borrowed
     */
    void borrow(String borrowerName);

    /**
     * Puts the item back on the shelf.
     *
     * @throws IllegalStateException when the item is not currently borrowed
     */
    void returnItem();

    /**
     * @return {@code true} while the item is out with a borrower
     */
    boolean isBorrowed();

    /**
     * @return the borrower's name, or {@code null} when the item is available
     */
    String getBorrowerName();
}
