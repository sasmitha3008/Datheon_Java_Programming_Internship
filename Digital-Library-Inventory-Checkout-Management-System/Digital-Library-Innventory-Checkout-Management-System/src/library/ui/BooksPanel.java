package library.ui;

import library.exception.LibraryException;
import library.model.Book;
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
 * Full Book Inventory CRUD + live search, category filter, and CSV export.
 */
public class BooksPanel extends JPanel implements RefreshablePanel {
    private final LibraryManager manager;
    private final Runnable onDataChanged;

    private final JTextField txtId = UITheme.createTextField(14);
    private final JTextField txtTitle = UITheme.createTextField(20);
    private final JTextField txtAuthor = UITheme.createTextField(20);
    private final JTextField txtIsbn = UITheme.createTextField(16);
    private final JTextField txtCategory = UITheme.createTextField(16);
    private final JTextField txtPublisher = UITheme.createTextField(16);
    private final JTextField txtYear = UITheme.createTextField(8);
    private final JTextField txtTotalCopies = UITheme.createTextField(8);
    private final JTextField txtShelf = UITheme.createTextField(12);

    private final JTextField txtSearch = UITheme.createTextField(20);
    private final JComboBox<String> cmbCategoryFilter = new JComboBox<>();
    private final JLabel lblResultCount = new JLabel("0 book(s)");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private String selectedBookId = null;

    public BooksPanel(LibraryManager manager, Runnable onDataChanged) {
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
        JLabel title = new JLabel("Book Inventory");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Add, view, update, delete, search, and export library books");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(sub);
        header.add(heading, BorderLayout.WEST);

        JButton btnExport = UITheme.createSecondaryButton("Export Books CSV");
        btnExport.addActionListener(e -> exportBooks());
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);
        headerActions.add(btnExport);
        header.add(headerActions, BorderLayout.EAST);

        // Form card
        JPanel formCard = UITheme.createCardPanel(14);
        JLabel formTitle = UITheme.createSectionTitle("Book Details (leave ID blank to auto-generate)");
        formTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addFormField(fields, gbc, 0, 0, "Book ID (optional)", txtId, 0.25);
        addFormField(fields, gbc, 2, 0, "Title *", txtTitle, 0.45);
        addFormField(fields, gbc, 4, 0, "Author *", txtAuthor, 0.30);

        addFormField(fields, gbc, 0, 1, "ISBN (10 or 13) *", txtIsbn, 0.25);
        addFormField(fields, gbc, 2, 1, "Category *", txtCategory, 0.45);
        addFormField(fields, gbc, 4, 1, "Publisher", txtPublisher, 0.30);

        addFormField(fields, gbc, 0, 2, "Publication Year *", txtYear, 0.25);
        addFormField(fields, gbc, 2, 2, "Total Copies *", txtTotalCopies, 0.45);
        addFormField(fields, gbc, 4, 2, "Shelf Location", txtShelf, 0.30);

        formCard.add(fields, BorderLayout.CENTER);

        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        formButtons.setOpaque(false);
        formButtons.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton btnAdd = UITheme.createPrimaryButton("Add Book");
        JButton btnUpdate = UITheme.createSuccessButton("Update Selected");
        JButton btnDelete = UITheme.createDangerButton("Delete Selected");
        JButton btnClear = UITheme.createSecondaryButton("Clear Form");

