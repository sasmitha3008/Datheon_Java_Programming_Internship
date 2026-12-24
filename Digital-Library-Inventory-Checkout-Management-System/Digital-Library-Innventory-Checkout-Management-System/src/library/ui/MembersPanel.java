package library.ui;

import library.exception.LibraryException;
import library.model.Member;
import library.model.MemberType;
import library.service.LibraryManager;
import library.util.InputValidator;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Full Member Management CRUD, renewal, live search, status filter, and CSV export.
 */
public class MembersPanel extends JPanel implements RefreshablePanel {
    private final LibraryManager manager;
    private final Runnable onDataChanged;

    private final JTextField txtId = UITheme.createTextField(14);
    private final JTextField txtName = UITheme.createTextField(20);
    private final JTextField txtEmail = UITheme.createTextField(20);
    private final JTextField txtPhone = UITheme.createTextField(16);
    private final JComboBox<MemberType> cmbType = new JComboBox<>(MemberType.values());
    private final JTextField txtExpiry = UITheme.createTextField(14);
    private final JCheckBox chkActive = new JCheckBox("Active membership", true);

    private final JTextField txtSearch = UITheme.createTextField(20);
    private final JComboBox<String> cmbStatusFilter = new JComboBox<>(
            new String[]{"All Members", "Active", "Expired", "Inactive"});
    private final JLabel lblResultCount = new JLabel("0 member(s)");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private String selectedMemberId = null;

