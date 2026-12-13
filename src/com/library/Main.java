package com.library;

import com.library.model.LibraryItem;
import com.library.service.Library;
import com.library.service.LibraryStore;
import com.library.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Entry point: prepares the collection and opens the main window.
 *
 * <p>Every Swing component is created inside {@link SwingUtilities#invokeLater},
 * because Swing is not thread safe and all window work must happen on the
 * event dispatch thread.</p>
 */
public final class Main {

    /** File the library is loaded from at start-up when it exists. */
    private static final String DEFAULT_FILE = "library.csv";

    private Main() {
        // utility class: never instantiated
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::openWindow);
    }

    private static void openWindow() {
        applyLookAndFeel();

        Library library = new Library();
        File file = new File(DEFAULT_FILE);
        String notice = null;

        if (file.isFile()) {
            try {
                LibraryStore.LoadResult result = LibraryStore.load(file);
                for (LibraryItem item : result.getItems()) {
                    library.add(item);
                }
                notice = describeWarnings(result.getWarnings());
            } catch (IOException ex) {
                notice = "The saved library \"" + file.getName() + "\" could not be read:\n"
                        + ex.getMessage() + "\n\nStarting with an empty library.";
                library.clear();
            } catch (IllegalArgumentException ex) {
                notice = "The saved library \"" + file.getName() + "\" contains duplicate entries:\n"
                        + ex.getMessage() + "\n\nStarting with an empty library.";
                library.clear();
            }
        }

        MainFrame frame = new MainFrame(library, file, notice);
        frame.setVisible(true);
    }

    private static String describeWarnings(List<String> warnings) {
        if (warnings.isEmpty()) {
            return null;
        }
        StringBuilder text = new StringBuilder("The library opened, but these lines were skipped:\n\n");
        int shown = 0;
        for (String warning : warnings) {
            if (shown == 5) {
                text.append("... and ").append(warnings.size() - shown).append(" more.");
                break;
            }
            text.append("- ").append(warning).append('\n');
            shown++;
        }
        return text.toString();
    }

    /**
     * Uses Nimbus when it is available, and the operating system look and feel
     * otherwise. A missing look and feel must never stop the program.
     */
    private static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Keep the default look and feel; the window still works.
        }
    }
}
