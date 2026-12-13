package com.library.ui;

import com.library.model.LibraryItem;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter between the {@link LibraryItem} objects and the {@link javax.swing.JTable}.
 *
 * <p>The model keeps a snapshot of whatever rows are on screen. The real data
 * still lives in {@link com.library.service.Library}; this class can be thrown
 * away and rebuilt at any time with {@link #setItems(List)}.</p>
 */
public class ItemTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
            "Title", "Author / Publisher", "Year", "Genre", "Issue", "Status"
    };

    private static final Class<?>[] COLUMN_TYPES = {
            String.class, String.class, Integer.class, String.class, String.class, String.class
    };

    private List<LibraryItem> items = new ArrayList<>();

    /**
     * Replaces the visible rows. The caller decides what to show: everything,
     * or only the search results.
     */
    public void setItems(List<LibraryItem> items) {
        this.items = new ArrayList<>(items);
        fireTableDataChanged();
    }

    /**
     * @param rowIndex row in the model (not in the sorted view)
     * @return the item behind that row
     */
    public LibraryItem getItemAt(int rowIndex) {
        return items.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return COLUMN_TYPES[columnIndex];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        // Editing happens in the form, so the table stays read-only.
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        LibraryItem item = items.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return item.getTitle();
            case 1:
                return item.getAuthor();
            case 2:
                return item.getYear();
            case 3:
                return item.getGenre();
            case 4:
                return item.getIssueLabel();
            case 5:
                return item.getStatus();
            default:
                return "";
        }
    }
}
