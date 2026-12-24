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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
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
 * Book Checkout panel with live availability, member eligibility checks,
 * dynamic LocalDate due date calculation, and active checkout summary.
 */
public class CheckoutPanel extends JPanel implements RefreshablePanel {
    private final LibraryManager manager;
    private final Runnable onDataChanged;

    private final JComboBox<Book> cmbBook = new JComboBox<>();
    private final JComboBox<Member> cmbMember = new JComboBox<>();
    private final JTextField txtIssueDate = UITheme.createTextField(12);
    private final JSpinner spnLoanDays = new JSpinner(new SpinnerNumberModel(14, 1, 180, 1));

    private final JLabel lblBookInfo = new JLabel("Select a book to check availability");
    private final JLabel lblMemberInfo = new JLabel("Select a member to check borrowing eligibility");
    private final JLabel lblDueDatePreview = new JLabel("-");

    private final JTextField txtFilterActive = UITheme.createTextField(18);
    private final DefaultTableModel activeModel;
    private boolean updatingCombos = false;

    public CheckoutPanel(LibraryManager manager, Runnable onDataChanged) {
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
        JLabel title = new JLabel("Book Checkout");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Issue books to eligible members with automatic due date calculation");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(sub);
        header.add(heading, BorderLayout.WEST);

        // Form card
        JPanel formCard = UITheme.createCardPanel(16);
        JLabel formTitle = UITheme.createSectionTitle("Issue a Book");
        formTitle.setBorder(new EmptyBorder(0, 0, 12, 0));
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        UITheme.styleComboBox(cmbBook);
        UITheme.styleComboBox(cmbMember);
        spnLoanDays.setFont(UITheme.FONT_BODY);
        txtIssueDate.setText(InputValidator.formatDate(LocalDate.now()));

        lblBookInfo.setFont(UITheme.FONT_SMALL);
        lblBookInfo.setForeground(UITheme.TEXT_SECONDARY);
        lblMemberInfo.setFont(UITheme.FONT_SMALL);
        lblMemberInfo.setForeground(UITheme.TEXT_SECONDARY);
        lblDueDatePreview.setFont(UITheme.FONT_SECTION);
        lblDueDatePreview.setForeground(UITheme.PRIMARY);

        // Row 0: Book
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Select Book *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.55;
        grid.add(cmbBook, gbc);
        gbc.gridx = 2; gbc.weightx = 0.45;
        grid.add(lblBookInfo, gbc);

        // Row 1: Member
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Select Member *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.55;
        grid.add(cmbMember, gbc);
        gbc.gridx = 2; gbc.weightx = 0.45;
        grid.add(lblMemberInfo, gbc);

        // Row 2: Issue date & Loan days
        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dateRow.setOpaque(false);
        dateRow.add(txtIssueDate);
        dateRow.add(UITheme.createFieldLabel("Loan Days:"));
        dateRow.add(spnLoanDays);
        JButton btnUseDefaultDays = UITheme.createSecondaryButton("Use Member Default");
        btnUseDefaultDays.addActionListener(e -> applyMemberDefaultLoanDays());
        dateRow.add(btnUseDefaultDays);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        grid.add(UITheme.createFieldLabel("Issue Date (YYYY-MM-DD) *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.55;
        grid.add(dateRow, gbc);

        JPanel dueBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        dueBox.setOpaque(false);
        dueBox.add(UITheme.createFieldLabel("Calculated Due Date:"));
        dueBox.add(lblDueDatePreview);
        gbc.gridx = 2; gbc.weightx = 0.45;
        grid.add(dueBox, gbc);

        formCard.add(grid, BorderLayout.CENTER);

        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        formActions.setOpaque(false);
        formActions.setBorder(new EmptyBorder(12, 0, 0, 0));

        JButton btnIssue = UITheme.createPrimaryButton("Issue Book");
        JButton btnReset = UITheme.createSecondaryButton("Reset Form");
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");

        btnIssue.addActionListener(e -> issueBook());
        btnReset.addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> refreshData());

        formActions.add(btnIssue);
        formActions.add(btnReset);
        formActions.add(btnRefresh);
        formCard.add(formActions, BorderLayout.SOUTH);

        // Listeners for live preview
        cmbBook.addActionListener(e -> {
            if (!updatingCombos) {
                updateBookInfo();
            }
        });
        cmbMember.addActionListener(e -> {
            if (!updatingCombos) {
                applyMemberDefaultLoanDays();
                updateMemberInfo();
            }
        });
        spnLoanDays.addChangeListener(e -> updateDueDatePreview());
        txtIssueDate.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateDueDatePreview(); updateMemberInfo(); }
            @Override public void removeUpdate(DocumentEvent e) { updateDueDatePreview(); updateMemberInfo(); }
            @Override public void changedUpdate(DocumentEvent e) { updateDueDatePreview(); updateMemberInfo(); }
        });

        // Active checkouts table
        JPanel tableCard = UITheme.createCardPanel(12);
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.setBorder(new EmptyBorder(0, 0, 10, 0));
        tableHeader.add(UITheme.createSectionTitle("Currently Issued Books"), BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(UITheme.createFieldLabel("Filter:"));
        filterPanel.add(txtFilterActive);
        tableHeader.add(filterPanel, BorderLayout.EAST);

        activeModel = new DefaultTableModel(
                new String[]{"Tx ID", "Book ID", "Book Title", "Member ID", "Member Name", "Checkout", "Due Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable activeTable = new JTable(activeModel);
        UITheme.styleTable(activeTable);
        activeTable.getColumnModel().getColumn(7).setCellRenderer(new UITheme.StatusBadgeRenderer());

        txtFilterActive.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshActiveTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshActiveTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshActiveTable(); }
        });

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(UITheme.wrapTable(activeTable), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        Book prevBook = (Book) cmbBook.getSelectedItem();
        Member prevMember = (Member) cmbMember.getSelectedItem();
        String prevBookId = (prevBook != null) ? prevBook.getId() : null;
        String prevMemberId = (prevMember != null) ? prevMember.getId() : null;

        updatingCombos = true;
        try {
            cmbBook.removeAllItems();
            for (Book b : manager.getAllBooks()) {
                cmbBook.addItem(b);
                if (prevBookId != null && b.getId().equals(prevBookId)) {
                    cmbBook.setSelectedItem(b);
                }
            }
            cmbMember.removeAllItems();
            for (Member m : manager.getAllMembers()) {
                cmbMember.addItem(m);
                if (prevMemberId != null && m.getId().equals(prevMemberId)) {
                    cmbMember.setSelectedItem(m);
                }
            }
        } finally {
            updatingCombos = false;
        }

        updateBookInfo();
        updateMemberInfo();
        updateDueDatePreview();
        refreshActiveTable();
    }

    private void refreshActiveTable() {
        LocalDate today = LocalDate.now();
        ArrayList<Transaction> active = manager.searchTransactions(txtFilterActive.getText(), true);
        activeModel.setRowCount(0);
        for (Transaction tx : active) {
            String status = tx.isCurrentlyOverdue(today)
                    ? "Overdue (" + manager.getOverdueDays(tx, today) + "d)"
                    : "Checked Out";
            activeModel.addRow(new Object[]{
                    tx.getId(),
                    tx.getBookId(),
                    manager.resolveBookTitle(tx),
                    tx.getMemberId(),
                    manager.resolveMemberName(tx),
                    InputValidator.formatDate(tx.getCheckoutDate()),
                    InputValidator.formatDate(tx.getDueDate()),
                    status
            });
        }
    }

    private void applyMemberDefaultLoanDays() {
        Member m = (Member) cmbMember.getSelectedItem();
        if (m != null) {
            spnLoanDays.setValue(m.getLoanPeriodDays());
        }
        updateDueDatePreview();
    }

    private void updateBookInfo() {
        Book b = (Book) cmbBook.getSelectedItem();
        if (b == null) {
            lblBookInfo.setText("No books in inventory yet.");
            lblBookInfo.setForeground(UITheme.TEXT_SECONDARY);
            return;
        }
        String text = "Available: " + b.getAvailableCopies() + " / " + b.getTotalCopies()
                + "  |  ISBN: " + b.getIsbn();
        lblBookInfo.setText(text);
        lblBookInfo.setForeground(b.isAvailable() ? UITheme.SUCCESS : UITheme.DANGER);
    }

    private void updateMemberInfo() {
        Member m = (Member) cmbMember.getSelectedItem();
        if (m == null) {
            lblMemberInfo.setText("No members registered yet.");
            lblMemberInfo.setForeground(UITheme.TEXT_SECONDARY);
            return;
        }
        LocalDate refDate = parseIssueDateOrToday();
        int activeLoans = manager.countActiveLoansForMember(m.getId());
        int overdue = manager.countOverdueLoansForMember(m.getId(), refDate);
        String status = m.getStatusLabel(refDate);
        String info = status + "  |  Loans: " + activeLoans + "/" + m.getMaxBorrowLimit()
                + "  |  Overdue: " + overdue;
        lblMemberInfo.setText(info);
        if (!m.isEligibleToBorrow(refDate) || activeLoans >= m.getMaxBorrowLimit() || overdue > 0) {
            lblMemberInfo.setForeground(UITheme.DANGER);
        } else {
            lblMemberInfo.setForeground(UITheme.SUCCESS);
        }
    }

    private void updateDueDatePreview() {
        try {
            LocalDate issueDate = InputValidator.parseDate(txtIssueDate.getText(), "Issue date");
            int days = (Integer) spnLoanDays.getValue();
            LocalDate dueDate = issueDate.plusDays(days);
            lblDueDatePreview.setText(InputValidator.formatDate(dueDate) + " (" + days + " days)");
            lblDueDatePreview.setForeground(UITheme.PRIMARY);
        } catch (LibraryException ex) {
            lblDueDatePreview.setText("Invalid issue date");
            lblDueDatePreview.setForeground(UITheme.DANGER);
        }
    }

    private LocalDate parseIssueDateOrToday() {
        try {
            return InputValidator.parseDate(txtIssueDate.getText(), "Issue date");
        } catch (LibraryException ex) {
            return LocalDate.now();
        }
    }

    private void issueBook() {
        Book book = (Book) cmbBook.getSelectedItem();
        Member member = (Member) cmbMember.getSelectedItem();
        if (book == null) {
            UITheme.showWarning(this, "No Book Selected", "Please add and select a book first.");
            return;
        }
        if (member == null) {
            UITheme.showWarning(this, "No Member Selected", "Please register and select a member first.");
            return;
        }
        try {
            LocalDate issueDate = InputValidator.parseDate(txtIssueDate.getText(), "Issue date");
            int days = (Integer) spnLoanDays.getValue();
            Transaction tx = manager.checkoutBook(book.getId(), member.getId(), issueDate, days);
            onDataChanged.run();
            UITheme.showSuccess(this, "Book Issued",
                    "Transaction " + tx.getId() + " created.\n"
                            + "Book: " + book.getTitle() + "\n"
                            + "Member: " + member.getName() + "\n"
                            + "Due Date: " + InputValidator.formatDate(tx.getDueDate()));
        } catch (LibraryException ex) {
            UITheme.showError(this, "Checkout Failed", ex.getMessage());
        }
    }

    private void resetForm() {
        txtIssueDate.setText(InputValidator.formatDate(LocalDate.now()));
        txtFilterActive.setText("");
        if (cmbBook.getItemCount() > 0) {
            cmbBook.setSelectedIndex(0);
        }
        if (cmbMember.getItemCount() > 0) {
            cmbMember.setSelectedIndex(0);
            applyMemberDefaultLoanDays();
        } else {
            spnLoanDays.setValue(14);
        }
        updateDueDatePreview();
    }
}
