package library.ui;

import library.exception.LibraryException;
import library.model.Transaction;
import library.service.LibraryManager;
import library.util.InputValidator;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Book Return panel: return issued books, restore available copies, calculate overdue fines,
 * and display BOTH active checkouts and completed return history simultaneously.
 */
public class ReturnPanel extends JPanel implements RefreshablePanel {
    private final LibraryManager manager;
    private final Runnable onDataChanged;

    private final JTextField txtSearch = UITheme.createTextField(20);
    private final JLabel lblActiveCount = new JLabel("0 active");
    private final JLabel lblReturnedCount = new JLabel("0 returned");
    private final JLabel lblSelectedTx = new JLabel("Select an active loan from the table below");
    private final JTextField txtReturnDate = UITheme.createTextField(12);
    private final JLabel lblOverduePreview = new JLabel("0 day(s)");
    private final JLabel lblFinePreview = new JLabel("$0.00");
    private final JLabel lblAlreadyPaid = new JLabel("$0.00");
    private final JTextField txtFinePayment = UITheme.createTextField(10);
    private final JButton btnReturn = UITheme.createSuccessButton("Process Return");

    private final DefaultTableModel activeTableModel;
    private final JTable activeTable;
    private final DefaultTableModel returnedTableModel;
    private String selectedTxId = null;

