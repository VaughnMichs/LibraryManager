package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the library as a small CSV file so the collection survives
 * closing the program.
 *
 * <p>The file uses one line per item and nine columns:</p>
 *
 * <pre>
 * type,id,title,year,author,genre,publisher,issue,borrower
 * Book,1,"The Hobbit",1937,J.R.R. Tolkien,Fantasy,,,
 * Magazine,2,"National Geographic",2024,,,National Geographic,No. 142,Ana
 * </pre>
 *
 * <p>Reading never throws for bad data: a broken line is skipped and reported
 * as a warning so a damaged file cannot crash the application.</p>
 */
public final class LibraryStore {

    private static final String HEADER = "type,id,title,year,author,genre,publisher,issue,borrower";
    private static final int COLUMN_COUNT = 9;

    private LibraryStore() {
        // utility class: never instantiated
    }

    /**
     * Writes every item to the file, replacing what was there before.
     *
     * @throws IOException when the file cannot be written
     */
    public static void save(List<LibraryItem> items, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(HEADER);
            writer.write("\n");
            for (LibraryItem item : items) {
                writer.write(toCsvLine(item));
                writer.write("\n");
            }
        }
    }

    /**
     * Reads a library file.
     *
     * @return the items that could be read, plus one warning per skipped line
     * @throws IOException when the file cannot be opened at all
     */
    public static LoadResult load(File file) throws IOException {
        List<LibraryItem> items = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (lineNumber == 1 && line.toLowerCase().startsWith("type,")) {
                    continue;
                }
                try {
                    LibraryItem item = parseLine(line);
                    if (item == null) {
                        warnings.add("Line " + lineNumber + " has an unknown item type and was skipped.");
                    } else {
                        items.add(item);
                    }
                } catch (RuntimeException ex) {
                    // A malformed row must never stop the whole file from loading.
                    warnings.add("Line " + lineNumber + " was skipped: " + ex.getMessage());
                }
            }
        }
        return new LoadResult(items, warnings);
    }

    private static String toCsvLine(LibraryItem item) {
        String author = "";
        String genre = "";
        String publisher = "";
        String issue = "";

        if (item instanceof Book) {
            Book book = (Book) item;
            author = book.getAuthor();
            genre = book.getGenre();
        } else if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            publisher = magazine.getPublisher();
            issue = String.valueOf(magazine.getIssueNumber());
        }

        return escape(item.getKind()) + ","
                + item.getId() + ","
                + escape(item.getTitle()) + ","
                + item.getYear() + ","
                + escape(author) + ","
                + escape(genre) + ","
                + escape(publisher) + ","
                + escape(issue) + ","
                + escape(item.isBorrowed() ? item.getBorrowerName() : "");
    }

    private static LibraryItem parseLine(String line) {
        List<String> columns = splitCsv(line);
        if (columns.size() < COLUMN_COUNT) {
            throw new IllegalArgumentException("expected " + COLUMN_COUNT + " columns but found " + columns.size());
        }

        String type = columns.get(0).trim();
        int id = Integer.parseInt(columns.get(1).trim());
        String title = columns.get(2);
        int year = Integer.parseInt(columns.get(3).trim());
        String author = columns.get(4).trim();
        String genre = columns.get(5).trim();
        String publisher = columns.get(6).trim();
        String issue = columns.get(7).trim();
        String borrower = columns.get(8).trim();

        LibraryItem item;
        if ("Book".equalsIgnoreCase(type)) {
            item = new Book(id, title, year, author, genre);
        } else if ("Magazine".equalsIgnoreCase(type)) {
            int issueNumber = issue.isEmpty() ? 0 : Integer.parseInt(issue);
            item = new Magazine(id, title, year, publisher, issueNumber);
        } else {
            return null;
        }

        if (!borrower.isEmpty()) {
            item.borrow(borrower);
        }
        return item;
    }

    /**
     * Splits one CSV line, honouring double quotes and doubled quotes inside
     * a quoted field ("a ""quoted"" word").
     */
    static List<String> splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        String text = value;
        boolean needsQuotes = text.contains(",") || text.contains("\"")
                || text.contains("\n") || text.contains("\r")
                || !text.equals(text.trim());
        if (!needsQuotes) {
            return text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    /**
     * What the loader managed to read.
     */
    public static final class LoadResult {

        private final List<LibraryItem> items;
        private final List<String> warnings;

        LoadResult(List<LibraryItem> items, List<String> warnings) {
            this.items = items;
            this.warnings = warnings;
        }

        public List<LibraryItem> getItems() {
            return items;
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }
}
