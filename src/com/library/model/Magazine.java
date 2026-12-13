package com.library.model;

/**
 * A magazine issue. A magazine is still a {@link LibraryItem}, but instead of
 * an author it records the publisher and the issue number.
 */
public class Magazine extends LibraryItem {

    private String publisher;
    private int issueNumber;

    /**
     * @param id          unique identifier
     * @param title       magazine title, for example {@code "National Geographic"}
     * @param year        year of this issue
     * @param publisher   company that prints the magazine
     * @param issueNumber issue number, must be greater than zero
     * @throws IllegalArgumentException when any argument is invalid
     */
    public Magazine(int id, String title, int year, String publisher, int issueNumber) {
        super(id, title, year);
        setPublisher(publisher);
        setIssueNumber(issueNumber);
    }

    public String getPublisher() {
        return publisher;
    }

    /**
     * @param publisher the new publisher
     * @throws IllegalArgumentException when the publisher is {@code null} or blank
     */
    public void setPublisher(String publisher) {
        if (publisher == null || publisher.trim().isEmpty()) {
            throw new IllegalArgumentException("The publisher cannot be empty.");
        }
        this.publisher = publisher.trim();
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    /**
     * @param issueNumber the new issue number
     * @throws IllegalArgumentException when the number is zero or negative
     */
    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("The issue number must be greater than zero.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getAuthor() {
        return publisher;
    }

    @Override
    public String getGenre() {
        return "Magazine";
    }

    @Override
    public String getIssueLabel() {
        return "No. " + issueNumber;
    }

    @Override
    public String getKind() {
        return "Magazine";
    }

    @Override
    public String getDetails() {
        String text = "Type:      Magazine"
                + "\nTitle:     " + getTitle()
                + "\nPublisher: " + publisher
                + "\nYear:      " + getYear()
                + "\nIssue:     " + getIssueLabel()
                + "\nStatus:    " + getStatus();
        if (isBorrowed()) {
            text += "\nBorrower:  " + getBorrowerName();
        }
        return text;
    }
}