        btnAdd.addActionListener(e -> addBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnClear.addActionListener(e -> clearForm());

        formButtons.add(btnAdd);
        formButtons.add(btnUpdate);
        formButtons.add(btnDelete);
        formButtons.add(btnClear);
        formCard.add(formButtons, BorderLayout.SOUTH);

        // Search & table card
        JPanel tableCard = UITheme.createCardPanel(12);
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setOpaque(false);
        searchLeft.add(UITheme.createFieldLabel("Search:"));
        txtSearch.setToolTipText("Search by ID, title, author, ISBN, category, publisher, or shelf");
        searchLeft.add(txtSearch);
        searchLeft.add(UITheme.createFieldLabel("Category:"));
        UITheme.styleComboBox(cmbCategoryFilter);
        cmbCategoryFilter.addItem("All Categories");
        searchLeft.add(cmbCategoryFilter);
        JButton btnClearSearch = UITheme.createSecondaryButton("Reset Search");
        btnClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            cmbCategoryFilter.setSelectedIndex(0);
            refreshTable();
        });
        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> refreshData());
        searchLeft.add(btnClearSearch);
        searchLeft.add(btnRefresh);

        lblResultCount.setFont(UITheme.FONT_SMALL_BOLD);
        lblResultCount.setForeground(UITheme.TEXT_SECONDARY);
        searchBar.add(searchLeft, BorderLayout.WEST);
        searchBar.add(lblResultCount, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{
                        "ID", "Title", "Author", "ISBN", "Category", "Publisher",
                        "Year", "Total", "Available", "Borrowed", "Shelf", "Status"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex >= 6 && columnIndex <= 9) ? Integer.class : String.class;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(11).setCellRenderer(new UITheme.StatusBadgeRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(6).setPreferredWidth(55);
        table.getColumnModel().getColumn(7).setPreferredWidth(55);
        table.getColumnModel().getColumn(8).setPreferredWidth(65);
        table.getColumnModel().getColumn(9).setPreferredWidth(65);
        table.getColumnModel().getColumn(11).setPreferredWidth(115);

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
        cmbCategoryFilter.addActionListener(e -> refreshTable());

        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(UITheme.wrapTable(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private void addFormField(
            JPanel parent, GridBagConstraints gbc, int col, int row, String label, JTextField field, double weight) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        parent.add(UITheme.createFieldLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = weight;
        parent.add(field, gbc);
    }

    @Override
    public void refreshData() {
        String selectedCat = (String) cmbCategoryFilter.getSelectedItem();
        cmbCategoryFilter.removeAllItems();
        cmbCategoryFilter.addItem("All Categories");
        for (String cat : manager.getAllCategories()) {
            cmbCategoryFilter.addItem(cat);
        }
        if (selectedCat != null) {
            cmbCategoryFilter.setSelectedItem(selectedCat);
            if (cmbCategoryFilter.getSelectedIndex() < 0) {
                cmbCategoryFilter.setSelectedIndex(0);
            }
        }
        refreshTable();
    }

    private void refreshTable() {
        String query = txtSearch.getText();
        String category = (cmbCategoryFilter.getSelectedItem() == null)
                ? "All Categories"
                : cmbCategoryFilter.getSelectedItem().toString();
        ArrayList<Book> results = manager.searchBooks(query, category);

        tableModel.setRowCount(0);
        for (Book b : results) {
            tableModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                    b.getCategory(), b.getPublisher(), b.getPublicationYear(),
                    b.getTotalCopies(), b.getAvailableCopies(), b.getBorrowedCopies(),
                    b.getShelfLocation(), b.getAvailabilityStatus()
            });
        }
        lblResultCount.setText(results.size() + " book(s)");
    }

    private void populateFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String id = tableModel.getValueAt(modelRow, 0).toString();
        Book book = manager.findBookOrNull(id);
        if (book == null) {
            return;
        }
        selectedBookId = book.getId();
        txtId.setText(book.getId());
        txtId.setEditable(false);
        txtTitle.setText(book.getTitle());
        txtAuthor.setText(book.getAuthor());
        txtIsbn.setText(book.getIsbn());
        txtCategory.setText(book.getCategory());
        txtPublisher.setText(book.getPublisher());
        txtYear.setText(String.valueOf(book.getPublicationYear()));
        txtTotalCopies.setText(String.valueOf(book.getTotalCopies()));
        txtShelf.setText(book.getShelfLocation());
    }

    private void addBook() {
        try {
            String optionalId = txtId.isEditable() ? txtId.getText() : "";
            int maxYear = LocalDate.now().getYear() + 1;
            int year = InputValidator.parseIntInRange(txtYear.getText(), "Publication year", 1000, maxYear);
            int copies = InputValidator.parseIntInRange(txtTotalCopies.getText(), "Total copies", 1, 10000);

            Book created = manager.addBook(
                    optionalId,
                    txtTitle.getText(),
                    txtAuthor.getText(),
                    txtIsbn.getText(),
                    txtCategory.getText(),
                    txtPublisher.getText(),
                    year,
                    copies,
                    txtShelf.getText());
            clearForm();
            onDataChanged.run();
            UITheme.showSuccess(this, "Book Added",
                    "Added book '" + created.getTitle() + "' (ID: " + created.getId() + ").");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Cannot Add Book", ex.getMessage());
        }
    }

    private void updateBook() {
        if (selectedBookId == null) {
            UITheme.showWarning(this, "No Book Selected", "Select a book from the table first to update it.");
            return;
        }
        try {
            int maxYear = LocalDate.now().getYear() + 1;
            int year = InputValidator.parseIntInRange(txtYear.getText(), "Publication year", 1000, maxYear);
            int copies = InputValidator.parseIntInRange(txtTotalCopies.getText(), "Total copies", 1, 10000);

            Book updated = manager.updateBook(
                    selectedBookId,
                    txtTitle.getText(),
                    txtAuthor.getText(),
                    txtIsbn.getText(),
                    txtCategory.getText(),
                    txtPublisher.getText(),
                    year,
                    copies,
                    txtShelf.getText());
            clearForm();
            onDataChanged.run();
            UITheme.showSuccess(this, "Book Updated",
                    "Updated book '" + updated.getTitle() + "' (Available: "
                            + updated.getAvailableCopies() + "/" + updated.getTotalCopies() + ").");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Cannot Update Book", ex.getMessage());
        }
    }

    private void deleteBook() {
        if (selectedBookId == null) {
            UITheme.showWarning(this, "No Book Selected", "Select a book from the table first to delete it.");
            return;
        }
        Book book = manager.findBookOrNull(selectedBookId);
        String name = (book != null) ? book.getTitle() : selectedBookId;
        if (!UITheme.confirmAction(this, "Confirm Delete",
                "Delete book '" + name + "' (" + selectedBookId + ") permanently?\nThis cannot be undone.")) {
            return;
        }
        try {
            manager.deleteBook(selectedBookId);
            clearForm();
            onDataChanged.run();
            UITheme.showSuccess(this, "Book Deleted", "Deleted book '" + name + "'.");
        } catch (LibraryException ex) {
            UITheme.showError(this, "Cannot Delete Book", ex.getMessage());
        }
    }

    private void exportBooks() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Book Inventory CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("library_inventory_" + InputValidator.formatDate(LocalDate.now()) + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            manager.exportInventoryCsv(file.toPath());
            UITheme.showSuccess(this, "Export Complete", "Book inventory exported to:\n" + file.getAbsolutePath());
        } catch (LibraryException ex) {
            UITheme.showError(this, "Export Failed", ex.getMessage());
        }
    }

    private void clearForm() {
        selectedBookId = null;
        txtId.setText("");
        txtId.setEditable(true);
        txtTitle.setText("");
        txtAuthor.setText("");
        txtIsbn.setText("");
        txtCategory.setText("");
        txtPublisher.setText("");
        txtYear.setText("");
        txtTotalCopies.setText("");
        txtShelf.setText("");
        table.clearSelection();
    }
}
