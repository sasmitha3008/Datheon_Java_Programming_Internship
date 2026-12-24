package library.ui;

import library.exception.LibraryException;
import library.model.Book;
import library.model.Member;
import library.model.Transaction;
import library.service.LibraryManager;
import library.util.InputValidator;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Reports & Data Storage panel: CSV exports (inventory, members, transactions, overdue, or all),
 * live preview table, backup, manual reload, and permanent storage path display.
 */
public class ReportsPanel extends JPanel implements RefreshablePanel {
    private final LibraryManager manager;
    private final Runnable onDataChanged;

    private final JLabel lblDataDir = new JLabel();
    private final JLabel lblRecordSummary = new JLabel();
    private final JComboBox<String> cmbPreview = new JComboBox<>(
            new String[]{"Book Inventory", "Members", "All Transactions", "Overdue & Unpaid Fines"});
    private final DefaultTableModel previewModel;
    private final JTable previewTable;

    public ReportsPanel(LibraryManager manager, Runnable onDataChanged) {
        this.manager = manager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        JLabel title = new JLabel("Reports & CSV Storage");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Export inventory, members, transactions, and overdue reports to CSV or manage stored files");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(sub);
        header.add(heading, BorderLayout.WEST);

        // Export action cards
        JPanel exportGrid = new JPanel(new GridLayout(1, 5, 10, 0));
        exportGrid.setOpaque(false);
        exportGrid.add(createExportCard(
                "Inventory Report", "Books, copies & stock status", "Export CSV",
                UITheme.PRIMARY, () -> exportSingle("Inventory")));
        exportGrid.add(createExportCard(
                "Members Report", "Profiles, limits & expiry", "Export CSV",
                UITheme.SUCCESS, () -> exportSingle("Members")));
        exportGrid.add(createExportCard(
                "Transactions", "Complete checkout & return log", "Export CSV",
                UITheme.INFO, () -> exportSingle("Transactions")));
        exportGrid.add(createExportCard(
                "Overdue Fines", "Late loans & unpaid balances", "Export CSV",
                UITheme.DANGER, () -> exportSingle("Overdue")));
        exportGrid.add(createExportCard(
                "Export All", "Save all 4 CSV reports to folder", "Export All",
                UITheme.PURPLE, this::exportAllReports));

        // Storage controls card
        JPanel storageCard = UITheme.createCardPanel(12);
        JPanel storageTop = new JPanel(new BorderLayout(12, 0));
        storageTop.setOpaque(false);

        JPanel storageInfo = new JPanel();
        storageInfo.setLayout(new BoxLayout(storageInfo, BoxLayout.Y_AXIS));
        storageInfo.setOpaque(false);
        storageInfo.add(UITheme.createSectionTitle("Permanent CSV Storage"));
        lblDataDir.setFont(UITheme.FONT_SMALL);
        lblDataDir.setForeground(UITheme.TEXT_SECONDARY);
        lblRecordSummary.setFont(UITheme.FONT_SMALL_BOLD);
        lblRecordSummary.setForeground(UITheme.TEXT_PRIMARY);
        storageInfo.add(Box.createVerticalStrut(4));
        storageInfo.add(lblDataDir);
        storageInfo.add(Box.createVerticalStrut(2));
        storageInfo.add(lblRecordSummary);

        JPanel storageButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        storageButtons.setOpaque(false);
        JButton btnSaveAll = UITheme.createSuccessButton("Save All Now");
        JButton btnReload = UITheme.createSecondaryButton("Reload from CSV");
        JButton btnLoadDemo = UITheme.createButton("Load Demo Data", UITheme.WARNING, java.awt.Color.WHITE);
        JButton btnBackup = UITheme.createPrimaryButton("Backup Data");
        JButton btnOpenFolder = UITheme.createSecondaryButton("Open Data Folder");

        btnSaveAll.addActionListener(e -> saveAll());
        btnReload.addActionListener(e -> reloadData());
        btnLoadDemo.addActionListener(e -> loadDemoData());
        btnBackup.addActionListener(e -> backupData());
        btnOpenFolder.addActionListener(e -> openDataFolder());

        storageButtons.add(btnSaveAll);
        storageButtons.add(btnReload);
        storageButtons.add(btnLoadDemo);
        storageButtons.add(btnBackup);
        storageButtons.add(btnOpenFolder);

        storageTop.add(storageInfo, BorderLayout.CENTER);
        storageTop.add(storageButtons, BorderLayout.EAST);
        storageCard.add(storageTop, BorderLayout.CENTER);

        // Live preview card
        JPanel previewCard = UITheme.createCardPanel(12);
        JPanel previewHeader = new JPanel(new BorderLayout());
        previewHeader.setOpaque(false);
        previewHeader.setBorder(new EmptyBorder(0, 0, 10, 0));
        previewHeader.add(UITheme.createSectionTitle("Live Report Preview"), BorderLayout.WEST);

        JPanel previewControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        previewControls.setOpaque(false);
        previewControls.add(UITheme.createFieldLabel("Dataset:"));
        UITheme.styleComboBox(cmbPreview);
        cmbPreview.addActionListener(e -> refreshPreview());
        JButton btnRefreshPreview = UITheme.createSecondaryButton("Refresh");
        btnRefreshPreview.addActionListener(e -> refreshData());
        previewControls.add(cmbPreview);
        previewControls.add(btnRefreshPreview);
        previewHeader.add(previewControls, BorderLayout.EAST);

        previewModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        previewTable = new JTable(previewModel);
        UITheme.styleTable(previewTable);

        previewCard.add(previewHeader, BorderLayout.NORTH);
        previewCard.add(UITheme.wrapTable(previewTable), BorderLayout.CENTER);

        JPanel upper = new JPanel(new BorderLayout(0, 12));
        upper.setOpaque(false);
        upper.add(exportGrid, BorderLayout.NORTH);
        upper.add(storageCard, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(upper, BorderLayout.NORTH);
        body.add(previewCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createExportCard(String title, String subtitle, String buttonText, Color accent, Runnable action) {
        JPanel card = UITheme.createCardPanel(12);
        card.setLayout(new BorderLayout(0, 8));

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UITheme.FONT_BODY_BOLD);
        t.setForeground(UITheme.TEXT_PRIMARY);
        JLabel s = new JLabel("<html>" + subtitle + "</html>");
        s.setFont(UITheme.FONT_SMALL);
        s.setForeground(UITheme.TEXT_SECONDARY);
        text.add(t);
        text.add(Box.createVerticalStrut(3));
        text.add(s);

        JButton btn = UITheme.createButton(buttonText, accent, Color.WHITE);
        btn.addActionListener(e -> action.run());

        card.add(text, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refreshData() {
        lblDataDir.setText("Data folder: " + manager.getStorage().getDataDirectory());
        String demoSuffix = manager.isSampleDataLoaded() ? "  [DEMO DATA ACTIVE]" : "";
        lblRecordSummary.setText("Stored records: "
                + manager.getAllBooks().size() + " book(s)  |  "
                + manager.getAllMembers().size() + " member(s)  |  "
                + manager.getAllTransactions().size() + " transaction(s)" + demoSuffix);
        refreshPreview();
    }

    private void refreshPreview() {
        String selected = (cmbPreview.getSelectedItem() == null)
                ? "Book Inventory"
                : cmbPreview.getSelectedItem().toString();
        LocalDate today = LocalDate.now();

        if ("Book Inventory".equals(selected)) {
            previewModel.setDataVector(new Object[0][0], new String[]{
                    "Book ID", "Title", "Author", "ISBN", "Category", "Total", "Available", "Borrowed", "Status"
            });
            for (Book b : manager.getAllBooks()) {
                previewModel.addRow(new Object[]{
                        b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCategory(),
                        b.getTotalCopies(), b.getAvailableCopies(), b.getBorrowedCopies(), b.getAvailabilityStatus()
                });
            }
        } else if ("Members".equals(selected)) {
            previewModel.setDataVector(new Object[0][0], new String[]{
                    "Member ID", "Name", "Email", "Phone", "Type", "Active Loans", "Expiry", "Status"
            });
            for (Member m : manager.getAllMembers()) {
                previewModel.addRow(new Object[]{
                        m.getId(), m.getName(), m.getEmail(), m.getPhone(),
                        m.getMemberType().getDisplayName(), manager.countActiveLoansForMember(m.getId()),
                        InputValidator.formatDate(m.getMembershipExpiry()), m.getStatusLabel(today)
                });
            }
        } else if ("All Transactions".equals(selected)) {
            previewModel.setDataVector(new Object[0][0], new String[]{
                    "Tx ID", "Book", "Member", "Checkout", "Due Date", "Return Date", "Overdue Days", "Fine", "Paid", "Status"
            });
            for (Transaction tx : manager.getAllTransactions()) {
                double fine = manager.getEffectiveFine(tx, today);
                String status = tx.isCurrentlyOverdue(today) ? "Overdue" : tx.getStatus().getDisplayName();
                previewModel.addRow(new Object[]{
                        tx.getId(), manager.resolveBookTitle(tx), manager.resolveMemberName(tx),
                        InputValidator.formatDate(tx.getCheckoutDate()),
                        InputValidator.formatDate(tx.getDueDate()),
                        InputValidator.formatDate(tx.getReturnDate()),
                        manager.getOverdueDays(tx, today),
                        InputValidator.formatCurrency(fine),
                        InputValidator.formatCurrency(tx.getFinePaid()),
                        status
                });
            }
        } else {
            previewModel.setDataVector(new Object[0][0], new String[]{
                    "Tx ID", "Book", "Member", "Due Date", "Days Overdue", "Total Fine", "Paid", "Balance Due", "Status"
            });
            for (Transaction tx : manager.getOverdueAndUnpaidTransactions(today, "All Requiring Action")) {
                double fine = manager.getEffectiveFine(tx, today);
                double bal = tx.getBalanceDue(fine);
                previewModel.addRow(new Object[]{
                        tx.getId(), manager.resolveBookTitle(tx), manager.resolveMemberName(tx),
                        InputValidator.formatDate(tx.getDueDate()),
                        manager.getOverdueDays(tx, today),
                        InputValidator.formatCurrency(fine),
                        InputValidator.formatCurrency(tx.getFinePaid()),
                        InputValidator.formatCurrency(bal),
                        tx.isReturned() ? "Returned - Unpaid" : "Overdue"
                });
            }
        }
        int lastCol = previewTable.getColumnCount() - 1;
        if (lastCol >= 0) {
            previewTable.getColumnModel().getColumn(lastCol).setCellRenderer(new UITheme.StatusBadgeRenderer());
        }
    }

    private void exportSingle(String kind) {
        String date = InputValidator.formatDate(LocalDate.now());
        String defaultName = switch (kind) {
            case "Inventory" -> "library_inventory_" + date + ".csv";
            case "Members" -> "library_members_" + date + ".csv";
            case "Transactions" -> "library_transactions_" + date + ".csv";
            default -> "library_overdue_" + date + ".csv";
        };
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export " + kind + " CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            switch (kind) {
                case "Inventory" -> manager.exportInventoryCsv(file.toPath());
                case "Members" -> manager.exportMembersCsv(file.toPath());
                case "Transactions" -> manager.exportTransactionsCsv(file.toPath(), LocalDate.now());
                default -> manager.exportOverdueCsv(file.toPath(), LocalDate.now());
            }
            UITheme.showSuccess(this, "Export Complete", kind + " report exported to:\n" + file.getAbsolutePath());
        } catch (LibraryException ex) {
            UITheme.showError(this, "Export Failed", ex.getMessage());
        }
    }

    private void exportAllReports() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Folder for All CSV Reports");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path folder = chooser.getSelectedFile().toPath();
        LocalDate today = LocalDate.now();
        String date = InputValidator.formatDate(today);
        try {
            manager.exportInventoryCsv(folder.resolve("library_inventory_" + date + ".csv"));
            manager.exportMembersCsv(folder.resolve("library_members_" + date + ".csv"));
            manager.exportTransactionsCsv(folder.resolve("library_transactions_" + date + ".csv"), today);
            manager.exportOverdueCsv(folder.resolve("library_overdue_" + date + ".csv"), today);
            UITheme.showSuccess(this, "All Reports Exported",
                    "Saved 4 CSV reports to:\n" + folder.toAbsolutePath());
        } catch (LibraryException ex) {
            UITheme.showError(this, "Export Failed", ex.getMessage());
        }
    }

    private void saveAll() {
        try {
            manager.saveAllToStorage();
            UITheme.showSuccess(this, "Data Saved",
                    "All library records saved successfully to:\n" + manager.getStorage().getDataDirectory());
        } catch (LibraryException ex) {
            UITheme.showError(this, "Save Failed", ex.getMessage());
        }
    }

    private void reloadData() {
        if (!UITheme.confirmAction(this, "Reload from CSV",
                "Reload all records from disk CSV files?")) {
            return;
        }
        try {
            manager.reloadFromStorage();
            onDataChanged.run();
            UITheme.showSuccess(this, "Data Reloaded", "Records reloaded from CSV storage.");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Reload Failed", ex.getMessage());
        }
    }

    private void loadDemoData() {
        try {
            boolean loaded = manager.loadSampleDataIfEmpty();
            if (loaded) {
                onDataChanged.run();
                UITheme.showSuccess(this, "Demo Data Loaded",
                        "Loaded demonstration sample records into CSV files:\n"
                                + "• 10 books across 8 categories\n"
                                + "• 5 library members\n"
                                + "• 5 active checkouts (including 2 overdue)\n"
                                + "• 3 completed returns");
            } else {
                UITheme.showWarning(this, "Existing Records Preserved",
                        "Demo data was NOT loaded because your library already contains records.\n"
                                + "Existing user data will never be overwritten.");
            }
        } catch (LibraryException ex) {
            UITheme.showError(this, "Load Demo Data Failed", ex.getMessage());
        }
    }

    private void backupData() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Backup Destination Folder");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Path backupDir = manager.backupData(chooser.getSelectedFile().toPath());
            UITheme.showSuccess(this, "Backup Created", "CSV backup created at:\n" + backupDir.toAbsolutePath());
        } catch (LibraryException ex) {
            UITheme.showError(this, "Backup Failed", ex.getMessage());
        }
    }

    private void openDataFolder() {
        try {
            File dir = manager.getStorage().getDataDirectory().toFile();
            if (!dir.exists()) {
                dir.mkdirs();
            }
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(dir);
            } else {
                UITheme.showSuccess(this, "Data Folder Path", dir.getAbsolutePath());
            }
        } catch (Exception ex) {
            UITheme.showError(this, "Cannot Open Folder",
                    "Folder path: " + manager.getStorage().getDataDirectory() + "\nError: " + ex.getMessage());
        }
    }
}
