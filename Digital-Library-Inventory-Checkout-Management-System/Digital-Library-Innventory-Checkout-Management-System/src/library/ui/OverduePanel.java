package library.ui;

import library.exception.LibraryException;
import library.model.Transaction;
import library.service.LibraryManager;
import library.util.InputValidator;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Overdue Management panel: tracks overdue days, calculates fines, updates daily fine rate,
 * records fine payments, exports overdue CSV, and links directly to Return Books.
 */
public class OverduePanel extends JPanel implements RefreshablePanel {
    private final LibraryManager manager;
    private final Runnable onDataChanged;
    private final Consumer<String> jumpToReturn;

    private final JLabel lblOverdueCount = new JLabel("0");
    private final JLabel lblOverdueCountSub = new JLabel("0 returned unpaid");
    private final JLabel lblTotalFines = new JLabel("$0.00");
    private final JLabel lblTotalFinesSub = new JLabel("Accrued on listed records");
    private final JLabel lblBalanceDue = new JLabel("$0.00");
    private final JLabel lblBalanceDueSub = new JLabel("Remaining to collect");
    private final JLabel lblCurrentRate = new JLabel("$1.00");
    private final JLabel lblCurrentRateSub = new JLabel("Per overdue day");

    private final JTextField txtFineRate = UITheme.createTextField(8);
    private final JComboBox<String> cmbMode = new JComboBox<>(
            new String[]{"All Requiring Action", "Overdue Active", "Unpaid Returned", "All with Fines"});

    private final DefaultTableModel tableModel;
    private final JTable table;

