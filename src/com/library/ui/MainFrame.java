package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;
import com.library.service.LibraryStore;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.time.Year;
import java.util.List;
import java.util.Locale;

/**
 * Main window of the Personal Library Manager.
 *
 * <p>Layout: the window uses a {@link BorderLayout}; the input form inside it
 * uses a {@link GridLayout}; the button bar and the search bar use
 * {@link FlowLayout}. The table is the only place where items are listed, and
 * it is always rebuilt from {@link Library}, so the window never owns a second
 * copy of the data.</p>
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color HEADER_BACKGROUND = new Color(0x1D3557);
    private static final Color HEADER_SUBTITLE = new Color(0xC7D6EE);
    private static final Color MUTED_TEXT = new Color(0x5B6675);
    private static final Color TABLE_LINE = new Color(0xE3E7ED);
    private static final Color TABLE_ALT_ROW = new Color(0xF7F9FC);
    private static final Color BORROWED_TEXT = new Color(0xB45309);
    private static final Color AVAILABLE_TEXT = new Color(0x1C7C54);

    private final Library library;
    private final ItemTableModel tableModel;
    private final JTable table;
    private final ItemFormPanel form;
    private final JTextField searchField;
    private final JLabel summaryLabel;
    private final JLabel statusLabel;
    private final JLabel fileLabel;
    private final JButton addButton;
    private final JButton updateButton;
    private final JButton deleteButton;
    private final JButton borrowButton;
    private final JButton returnButton;
    private final JButton clearFormButton;
    private final JButton clearSearchButton;

    private File currentFile;
    private boolean dirty;

    /**
     * @param library       collection to display, already filled by {@link com.library.Main}
     * @param initialFile   file that the library was loaded from, may be {@code null}
     * @param startupNotice message to show once the window is on screen, may be {@code null}
     */
    public MainFrame(Library library, File initialFile, String startupNotice) {
        super("Personal Library Manager");
        this.library = library;
        this.currentFile = initialFile;
        this.tableModel = new ItemTableModel();
        this.table = new JTable(tableModel);
        this.form = new ItemFormPanel();
        this.searchField = new JTextField(22);
        this.summaryLabel = new JLabel(" ");
        this.statusLabel = new JLabel(" ");
        this.fileLabel = new JLabel(" ");
        this.addButton = new JButton("Add item");
        this.updateButton = new JButton("Save changes");
        this.deleteButton = new JButton("Delete");
        this.borrowButton = new JButton("Borrow");
        this.returnButton = new JButton("Return");
        this.clearFormButton = new JButton("Clear form");
        this.clearSearchButton = new JButton("Clear");

        buildInterface();
        wireEvents();
        refreshTable();
        updateSelectionState();
        updateFileLabel();

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(960, 620));
        setSize(1180, 820);
        setLocationRelativeTo(null);

        setStatus("Ready. Fill in the form and press \"Add item\" to start your library.");

        if (startupNotice != null && !startupNotice.isEmpty()) {
            final String notice = startupNotice;
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    MainFrame.this, notice, "Library file", JOptionPane.WARNING_MESSAGE));
        }
    }

    // ------------------------------------------------------------------
    // Building the interface
    // ------------------------------------------------------------------

    private void buildInterface() {
        setLayout(new BorderLayout());
        styleTable();

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        setJMenuBar(buildMenuBar());
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.add(buildBrandPanel(), BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(Color.WHITE);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(14, 18, 2, 18));
        formWrapper.add(form, BorderLayout.CENTER);
        header.add(formWrapper, BorderLayout.CENTER);
        return header;
    }

    private JComponent buildBrandPanel() {
        JPanel brand = new JPanel(new BorderLayout(0, 4));
        brand.setBackground(HEADER_BACKGROUND);
        brand.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));

        JLabel title = new JLabel("Personal Library Manager");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Add, search, edit, borrow and return the books and magazines in your collection.");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 12f));
        subtitle.setForeground(HEADER_SUBTITLE);

        brand.add(title, BorderLayout.NORTH);
        brand.add(subtitle, BorderLayout.CENTER);
        return brand;
    }

    private JComponent buildTableArea() {
        JPanel area = new JPanel(new BorderLayout(0, 8));
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(10, 18, 0, 18));
        area.add(buildSearchBar(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(TABLE_LINE));
        area.add(scrollPane, BorderLayout.CENTER);
        return area;
    }

    private JComponent buildSearchBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(Color.WHITE);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setBackground(Color.WHITE);
        controls.add(new JLabel("Search:"));
        searchField.setToolTipText("Filter the table by title or author");
        controls.add(searchField);
        controls.add(clearSearchButton);

        JLabel hint = new JLabel("Double-click a row to see the full details.");
        hint.setForeground(MUTED_TEXT);
        controls.add(Box.createHorizontalStrut(16));
        controls.add(hint);

        summaryLabel.setForeground(MUTED_TEXT);
        bar.add(controls, BorderLayout.WEST);
        bar.add(summaryLabel, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        footer.add(buildActionBar(), BorderLayout.NORTH);
        footer.add(buildStatusBar(), BorderLayout.SOUTH);
        return footer;
    }

    private JComponent buildActionBar() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setBackground(Color.WHITE);
        addButton.setFont(addButton.getFont().deriveFont(Font.BOLD));
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(Box.createHorizontalStrut(12));
        actions.add(borrowButton);
        actions.add(returnButton);
        actions.add(Box.createHorizontalStrut(12));
        actions.add(clearFormButton);
        return actions;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TABLE_LINE),
                BorderFactory.createEmptyBorder(6, 0, 0, 0)));
        statusLabel.setForeground(MUTED_TEXT);
        fileLabel.setForeground(MUTED_TEXT);
        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(fileLabel, BorderLayout.EAST);
        return bar;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        fileMenu.add(menuItem("New library", KeyEvent.VK_N, e -> onNewLibrary()));
        fileMenu.add(menuItem("Open...", KeyEvent.VK_O, e -> onOpen()));
        fileMenu.addSeparator();
        fileMenu.add(menuItem("Save", KeyEvent.VK_S, e -> save()));
        fileMenu.add(menuItem("Save as...", KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK,
                e -> saveAs()));
        fileMenu.addSeparator();
        fileMenu.add(menuItem("Exit", KeyEvent.VK_Q, e -> onExit()));

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);
        helpMenu.add(menuItem("About", 0, e -> showAbout()));

        bar.add(fileMenu);
        bar.add(helpMenu);
        return bar;
    }

    private JMenuItem menuItem(String text, int acceleratorKey, ActionListener action) {
        return menuItem(text, acceleratorKey, InputEvent.CTRL_DOWN_MASK, action);
    }

    private JMenuItem menuItem(String text, int acceleratorKey, int modifiers, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        if (acceleratorKey != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(acceleratorKey, modifiers));
        }
        item.addActionListener(action);
        return item;
    }

    private void styleTable() {
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(TABLE_LINE);
        table.setBackground(Color.WHITE);
        table.setFont(table.getFont().deriveFont(13f));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD, 12f));

        TableCellRenderer striped = new StripedCellRenderer();
        for (int column = 0; column < tableModel.getColumnCount(); column++) {
            table.getColumnModel().getColumn(column).setCellRenderer(striped);
        }

        int[] widths = {250, 190, 70, 120, 80, 170};
        for (int column = 0; column < widths.length; column++) {
            table.getColumnModel().getColumn(column).setPreferredWidth(widths[column]);
        }

        table.getColumnModel().getColumn(2).setCellRenderer(new CenteredCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new CenteredCellRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
    }

    // ------------------------------------------------------------------
    // Events
    // ------------------------------------------------------------------

    private void wireEvents() {
        addButton.addActionListener(e -> onAdd());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturnItem());
        clearFormButton.addActionListener(e -> {
            table.clearSelection();
            form.clear();
        });
        clearSearchButton.addActionListener(e -> {
            searchField.setText("");
            searchField.requestFocusInWindow();
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectionState();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    showDetails();
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });
    }

    private void onAdd() {
        FormValues values = readForm();
        if (values == null) {
            return;
        }

        LibraryItem created;
        try {
            if (form.isBookSelected()) {
                created = library.addBook(values.title, values.year, values.authorOrPublisher, values.genre);
            } else {
                created = library.addMagazine(values.title, values.year, values.authorOrPublisher, values.issue);
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }

        markDirty();
        refreshTable();
        selectById(created.getId());
        setStatus("Added \"" + created.getTitle() + "\" to the library.");
    }

    private void onUpdate() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            showError("Select an item in the table first.");
            return;
        }

        FormValues values = readForm();
        if (values == null) {
            return;
        }

        boolean isBook = item instanceof Book;
        if (form.isBookSelected() != isBook) {
            showError("\"" + item.getTitle() + "\" is a " + item.getKind().toLowerCase(Locale.ROOT)
                    + ". Delete it and add a new item if you want to change the type.");
            return;
        }

        try {
            item.setTitle(values.title);
            item.setYear(values.year);
            if (item instanceof Book) {
                Book book = (Book) item;
                book.setAuthor(values.authorOrPublisher);
                book.setGenre(values.genre);
            } else {
                Magazine magazine = (Magazine) item;
                magazine.setPublisher(values.authorOrPublisher);
                magazine.setIssueNumber(values.issue);
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }

        markDirty();
        refreshTable();
        selectById(item.getId());
        setStatus("Updated \"" + item.getTitle() + "\".");
    }

    private void onDelete() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            showError("Select an item in the table first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Remove \"" + item.getTitle() + "\" from the library?\nThis cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (!library.remove(item.getId())) {
            showError("That item is no longer in the library.");
            refreshTable();
            return;
        }

        markDirty();
        form.clear();
        refreshTable();
        setStatus("Removed \"" + item.getTitle() + "\".");
    }

    private void onBorrow() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            showError("Select an item to lend first.");
            return;
        }
        if (item.isBorrowed()) {
            showError("\"" + item.getTitle() + "\" is already borrowed by " + item.getBorrowerName() + ".");
            return;
        }

        String name = JOptionPane.showInputDialog(this,
                "Who is borrowing \"" + item.getTitle() + "\"?", "Borrow item", JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return;
        }
        name = name.trim();
        if (name.isEmpty()) {
            showError("The borrower's name cannot be empty.");
            return;
        }
        if (name.length() > 60) {
            showError("The borrower's name is too long (60 characters at most).");
            return;
        }

        try {
            item.borrow(name);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
            return;
        }

        markDirty();
        refreshTable();
        selectById(item.getId());
        setStatus("\"" + item.getTitle() + "\" is now borrowed by " + name + ".");
    }

    private void onReturnItem() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            showError("Select an item to return first.");
            return;
        }
        if (!item.isBorrowed()) {
            showError("\"" + item.getTitle() + "\" is not borrowed at the moment.");
            return;
        }

        String borrower = item.getBorrowerName();
        try {
            item.returnItem();
        } catch (IllegalStateException ex) {
            showError(ex.getMessage());
            return;
        }

        markDirty();
        refreshTable();
        selectById(item.getId());
        setStatus("\"" + item.getTitle() + "\" was returned by " + borrower + ".");
    }

    private void showDetails() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            showError("Select an item to see its details.");
            return;
        }

        // Called through a LibraryItem reference, so the subclass decides the text.
        String details = item.getDetails();
        JTextArea area = new JTextArea(details);
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JOptionPane.showMessageDialog(this, area, item.getKind() + " details", JOptionPane.PLAIN_MESSAGE);
    }

    // ------------------------------------------------------------------
    // File handling
    // ------------------------------------------------------------------

    private void onNewLibrary() {
        if (!confirmLeaveCurrentChanges("Start an empty library?")) {
            return;
        }
        library.clear();
        currentFile = null;
        dirty = false;
        searchField.setText("");
        form.clear();
        table.clearSelection();
        refreshTable();
        updateFileLabel();
        setStatus("Started a new, empty library.");
    }

    private void onOpen() {
        if (!confirmLeaveCurrentChanges("Open another file?")) {
            return;
        }

        JFileChooser chooser = new JFileChooser(workingDirectory());
        chooser.setDialogTitle("Open library file");
        chooser.setFileFilter(new FileNameExtensionFilter("Library files (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        try {
            LibraryStore.LoadResult result = LibraryStore.load(file);

            // Load into a temporary library first, so a broken file cannot
            // destroy the collection that is already open.
            Library loaded = new Library();
            for (LibraryItem item : result.getItems()) {
                loaded.add(item);
            }

            library.clear();
            for (LibraryItem item : loaded.getAll()) {
                library.add(item);
            }

            currentFile = file;
            dirty = false;
            searchField.setText("");
            form.clear();
            refreshTable();
            updateFileLabel();
            setStatus("Loaded " + library.size() + " item(s) from " + file.getName() + ".");

            if (!result.getWarnings().isEmpty()) {
                showWarnings(result.getWarnings());
            }
        } catch (IOException ex) {
            showError("The file could not be read:\n" + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            showError("The file contains problems and was not opened:\n" + ex.getMessage());
        }
    }

    private boolean save() {
        if (currentFile == null) {
            return saveAs();
        }
        return writeTo(currentFile);
    }

    private boolean saveAs() {
        JFileChooser chooser = new JFileChooser(workingDirectory());
        chooser.setDialogTitle("Save library as");
        chooser.setFileFilter(new FileNameExtensionFilter("Library files (*.csv)", "csv"));
        chooser.setSelectedFile(currentFile != null ? currentFile : new File("library.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        return writeTo(chooser.getSelectedFile());
    }

    private boolean writeTo(File file) {
        try {
            LibraryStore.save(library.getAll(), file);
        } catch (IOException ex) {
            showError("The library could not be saved:\n" + ex.getMessage());
            return false;
        }
        currentFile = file;
        dirty = false;
        updateFileLabel();
        setStatus("Saved " + library.size() + " item(s) to " + file.getName() + ".");
        return true;
    }

    private void onExit() {
        if (!confirmLeaveCurrentChanges("Exit the program?")) {
            return;
        }
        dispose();
        System.exit(0);
    }

    private boolean confirmLeaveCurrentChanges(String question) {
        if (!dirty) {
            return true;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                question + "\nSave your changes first?", "Unsaved changes",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            return save();
        }
        return choice == JOptionPane.NO_OPTION;
    }

    private File workingDirectory() {
        if (currentFile != null && currentFile.getParentFile() != null) {
            return currentFile.getParentFile();
        }
        return new File(".");
    }

    // ------------------------------------------------------------------
    // Table and form helpers
    // ------------------------------------------------------------------

    /**
     * Rebuilds the table from the real collection. The selected row is kept
     * when it is still visible after the refresh.
     */
    private void refreshTable() {
        LibraryItem selected = getSelectedItem();
        int selectedId = selected == null ? -1 : selected.getId();

        List<LibraryItem> visible = library.search(searchField.getText());
        tableModel.setItems(visible);

        if (selectedId > 0) {
            selectById(selectedId);
        }
        summaryLabel.setText(library.size() + " item(s)  |  " + library.borrowedCount()
                + " borrowed  |  showing " + visible.size());
    }

    private void selectById(int id) {
        for (int modelRow = 0; modelRow < tableModel.getRowCount(); modelRow++) {
            if (tableModel.getItemAt(modelRow).getId() == id) {
                int viewRow = table.convertRowIndexToView(modelRow);
                if (viewRow >= 0) {
                    table.setRowSelectionInterval(viewRow, viewRow);
                    table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
                }
                return;
            }
        }
    }

    private LibraryItem getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
            return null;
        }
        return tableModel.getItemAt(modelRow);
    }

    private void updateSelectionState() {
        LibraryItem selected = getSelectedItem();
        boolean hasSelection = selected != null;
        updateButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        borrowButton.setEnabled(hasSelection && !selected.isBorrowed());
        returnButton.setEnabled(hasSelection && selected.isBorrowed());

        if (hasSelection) {
            form.showItem(selected);
        }
    }

    private void markDirty() {
        dirty = true;
        updateFileLabel();
    }

    private void updateFileLabel() {
        String name = currentFile == null ? "not saved yet" : currentFile.getName();
        fileLabel.setText("File: " + name + (dirty ? "  (unsaved changes)" : ""));
        setTitle("Personal Library Manager - " + name);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your input", JOptionPane.WARNING_MESSAGE);
    }

    private void showWarnings(List<String> warnings) {
        StringBuilder text = new StringBuilder("Some lines of the file could not be read:\n\n");
        int shown = 0;
        for (String warning : warnings) {
            if (shown == 5) {
                text.append("... and ").append(warnings.size() - shown).append(" more.");
                break;
            }
            text.append("- ").append(warning).append('\n');
            shown++;
        }
        JOptionPane.showMessageDialog(this, text.toString(), "Import warnings", JOptionPane.WARNING_MESSAGE);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "Personal Library Manager\n"
                        + "OOP 1 final project, built with Java Swing.\n\n"
                        + "Stores books and magazines, searches them, lends them out\n"
                        + "and keeps everything in a small CSV file.\n\n"
                        + "Java " + System.getProperty("java.version"),
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Reads and validates the form.
     *
     * @return the values, or {@code null} after showing an error message
     */
    private FormValues readForm() {
        String title = form.getTitleText();
        if (title.isEmpty()) {
            showError("The title cannot be empty.");
            form.focusTitle();
            return null;
        }

        String author = form.getAuthorText();
        if (author.isEmpty()) {
            showError(form.isBookSelected() ? "The author cannot be empty." : "The publisher cannot be empty.");
            form.focusAuthor();
            return null;
        }

        int year;
        try {
            year = Integer.parseInt(form.getYearText());
        } catch (NumberFormatException ex) {
            showError("The year must be a whole number, for example 1998.");
            form.focusYear();
            return null;
        }

        int currentYear = Year.now().getValue();
        if (year < LibraryItem.EARLIEST_YEAR || year > currentYear) {
            showError("The year must be between " + LibraryItem.EARLIEST_YEAR + " and " + currentYear + ".");
            form.focusYear();
            return null;
        }

        String genre = "";
        int issue = 0;
        if (form.isBookSelected()) {
            genre = form.getGenreText();
            if (genre.isEmpty()) {
                showError("Please choose a genre for the book.");
                return null;
            }
        } else {
            try {
                issue = Integer.parseInt(form.getIssueText());
            } catch (NumberFormatException ex) {
                showError("The issue number must be a whole number.");
                form.focusIssue();
                return null;
            }
            if (issue <= 0) {
                showError("The issue number must be greater than zero.");
                form.focusIssue();
                return null;
            }
        }

        return new FormValues(title, author, year, genre, issue);
    }

    /**
     * The validated contents of the form, passed from {@link #readForm()} to
     * the action that needs them.
     */
    private static final class FormValues {

        private final String title;
        private final String authorOrPublisher;
        private final int year;
        private final String genre;
        private final int issue;

        private FormValues(String title, String authorOrPublisher, int year, String genre, int issue) {
            this.title = title;
            this.authorOrPublisher = authorOrPublisher;
            this.year = year;
            this.genre = genre;
            this.issue = issue;
        }
    }

    // ------------------------------------------------------------------
    // Cell renderers
    // ------------------------------------------------------------------

    /**
     * Default renderer plus a very light zebra striping so wide rows stay
     * readable.
     */
    private static class StripedCellRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                component.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                component.setForeground(table.getForeground());
            }
            return component;
        }
    }

    private static final class CenteredCellRenderer extends StripedCellRenderer {

        private static final long serialVersionUID = 1L;

        private CenteredCellRenderer() {
            setHorizontalAlignment(CENTER);
        }
    }

    /**
     * Colours the status column: orange while an item is out, green when it is
     * back on the shelf.
     */
    private static final class StatusCellRenderer extends StripedCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString();
            if (!isSelected) {
                component.setForeground(text.startsWith("Borrowed") ? BORROWED_TEXT : AVAILABLE_TEXT);
            }
            return component;
        }
    }
}
