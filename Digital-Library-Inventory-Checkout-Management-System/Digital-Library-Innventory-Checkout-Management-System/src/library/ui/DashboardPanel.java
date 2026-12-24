package library.ui;

import library.model.LibraryStatistics;
import library.model.Transaction;
import library.service.LibraryManager;
import library.storage.SampleDataLoader;
import library.util.InputValidator;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

/**
 * Dashboard displaying all live library statistics, category breakdown, and recent activity.
 */
public class DashboardPanel extends JPanel implements RefreshablePanel {
    private final LibraryManager manager;
    private final Consumer<String> navigateTo;

    private final JLabel lblBookTitles = new JLabel("0");
    private final JLabel lblBookTitlesSub = new JLabel("0 total copies");
    private final JLabel lblAvailableCopies = new JLabel("0");
    private final JLabel lblAvailableSub = new JLabel("0 out of stock titles");
    private final JLabel lblBorrowedCopies = new JLabel("0");
    private final JLabel lblBorrowedSub = new JLabel("0 active checkouts");
    private final JLabel lblMembers = new JLabel("0");
    private final JLabel lblMembersSub = new JLabel("0 active / 0 expired");

    private final JLabel lblOverdue = new JLabel("0");
    private final JLabel lblOverdueSub = new JLabel("0 unpaid returned");
    private final JLabel lblReturned = new JLabel("0");
    private final JLabel lblReturnedSub = new JLabel("0 total transactions");
    private final JLabel lblOutstandingFines = new JLabel("$0.00");
    private final JLabel lblOutstandingSub = new JLabel("Rate: $1.00 / day");
    private final JLabel lblCollectedFines = new JLabel("$0.00");
    private final JLabel lblCollectedSub = new JLabel("$0.00 total assessed");

    private final JLabel lblEmptyNotice = new JLabel();
    private final DefaultTableModel categoryModel;
    private final DefaultTableModel recentTxModel;

    public DashboardPanel(LibraryManager manager, Consumer<String> navigateTo) {
        this.manager = manager;
        this.navigateTo = navigateTo;

        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        // Top toolbar with quick actions
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        JLabel title = new JLabel("Library Overview");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Real-time inventory, membership, checkout, and fine statistics");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnAddBook = UITheme.createPrimaryButton("+ Add Book");
        JButton btnRegisterMember = UITheme.createSuccessButton("+ Register Member");
        JButton btnCheckout = UITheme.createButton("Issue Book", UITheme.INFO, Color.WHITE);
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");

        btnAddBook.addActionListener(e -> navigateTo.accept(LibraryFrame.VIEW_BOOKS));
        btnRegisterMember.addActionListener(e -> navigateTo.accept(LibraryFrame.VIEW_MEMBERS));
        btnCheckout.addActionListener(e -> navigateTo.accept(LibraryFrame.VIEW_CHECKOUT));
        btnRefresh.addActionListener(e -> refreshData());

        actions.add(btnAddBook);
        actions.add(btnRegisterMember);
        actions.add(btnCheckout);
        actions.add(btnRefresh);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        // KPI Cards grid (2 rows x 4 cols)
        JPanel cardsGrid = new JPanel(new GridLayout(2, 4, 12, 12));
        cardsGrid.setOpaque(false);
        cardsGrid.add(UITheme.createStatCard("Book Titles", lblBookTitles, lblBookTitlesSub, UITheme.PRIMARY));
        cardsGrid.add(UITheme.createStatCard("Available Copies", lblAvailableCopies, lblAvailableSub, UITheme.SUCCESS));
        cardsGrid.add(UITheme.createStatCard("Borrowed Copies", lblBorrowedCopies, lblBorrowedSub, UITheme.INFO));
        cardsGrid.add(UITheme.createStatCard("Total Members", lblMembers, lblMembersSub, UITheme.PURPLE));
        cardsGrid.add(UITheme.createStatCard("Overdue Loans", lblOverdue, lblOverdueSub, UITheme.DANGER));
        cardsGrid.add(UITheme.createStatCard("Returned Books", lblReturned, lblReturnedSub, UITheme.SUCCESS));
        cardsGrid.add(UITheme.createStatCard("Outstanding Fines", lblOutstandingFines, lblOutstandingSub, UITheme.WARNING));
        cardsGrid.add(UITheme.createStatCard("Fines Collected", lblCollectedFines, lblCollectedSub, UITheme.PRIMARY));

        lblEmptyNotice.setFont(UITheme.FONT_BODY);
        lblEmptyNotice.setForeground(UITheme.INFO);
        lblEmptyNotice.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblEmptyNotice.setOpaque(true);
        lblEmptyNotice.setBackground(UITheme.INFO_BG);
        lblEmptyNotice.setVisible(false);

        JPanel upper = new JPanel(new BorderLayout(0, 12));
        upper.setOpaque(false);
        upper.add(cardsGrid, BorderLayout.CENTER);
        upper.add(lblEmptyNotice, BorderLayout.SOUTH);

        // Category breakdown table
        categoryModel = new DefaultTableModel(
                new String[]{"Category", "Titles", "Total Copies", "Available", "Borrowed"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex >= 1) ? Integer.class : String.class;
            }
        };
        JTable categoryTable = new JTable(categoryModel);
        UITheme.styleTable(categoryTable);
        JPanel categoryCard = UITheme.createCardPanel(12);
        JLabel catTitle = UITheme.createSectionTitle("Inventory by Category");
        catTitle.setBorder(new EmptyBorder(0, 0, 8, 0));
        categoryCard.add(catTitle, BorderLayout.NORTH);
        categoryCard.add(UITheme.wrapTable(categoryTable), BorderLayout.CENTER);

