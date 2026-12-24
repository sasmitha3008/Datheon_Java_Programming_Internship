import library.exception.StorageException;
import library.service.LibraryManager;
import library.storage.CsvStorageManager;
import library.storage.DataStorage;
import library.ui.LibraryFrame;
import library.ui.UITheme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point for the Digital Library Inventory & Checkout Management System.
 */
public class Main {
    private static final String DEFAULT_DATA_DIR = "data";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel if system L&F is unavailable.
        }

        Path dataDirectory = (args.length > 0 && !args[0].trim().isEmpty())
                ? Paths.get(args[0].trim())
                : Paths.get(DEFAULT_DATA_DIR);

        SwingUtilities.invokeLater(() -> {
            try {
                DataStorage storage = new CsvStorageManager(dataDirectory);
                LibraryManager manager = new LibraryManager(storage);
                LibraryFrame frame = new LibraryFrame(manager);
                frame.setVisible(true);
            } catch (StorageException ex) {
                UITheme.showError(
                        null,
                        "Storage Initialization Error",
                        "Could not initialize or load CSV data from:\n"
                                + dataDirectory.toAbsolutePath() + "\n\n"
                                + ex.getMessage());
                System.exit(1);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Unexpected startup error:\n" + ex.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