    public MembersPanel(LibraryManager manager, Runnable onDataChanged) {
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
        JLabel title = new JLabel("Member Management");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Register, view, update, renew, delete, search, and export library members");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(sub);
        header.add(heading, BorderLayout.WEST);

        JButton btnExport = UITheme.createSecondaryButton("Export Members CSV");
        btnExport.addActionListener(e -> exportMembers());
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        headerActions.add(btnExport);
        header.add(headerActions, BorderLayout.EAST);

        // Form card
        JPanel formCard = UITheme.createCardPanel(14);
        JLabel formTitle = UITheme.createSectionTitle("Member Details (leave ID blank to auto-generate)");
        formTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        UITheme.styleComboBox(cmbType);
        chkActive.setFont(UITheme.FONT_BODY);
        chkActive.setOpaque(false);
        txtExpiry.setText(InputValidator.formatDate(LocalDate.now().plusYears(1)));

        addField(fields, gbc, 0, 0, "Member ID (optional)", txtId, 0.25);
        addField(fields, gbc, 2, 0, "Full Name *", txtName, 0.40);
        addField(fields, gbc, 4, 0, "Email *", txtEmail, 0.35);

        addField(fields, gbc, 0, 1, "Phone *", txtPhone, 0.25);
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        fields.add(UITheme.createFieldLabel("Membership Type *"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.40;
        fields.add(cmbType, gbc);
        addField(fields, gbc, 4, 1, "Expiry (YYYY-MM-DD) *", txtExpiry, 0.35);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.weightx = 1.0;
        fields.add(chkActive, gbc);

        formCard.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton btnRegister = UITheme.createPrimaryButton("Register Member");
        JButton btnUpdate = UITheme.createSuccessButton("Update Selected");
        JButton btnRenew = UITheme.createButton("Renew Membership", UITheme.INFO, java.awt.Color.WHITE);
        JButton btnDelete = UITheme.createDangerButton("Delete Selected");
        JButton btnClear = UITheme.createSecondaryButton("Clear Form");

        btnRegister.addActionListener(e -> registerMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnRenew.addActionListener(e -> renewMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnClear.addActionListener(e -> clearForm());

        buttons.add(btnRegister);
        buttons.add(btnUpdate);
        buttons.add(btnRenew);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        formCard.add(buttons, BorderLayout.SOUTH);

        // Search & Table card
        JPanel tableCard = UITheme.createCardPanel(12);
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setOpaque(false);
        searchLeft.add(UITheme.createFieldLabel("Search:"));
        txtSearch.setToolTipText("Search by ID, name, email, phone, or membership type");
        searchLeft.add(txtSearch);
        searchLeft.add(UITheme.createFieldLabel("Status:"));
        UITheme.styleComboBox(cmbStatusFilter);
        searchLeft.add(cmbStatusFilter);
        JButton btnReset = UITheme.createSecondaryButton("Reset Search");
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatusFilter.setSelectedIndex(0);
            refreshTable();
        });
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> refreshData());
        searchLeft.add(btnReset);
        searchLeft.add(btnRefresh);

        lblResultCount.setFont(UITheme.FONT_SMALL_BOLD);
        lblResultCount.setForeground(UITheme.TEXT_SECONDARY);
        searchBar.add(searchLeft, BorderLayout.WEST);
        searchBar.add(lblResultCount, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{
                        "ID", "Name", "Email", "Phone", "Type",
                        "Limit", "Loan Days", "Active Loans", "Expiry", "Registered", "Status"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex >= 5 && columnIndex <= 7) ? Integer.class : String.class;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(10).setCellRenderer(new UITheme.StatusBadgeRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(175);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(50);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(10).setPreferredWidth(90);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        cmbStatusFilter.addActionListener(e -> refreshTable());

        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(UITheme.wrapTable(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private void addField(
            JPanel parent, GridBagConstraints gbc, int col, int row, String label, JTextField field, double weight) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        parent.add(UITheme.createFieldLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = weight;
        parent.add(field, gbc);
    }

    @Override
    public void refreshData() {
        refreshTable();
    }

    private void refreshTable() {
        String query = txtSearch.getText();
        String status = (cmbStatusFilter.getSelectedItem() == null)
                ? "All Members"
                : cmbStatusFilter.getSelectedItem().toString();
        LocalDate today = LocalDate.now();
        ArrayList<Member> results = manager.searchMembers(query, status);

        tableModel.setRowCount(0);
        for (Member m : results) {
            tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getName(),
                    m.getEmail(),
                    m.getPhone(),
                    m.getMemberType().getDisplayName(),
                    m.getMaxBorrowLimit(),
                    m.getLoanPeriodDays(),
                    manager.countActiveLoansForMember(m.getId()),
                    InputValidator.formatDate(m.getMembershipExpiry()),
                    InputValidator.formatDate(m.getCreatedDate()),
                    m.getStatusLabel(today)
            });
        }
        lblResultCount.setText(results.size() + " member(s)");
    }

    private void populateFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String id = tableModel.getValueAt(modelRow, 0).toString();
        Member m = manager.findMemberOrNull(id);
        if (m == null) {
            return;
        }
        selectedMemberId = m.getId();
        txtId.setText(m.getId());
        txtId.setEditable(false);
        txtName.setText(m.getName());
        txtEmail.setText(m.getEmail());
        txtPhone.setText(m.getPhone());
        cmbType.setSelectedItem(m.getMemberType());
        txtExpiry.setText(InputValidator.formatDate(m.getMembershipExpiry()));
        chkActive.setSelected(m.isActive());
    }

    private void registerMember() {
        try {
            String optionalId = txtId.isEditable() ? txtId.getText() : "";
            LocalDate expiry = InputValidator.parseDate(txtExpiry.getText(), "Membership expiry date");
            MemberType type = (MemberType) cmbType.getSelectedItem();

            Member created = manager.registerMember(
                    optionalId,
                    txtName.getText(),
                    txtEmail.getText(),
                    txtPhone.getText(),
                    type,
                    expiry,
                    chkActive.isSelected());
            clearForm();
            onDataChanged.run();
            UITheme.showSuccess(this, "Member Registered",
                    "Registered member '" + created.getName() + "' (ID: " + created.getId() + ").");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Cannot Register Member", ex.getMessage());
        }
    }

    private void updateMember() {
        if (selectedMemberId == null) {
            UITheme.showWarning(this, "No Member Selected", "Select a member from the table first to update.");
            return;
        }
        try {
            LocalDate expiry = InputValidator.parseDate(txtExpiry.getText(), "Membership expiry date");
            MemberType type = (MemberType) cmbType.getSelectedItem();

            Member updated = manager.updateMember(
                    selectedMemberId,
                    txtName.getText(),
                    txtEmail.getText(),
                    txtPhone.getText(),
                    type,
                    expiry,
                    chkActive.isSelected());
            clearForm();
            onDataChanged.run();
            UITheme.showSuccess(this, "Member Updated", "Updated member '" + updated.getName() + "'.");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Cannot Update Member", ex.getMessage());
        }
    }

    private void renewMember() {
        if (selectedMemberId == null) {
            UITheme.showWarning(this, "No Member Selected", "Select a member from the table first to renew.");
            return;
        }
        String input = JOptionPane.showInputDialog(
                this,
                "Enter renewal duration in months (1–60):",
                "Renew Membership - " + selectedMemberId,
                JOptionPane.QUESTION_MESSAGE);
        if (input == null) {
            return;
        }
        try {
            int months = InputValidator.parseIntInRange(input, "Renewal months", 1, 60);
            Member renewed = manager.renewMembership(selectedMemberId, months);
            clearForm();
            onDataChanged.run();
            UITheme.showSuccess(this, "Membership Renewed",
                    renewed.getName() + "'s membership is now active until "
                            + InputValidator.formatDate(renewed.getMembershipExpiry()) + ".");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Renewal Failed", ex.getMessage());
        }
    }

    private void deleteMember() {
        if (selectedMemberId == null) {
            UITheme.showWarning(this, "No Member Selected", "Select a member from the table first to delete.");
            return;
        }
        Member m = manager.findMemberOrNull(selectedMemberId);
        String name = (m != null) ? m.getName() : selectedMemberId;
        if (!UITheme.confirmAction(this, "Confirm Delete",
                "Delete member '" + name + "' (" + selectedMemberId + ") permanently?\nThis cannot be undone.")) {
            return;
        }
        try {
            manager.deleteMember(selectedMemberId);
            clearForm();
            onDataChanged.run();
            UITheme.showSuccess(this, "Member Deleted", "Deleted member '" + name + "'.");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Cannot Delete Member", ex.getMessage());
        }
    }

    private void exportMembers() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Members CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("library_members_" + InputValidator.formatDate(LocalDate.now()) + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            manager.exportMembersCsv(file.toPath());
            UITheme.showSuccess(this, "Export Complete", "Members list exported to:\n" + file.getAbsolutePath());
        } catch (LibraryException ex) {
            UITheme.showError(this, "Export Failed", ex.getMessage());
        }
    }

    private void clearForm() {
        selectedMemberId = null;
        txtId.setText("");
        txtId.setEditable(true);
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        cmbType.setSelectedIndex(0);
        txtExpiry.setText(InputValidator.formatDate(LocalDate.now().plusYears(1)));
        chkActive.setSelected(true);
        table.clearSelection();
    }
}