    public OverduePanel(LibraryManager manager, Runnable onDataChanged, Consumer<String> jumpToReturn) {
        this.manager = manager;
        this.onDataChanged = onDataChanged;
        this.jumpToReturn = jumpToReturn;

        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        JLabel title = new JLabel("Overdue & Fines Management");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Monitor overdue loans, calculate fines from LocalDate, record payments, and configure rates");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(sub);
        header.add(heading, BorderLayout.WEST);

        JButton btnExport = UITheme.createSecondaryButton("Export Overdue CSV");
        btnExport.addActionListener(e -> exportOverdue());
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        headerActions.add(btnExport);
        header.add(headerActions, BorderLayout.EAST);

        // Summary KPI row
        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setOpaque(false);
        kpis.add(UITheme.createStatCard("Overdue Active", lblOverdueCount, lblOverdueCountSub, UITheme.DANGER));
        kpis.add(UITheme.createStatCard("Total Assessed", lblTotalFines, lblTotalFinesSub, UITheme.WARNING));
        kpis.add(UITheme.createStatCard("Unpaid Balance", lblBalanceDue, lblBalanceDueSub, UITheme.DANGER));
        kpis.add(UITheme.createStatCard("Daily Fine Rate", lblCurrentRate, lblCurrentRateSub, UITheme.PRIMARY));

        // Controls card
        JPanel controlCard = UITheme.createCardPanel(12);
        JPanel controls = new JPanel(new BorderLayout(10, 0));
        controls.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(UITheme.createFieldLabel("Filter:"));
        UITheme.styleComboBox(cmbMode);
        cmbMode.addActionListener(e -> refreshTable());
        left.add(cmbMode);

        JButton btnPay = UITheme.createSuccessButton("Record Fine Payment");
        JButton btnGoReturn = UITheme.createPrimaryButton("Return Selected Book");
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");

        btnPay.addActionListener(e -> recordPayment());
        btnGoReturn.addActionListener(e -> goToReturnSelected());
        btnRefresh.addActionListener(e -> refreshData());

        left.add(btnPay);
        left.add(btnGoReturn);
        left.add(btnRefresh);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(UITheme.createFieldLabel("Daily Rate ($):"));
        txtFineRate.setText(String.format(java.util.Locale.ROOT, "%.2f", manager.getDailyFineRate()));
        right.add(txtFineRate);
        JButton btnUpdateRate = UITheme.createSecondaryButton("Update Rate");
        btnUpdateRate.addActionListener(e -> updateFineRate());
        right.add(btnUpdateRate);

        controls.add(left, BorderLayout.WEST);
        controls.add(right, BorderLayout.EAST);
        controlCard.add(controls, BorderLayout.CENTER);

        // Table card
        JPanel tableCard = UITheme.createCardPanel(12);
        tableModel = new DefaultTableModel(
                new String[]{
                        "Tx ID", "Book", "Member", "Contact",
                        "Due Date", "Return Date", "Days Overdue", "Total Fine", "Paid", "Balance Due", "Status"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 6) ? Long.class : String.class;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(10).setCellRenderer(new UITheme.StatusBadgeRenderer());
        tableCard.add(UITheme.wrapTable(table), BorderLayout.CENTER);

        JPanel upper = new JPanel(new BorderLayout(0, 12));
        upper.setOpaque(false);
        upper.add(kpis, BorderLayout.NORTH);
        upper.add(controlCard, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(upper, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        txtFineRate.setText(String.format(java.util.Locale.ROOT, "%.2f", manager.getDailyFineRate()));
        refreshTable();
    }

    private void refreshTable() {
        LocalDate today = LocalDate.now();
        String mode = (cmbMode.getSelectedItem() == null) ? "All Requiring Action" : cmbMode.getSelectedItem().toString();
        ArrayList<Transaction> records = manager.getOverdueAndUnpaidTransactions(today, mode);

        int activeOverdue = 0;
        int unpaidReturned = 0;
        double sumFine = 0.0;
        double sumBalance = 0.0;

        for (Transaction tx : manager.getAllTransactions()) {
            double eff = manager.getEffectiveFine(tx, today);
            double bal = tx.getBalanceDue(eff);
            if (tx.isCurrentlyOverdue(today)) {
                activeOverdue++;
            } else if (tx.isReturned() && bal > 0.001) {
                unpaidReturned++;
            }
        }

        tableModel.setRowCount(0);
        for (Transaction tx : records) {
            long days = manager.getOverdueDays(tx, today);
            double fine = manager.getEffectiveFine(tx, today);
            double bal = tx.getBalanceDue(fine);
            sumFine += fine;
            sumBalance += bal;

            String status;
            if (tx.isReturned()) {
                status = bal > 0.001 ? "Returned - Unpaid" : "Paid";
            } else {
                status = "Overdue";
            }

            tableModel.addRow(new Object[]{
                    tx.getId(),
                    manager.resolveBookTitle(tx),
                    manager.resolveMemberName(tx),
                    manager.resolveMemberContact(tx),
                    InputValidator.formatDate(tx.getDueDate()),
                    InputValidator.formatDate(tx.getReturnDate()),
                    days,
                    InputValidator.formatCurrency(fine),
                    InputValidator.formatCurrency(tx.getFinePaid()),
                    InputValidator.formatCurrency(bal),
                    status
            });
        }

        lblOverdueCount.setText(String.valueOf(activeOverdue));
        lblOverdueCountSub.setText(unpaidReturned + " returned with unpaid fine");
        lblTotalFines.setText(InputValidator.formatCurrency(sumFine));
        lblTotalFinesSub.setText(records.size() + " record(s) in current view");
        lblBalanceDue.setText(InputValidator.formatCurrency(sumBalance));
        lblBalanceDueSub.setText("Remaining in current view");
        lblCurrentRate.setText(InputValidator.formatCurrency(manager.getDailyFineRate()));
    }

    private void updateFineRate() {
        try {
            double newRate = InputValidator.parseNonNegativeDouble(txtFineRate.getText(), "Daily fine rate");
            manager.updateDailyFineRate(newRate);
            onDataChanged.run();
            UITheme.showSuccess(this, "Rate Updated",
                    "Daily overdue fine rate updated to " + InputValidator.formatCurrency(newRate) + " per day.");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Invalid Rate", ex.getMessage());
        }
    }

    private void recordPayment() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            UITheme.showWarning(this, "No Record Selected", "Select an overdue or unpaid transaction first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String txId = tableModel.getValueAt(modelRow, 0).toString();
        try {
            Transaction tx = manager.getTransactionById(txId);
            LocalDate today = LocalDate.now();
            double effectiveFine = manager.getEffectiveFine(tx, today);
            double balance = tx.getBalanceDue(effectiveFine);
            if (balance <= 0.001) {
                UITheme.showWarning(this, "Already Paid", "Transaction " + txId + " has no remaining balance due.");
                return;
            }
            String input = JOptionPane.showInputDialog(
                    this,
                    "Balance due for " + txId + ": " + InputValidator.formatCurrency(balance)
                            + "\nEnter payment amount ($):",
                    String.format(java.util.Locale.ROOT, "%.2f", balance));
            if (input == null) {
                return;
            }
            double amount = InputValidator.parsePositiveDouble(input, "Payment amount");
            Transaction updated = manager.recordFinePayment(txId, amount, today);
            onDataChanged.run();
            double newBalance = updated.getBalanceDue(manager.getEffectiveFine(updated, today));
            UITheme.showSuccess(this, "Payment Recorded",
                    "Recorded payment of " + InputValidator.formatCurrency(amount) + " for " + txId + ".\n"
                            + "Remaining Balance: " + InputValidator.formatCurrency(newBalance));
        } catch (LibraryException ex) {
            UITheme.showError(this, "Payment Failed", ex.getMessage());
        }
    }

    private void goToReturnSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            UITheme.showWarning(this, "No Record Selected", "Select an overdue active loan to return it.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String txId = tableModel.getValueAt(modelRow, 0).toString();
        try {
            Transaction tx = manager.getTransactionById(txId);
            if (tx.isReturned()) {
                UITheme.showWarning(this, "Already Returned",
                        "Transaction " + txId + " is already returned. Use 'Record Fine Payment' to settle unpaid fines.");
                return;
            }
            jumpToReturn.accept(txId);
        } catch (LibraryException ex) {
            UITheme.showError(this, "Error", ex.getMessage());
        }
    }

    private void exportOverdue() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Overdue & Unpaid Fines CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("library_overdue_" + InputValidator.formatDate(LocalDate.now()) + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            manager.exportOverdueCsv(file.toPath(), LocalDate.now());
            UITheme.showSuccess(this, "Export Complete", "Overdue report exported to:\n" + file.getAbsolutePath());
        } catch (LibraryException ex) {
            UITheme.showError(this, "Export Failed", ex.getMessage());
        }
    }
}