        // Recent transactions table
        recentTxModel = new DefaultTableModel(
                new String[]{"Tx ID", "Book", "Member", "Checkout", "Due Date", "Status", "Balance Due"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recentTable = new JTable(recentTxModel);
        UITheme.styleTable(recentTable);
        recentTable.getColumnModel().getColumn(5).setCellRenderer(new UITheme.StatusBadgeRenderer());
        JPanel recentCard = UITheme.createCardPanel(12);
        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        recentHeader.setBorder(new EmptyBorder(0, 0, 8, 0));
        recentHeader.add(UITheme.createSectionTitle("Recent Transactions"), BorderLayout.WEST);
        JButton btnViewOverdue = UITheme.createSecondaryButton("Manage Overdue");
        btnViewOverdue.addActionListener(e -> navigateTo.accept(LibraryFrame.VIEW_OVERDUE));
        recentHeader.add(btnViewOverdue, BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);
        recentCard.add(UITheme.wrapTable(recentTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, categoryCard, recentCard);
        splitPane.setResizeWeight(0.42);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(upper, BorderLayout.NORTH);
        center.add(splitPane, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        LocalDate today = LocalDate.now();
        LibraryStatistics stats = manager.getStatistics(today);

        lblBookTitles.setText(String.valueOf(stats.getTotalBookTitles()));
        lblBookTitlesSub.setText(stats.getTotalCopies() + " total copies in catalog");

        lblAvailableCopies.setText(String.valueOf(stats.getAvailableCopies()));
        lblAvailableSub.setText(stats.getOutOfStockTitles() + " out-of-stock title(s)");

        lblBorrowedCopies.setText(String.valueOf(stats.getBorrowedCopies()));
        lblBorrowedSub.setText(stats.getActiveCheckouts() + " active checkout(s)");

        lblMembers.setText(String.valueOf(stats.getTotalMembers()));
        lblMembersSub.setText(stats.getActiveMembers() + " active | "
                + stats.getExpiredMembers() + " expired | " + stats.getInactiveMembers() + " inactive");

        lblOverdue.setText(String.valueOf(stats.getOverdueCheckouts()));
        lblOverdueSub.setText(stats.getReturnedUnpaidCount() + " returned with unpaid fine");

        lblReturned.setText(String.valueOf(stats.getReturnedTransactions()));
        lblReturnedSub.setText(stats.getTotalTransactions() + " total transaction(s)");

        lblOutstandingFines.setText(InputValidator.formatCurrency(stats.getTotalOutstandingFines()));
        lblOutstandingSub.setText("Daily fine rate: " + InputValidator.formatCurrency(stats.getDailyFineRate()) + "/day");

        lblCollectedFines.setText(InputValidator.formatCurrency(stats.getTotalFinesCollected()));
        lblCollectedSub.setText(InputValidator.formatCurrency(stats.getTotalAssessedFines()) + " total assessed");

        boolean completelyEmpty = stats.getTotalBookTitles() == 0
                && stats.getTotalMembers() == 0
                && stats.getTotalTransactions() == 0;
        if (completelyEmpty) {
            lblEmptyNotice.setBackground(UITheme.INFO_BG);
            lblEmptyNotice.setForeground(UITheme.INFO);
            lblEmptyNotice.setText(
                    "Your library is currently empty. Add books, register members, or click 'Load Demo Data' in Reports & Storage to load sample records.");
            lblEmptyNotice.setVisible(true);
        } else if (manager.isSampleDataLoaded()) {
            lblEmptyNotice.setBackground(UITheme.WARNING_BG);
            lblEmptyNotice.setForeground(UITheme.WARNING);
            lblEmptyNotice.setText(
                    "DEMO DATA ACTIVE: " + SampleDataLoader.DEMO_TAG + " loaded from data/*.csv. You can freely add, update, checkout, return, or export records.");
            lblEmptyNotice.setVisible(true);
        } else {
            lblEmptyNotice.setVisible(false);
        }

        categoryModel.setRowCount(0);
        stats.getCategoryStats().values().forEach(cs ->
                categoryModel.addRow(new Object[]{
                        cs.getCategory(),
                        cs.getTitleCount(),
                        cs.getTotalCopies(),
                        cs.getAvailableCopies(),
                        cs.getBorrowedCopies()
                }));

        recentTxModel.setRowCount(0);
        List<Transaction> allTx = manager.getAllTransactions();
        int limit = Math.min(allTx.size(), 15);
        for (int i = 0; i < limit; i++) {
            Transaction tx = allTx.get(i);
            double fine = manager.getEffectiveFine(tx, today);
            double balance = tx.getBalanceDue(fine);
            String status = tx.isCurrentlyOverdue(today) ? "Overdue" : tx.getStatus().getDisplayName();
            recentTxModel.addRow(new Object[]{
                    tx.getId(),
                    manager.resolveBookTitle(tx),
                    manager.resolveMemberName(tx),
                    InputValidator.formatDate(tx.getCheckoutDate()),
                    InputValidator.formatDate(tx.getDueDate()),
                    status,
                    InputValidator.formatCurrency(balance)
            });
        }
    }
}