    public ReturnPanel(LibraryManager manager, Runnable onDataChanged) {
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
        JLabel title = new JLabel("Book Return & History");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Return checked-out books, restore available copies, and inspect completed return history");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(sub);
        header.add(heading, BorderLayout.WEST);

        // Return processing card
        JPanel returnCard = UITheme.createCardPanel(14);
        JLabel cardTitle = UITheme.createSectionTitle("Return Details");
        cardTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        returnCard.add(cardTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblSelectedTx.setFont(UITheme.FONT_BODY_BOLD);
        lblSelectedTx.setForeground(UITheme.PRIMARY);
        txtReturnDate.setText(InputValidator.formatDate(LocalDate.now()));
        txtFinePayment.setText("0.00");
        lblOverduePreview.setFont(UITheme.FONT_BODY_BOLD);
        lblFinePreview.setFont(UITheme.FONT_BODY_BOLD);
        lblFinePreview.setForeground(UITheme.DANGER);
        lblAlreadyPaid.setFont(UITheme.FONT_BODY_BOLD);
        lblAlreadyPaid.setForeground(UITheme.SUCCESS);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 6; gbc.weightx = 1.0;
        grid.add(lblSelectedTx, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Return Date (YYYY-MM-DD) *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        grid.add(txtReturnDate, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Overdue Days:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.15;
        grid.add(lblOverduePreview, gbc);

        gbc.gridx = 4; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Assessed Fine:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.15;
        grid.add(lblFinePreview, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Fine Paid Now ($)"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        grid.add(txtFinePayment, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Already Paid:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.15;
        grid.add(lblAlreadyPaid, gbc);

        JButton btnPayFull = UITheme.createSecondaryButton("Fill Full Balance");
        btnPayFull.addActionListener(e -> fillFullBalance());
        gbc.gridx = 4; gbc.gridwidth = 2; gbc.weightx = 0.2;
        grid.add(btnPayFull, gbc);

        returnCard.add(grid, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(10, 0, 0, 0));
        JButton btnClear = UITheme.createSecondaryButton("Clear Selection");
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");

        btnReturn.addActionListener(e -> processReturn());
        btnClear.addActionListener(e -> clearSelection());
        btnRefresh.addActionListener(e -> refreshData());

        actions.add(btnReturn);
        actions.add(btnClear);
        actions.add(btnRefresh);
        actions.add(Box.createHorizontalStrut(18));
        actions.add(UITheme.createFieldLabel("Filter Both Tables:"));
        txtSearch.setToolTipText("Filter by Tx ID, Book ID/title, or Member ID/name");
        actions.add(txtSearch);
        returnCard.add(actions, BorderLayout.SOUTH);

        // Active checkouts table (top of split)
        JPanel activeCard = UITheme.createCardPanel(12);
        JPanel activeHeader = new JPanel(new BorderLayout());
        activeHeader.setOpaque(false);
        activeHeader.setBorder(new EmptyBorder(0, 0, 8, 0));
        activeHeader.add(UITheme.createSectionTitle("Active Checkouts (Ready to Return)"), BorderLayout.WEST);
        lblActiveCount.setFont(UITheme.FONT_SMALL_BOLD);
        lblActiveCount.setForeground(UITheme.TEXT_SECONDARY);
        activeHeader.add(lblActiveCount, BorderLayout.EAST);

        activeTableModel = new DefaultTableModel(
                new String[]{
                        "Tx ID", "Book ID", "Book Title", "Member ID", "Member Name",
                        "Issue Date", "Due Date", "Overdue Days", "Accrued Fine", "Paid", "Status"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 7) ? Long.class : String.class;
            }
        };
        activeTable = new JTable(activeTableModel);
        UITheme.styleTable(activeTable);
        activeTable.getColumnModel().getColumn(10).setCellRenderer(new UITheme.StatusBadgeRenderer());
        activeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectFromActiveTable();
            }
        });
        activeCard.add(activeHeader, BorderLayout.NORTH);
        activeCard.add(UITheme.wrapTable(activeTable), BorderLayout.CENTER);

        // Completed return history table (bottom of split)
        JPanel returnedCard = UITheme.createCardPanel(12);
        JPanel returnedHeader = new JPanel(new BorderLayout());
        returnedHeader.setOpaque(false);
        returnedHeader.setBorder(new EmptyBorder(0, 0, 8, 0));
        returnedHeader.add(UITheme.createSectionTitle("Completed Return History"), BorderLayout.WEST);
        lblReturnedCount.setFont(UITheme.FONT_SMALL_BOLD);
        lblReturnedCount.setForeground(UITheme.TEXT_SECONDARY);
        returnedHeader.add(lblReturnedCount, BorderLayout.EAST);

        returnedTableModel = new DefaultTableModel(
                new String[]{
                        "Tx ID", "Book ID", "Book Title", "Member ID", "Member Name",
                        "Issue Date", "Due Date", "Return Date", "Overdue Days", "Assessed Fine", "Paid", "Status"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 8) ? Long.class : String.class;
            }
        };
        JTable returnedTable = new JTable(returnedTableModel);
        UITheme.styleTable(returnedTable);
        returnedTable.getColumnModel().getColumn(11).setCellRenderer(new UITheme.StatusBadgeRenderer());
        returnedCard.add(returnedHeader, BorderLayout.NORTH);
        returnedCard.add(UITheme.wrapTable(returnedTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, activeCard, returnedCard);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTables(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTables(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTables(); }
        });
        txtReturnDate.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updatePreview(); }
        });

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(returnCard, BorderLayout.NORTH);
        body.add(splitPane, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        refreshTables();
        updatePreview();
    }

    private void refreshTables() {
        LocalDate today = LocalDate.now();
        String query = txtSearch.getText();
        ArrayList<Transaction> activeList = manager.searchTransactions(query, true);
        ArrayList<Transaction> allMatches = manager.searchTransactions(query, false);

        activeTableModel.setRowCount(0);
        for (Transaction tx : activeList) {
            long overdueDays = manager.getOverdueDays(tx, today);
            double fine = manager.getEffectiveFine(tx, today);
            String status = tx.isCurrentlyOverdue(today) ? "Overdue" : "Checked Out";
            activeTableModel.addRow(new Object[]{
                    tx.getId(),
                    tx.getBookId(),
                    manager.resolveBookTitle(tx),
                    tx.getMemberId(),
                    manager.resolveMemberName(tx),
                    InputValidator.formatDate(tx.getCheckoutDate()),
                    InputValidator.formatDate(tx.getDueDate()),
                    overdueDays,
                    InputValidator.formatCurrency(fine),
                    InputValidator.formatCurrency(tx.getFinePaid()),
                    status
            });
        }
        lblActiveCount.setText(activeList.size() + " active checkout(s)");

        returnedTableModel.setRowCount(0);
        int returnedCount = 0;
        for (Transaction tx : allMatches) {
            if (!tx.isReturned()) {
                continue;
            }
            returnedCount++;
            long overdueDays = manager.getOverdueDays(tx, today);
            double fine = tx.getFineAmount();
            String status = tx.getBalanceDue(fine) > 0.001 ? "Returned - Unpaid" : "Returned";
            returnedTableModel.addRow(new Object[]{
                    tx.getId(),
                    tx.getBookId(),
                    manager.resolveBookTitle(tx),
                    tx.getMemberId(),
                    manager.resolveMemberName(tx),
                    InputValidator.formatDate(tx.getCheckoutDate()),
                    InputValidator.formatDate(tx.getDueDate()),
                    InputValidator.formatDate(tx.getReturnDate()),
                    overdueDays,
                    InputValidator.formatCurrency(fine),
                    InputValidator.formatCurrency(tx.getFinePaid()),
                    status
            });
        }
        lblReturnedCount.setText(returnedCount + " completed return(s)");
    }

    /**
     * Allows OverduePanel to jump directly to returning a specific transaction.
     */
    public void selectTransactionById(String txId) {
        txtSearch.setText(txId);
        refreshTables();
        for (int i = 0; i < activeTableModel.getRowCount(); i++) {
            if (activeTableModel.getValueAt(i, 0).toString().equalsIgnoreCase(txId)) {
                int viewRow = activeTable.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    activeTable.setRowSelectionInterval(viewRow, viewRow);
                    activeTable.scrollRectToVisible(activeTable.getCellRect(viewRow, 0, true));
                }
                break;
            }
        }
    }

    private void selectFromActiveTable() {
        int viewRow = activeTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = activeTable.convertRowIndexToModel(viewRow);
        String txId = activeTableModel.getValueAt(modelRow, 0).toString();
        try {
            Transaction tx = manager.getTransactionById(txId);
            selectedTxId = tx.getId();
            lblSelectedTx.setText(tx.getId() + " — " + manager.resolveBookTitle(tx)
                    + "  |  Borrower: " + manager.resolveMemberName(tx)
                    + "  |  Due: " + InputValidator.formatDate(tx.getDueDate()));
            btnReturn.setEnabled(!tx.isReturned());
            updatePreview();
        } catch (LibraryException ex) {
            UITheme.showError(this, "Error", ex.getMessage());
        }
    }

    private void updatePreview() {
        if (selectedTxId == null) {
            lblOverduePreview.setText("0 day(s)");
            lblFinePreview.setText("$0.00");
            lblAlreadyPaid.setText("$0.00");
            return;
        }
        try {
            Transaction tx = manager.getTransactionById(selectedTxId);
            LocalDate refDate = tx.isReturned()
                    ? tx.getReturnDate()
                    : InputValidator.parseDate(txtReturnDate.getText(), "Return date");
            long days = manager.getOverdueDays(tx, refDate);
            double fine = tx.isReturned() ? tx.getFineAmount() : manager.calculateFineForDays(days);
            lblOverduePreview.setText(days + " day(s)");
            lblFinePreview.setText(InputValidator.formatCurrency(fine));
            lblAlreadyPaid.setText(InputValidator.formatCurrency(tx.getFinePaid()));
        } catch (LibraryException ex) {
            lblOverduePreview.setText("Invalid date");
            lblFinePreview.setText("-");
        }
    }

    private void fillFullBalance() {
        if (selectedTxId == null) {
            UITheme.showWarning(this, "No Loan Selected", "Select an active transaction first.");
            return;
        }
        try {
            Transaction tx = manager.getTransactionById(selectedTxId);
            LocalDate returnDate = InputValidator.parseDate(txtReturnDate.getText(), "Return date");
            long days = manager.getOverdueDays(tx, returnDate);
            double fine = manager.calculateFineForDays(days);
            double balance = tx.getBalanceDue(fine);
            txtFinePayment.setText(String.format(java.util.Locale.ROOT, "%.2f", balance));
        } catch (LibraryException ex) {
            UITheme.showError(this, "Cannot Compute Balance", ex.getMessage());
        }
    }

    private void processReturn() {
        if (selectedTxId == null) {
            UITheme.showWarning(this, "No Loan Selected", "Select an active checkout from the table to return.");
            return;
        }
        try {
            LocalDate returnDate = InputValidator.parseDate(txtReturnDate.getText(), "Return date");
            double payment = InputValidator.parseNonNegativeDouble(txtFinePayment.getText(), "Fine payment");
            Transaction returned = manager.returnBook(selectedTxId, returnDate, payment);
            double balance = returned.getBalanceDue(returned.getFineAmount());

            clearSelection();
            onDataChanged.run();

            String msg = "Book returned successfully (Transaction " + returned.getId() + ").\n"
                    + "Available copies updated.\n"
                    + "Assessed Fine: " + InputValidator.formatCurrency(returned.getFineAmount()) + "\n"
                    + "Total Paid: " + InputValidator.formatCurrency(returned.getFinePaid()) + "\n"
                    + "Remaining Balance: " + InputValidator.formatCurrency(balance);
            UITheme.showSuccess(this, "Return Processed", msg);
        } catch (LibraryException ex) {
            UITheme.showError(this, "Return Failed", ex.getMessage());
        }
    }

    private void clearSelection() {
        selectedTxId = null;
        lblSelectedTx.setText("Select an active loan from the table below");
        txtReturnDate.setText(InputValidator.formatDate(LocalDate.now()));
        txtFinePayment.setText("0.00");
        btnReturn.setEnabled(true);
        activeTable.clearSelection();
        updatePreview();
    }
}
