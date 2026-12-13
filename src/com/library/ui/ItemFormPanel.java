package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * The row of input fields at the top of the window.
 *
 * <p>The panel only collects text. It creates no objects and stores nothing:
 * {@link MainFrame} reads the values, validates them and asks the
 * {@link com.library.service.Library} to make the change.</p>
 */
public class ItemFormPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String TYPE_BOOK = "Book";
    private static final String TYPE_MAGAZINE = "Magazine";

    private static final String[] TYPES = {TYPE_BOOK, TYPE_MAGAZINE};

    private static final String[] GENRES = {
            "Fiction", "Non-Fiction", "Fantasy", "Science Fiction", "Mystery",
            "Thriller", "Romance", "History", "Biography", "Science",
            "Poetry", "Reference"
    };

    private final JTextField titleField = new JTextField(18);
    private final JTextField authorField = new JTextField(18);
    private final JTextField yearField = new JTextField(8);
    private final JTextField issueField = new JTextField(8);
    private final JComboBox<String> typeCombo = new JComboBox<>(TYPES);
    private final JComboBox<String> genreCombo = new JComboBox<>(GENRES);
    private final JLabel authorLabel = new JLabel("Author:");

    public ItemFormPanel() {
        setLayout(new GridLayout(0, 4, 12, 8));
        setOpaque(false);

        TitledBorder title = BorderFactory.createTitledBorder("Item details");
        title.setTitleFont(title.getTitleFont().deriveFont(Font.BOLD));
        title.setTitleColor(new Color(0x1F2A37));
        setBorder(BorderFactory.createCompoundBorder(
                title, BorderFactory.createEmptyBorder(4, 8, 8, 8)));

        add(new JLabel("Title:"));
        add(titleField);
        add(new JLabel("Type:"));
        add(typeCombo);

        add(authorLabel);
        add(authorField);
        add(new JLabel("Genre:"));
        add(genreCombo);

        add(new JLabel("Year:"));
        add(yearField);
        add(new JLabel("Issue no.:"));
        add(issueField);

        yearField.setToolTipText("Whole number between 1450 and the current year");
        titleField.setToolTipText("Required");

        typeCombo.addActionListener(e -> onTypeChanged());
        onTypeChanged();
    }

    /**
     * Shows or hides the fields that only make sense for one of the two types:
     * a magazine has a publisher and an issue number, a book has a genre.
     */
    private void onTypeChanged() {
        boolean book = isBookSelected();
        authorLabel.setText(book ? "Author:" : "Publisher:");
        authorField.setToolTipText(book ? "Who wrote the book" : "Who prints the magazine");
        genreCombo.setEnabled(book);
        issueField.setEnabled(!book);
    }

    public boolean isBookSelected() {
        return TYPE_BOOK.equals(typeCombo.getSelectedItem());
    }

    public String getTitleText() {
        return titleField.getText().trim();
    }

    public String getAuthorText() {
        return authorField.getText().trim();
    }

    public String getYearText() {
        return yearField.getText().trim();
    }

    public String getIssueText() {
        return issueField.getText().trim();
    }

    public String getGenreText() {
        Object selected = genreCombo.getSelectedItem();
        return selected == null ? "" : selected.toString().trim();
    }

    /**
     * Fills the form with an existing item so it can be edited.
     */
    public void showItem(LibraryItem item) {
        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));

        if (item instanceof Book) {
            Book book = (Book) item;
            typeCombo.setSelectedItem(TYPE_BOOK);
            authorField.setText(book.getAuthor());
            genreCombo.setSelectedItem(book.getGenre());
            issueField.setText("");
        } else if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            typeCombo.setSelectedItem(TYPE_MAGAZINE);
            authorField.setText(magazine.getPublisher());
            issueField.setText(String.valueOf(magazine.getIssueNumber()));
        }
        onTypeChanged();
    }

    /**
     * Empties every field and puts the cursor back in the title box.
     */
    public void clear() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        issueField.setText("");
        typeCombo.setSelectedItem(TYPE_BOOK);
        genreCombo.setSelectedIndex(0);
        onTypeChanged();
        titleField.requestFocusInWindow();
    }

    public void focusTitle() {
        titleField.requestFocusInWindow();
    }

    public void focusAuthor() {
        authorField.requestFocusInWindow();
    }

    public void focusYear() {
        yearField.requestFocusInWindow();
    }

    public void focusIssue() {
        issueField.requestFocusInWindow();
    }
}
