package library.storage;

import library.exception.StorageException;
import library.model.Book;
import library.model.Member;
import library.model.MemberType;
import library.model.Transaction;
import library.model.TransactionStatus;
import library.util.InputValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * CSV-based permanent storage manager. Uses HashMap for indexed entities,
 * ArrayList for sorted serialization, and LocalDate for date persistence.
 * Never inserts dummy data: new files are initialized with headers only.
 */
public class CsvStorageManager implements DataStorage {
    public static final String BOOKS_FILE = "books.csv";
    public static final String MEMBERS_FILE = "members.csv";
    public static final String TRANSACTIONS_FILE = "transactions.csv";
    public static final String SETTINGS_FILE = "settings.csv";

    private static final String[] BOOKS_HEADER = {
            "id", "title", "author", "isbn", "category", "publisher",
            "publicationYear", "totalCopies", "availableCopies", "shelfLocation", "createdDate"
    };

    private static final String[] MEMBERS_HEADER = {
            "id", "name", "email", "phone", "memberType", "membershipExpiry", "active", "createdDate"
    };

    private static final String[] TRANSACTIONS_HEADER = {
            "id", "bookId", "memberId", "bookTitleSnapshot", "memberNameSnapshot",
            "checkoutDate", "dueDate", "returnDate", "status", "fineAmount", "finePaid"
    };

    private static final String[] SETTINGS_HEADER = {"key", "value"};
    private static final String KEY_DAILY_FINE_RATE = "dailyFineRate";
    private static final String KEY_SAMPLE_DATA_LOADED = "sampleDataLoaded";

    private final Path dataDirectory;
    private final Path booksPath;
    private final Path membersPath;
    private final Path transactionsPath;
    private final Path settingsPath;

    public CsvStorageManager(Path dataDirectory) {
        this.dataDirectory = dataDirectory.toAbsolutePath().normalize();
        this.booksPath = this.dataDirectory.resolve(BOOKS_FILE);
        this.membersPath = this.dataDirectory.resolve(MEMBERS_FILE);
        this.transactionsPath = this.dataDirectory.resolve(TRANSACTIONS_FILE);
        this.settingsPath = this.dataDirectory.resolve(SETTINGS_FILE);
    }

    @Override
    public Path getDataDirectory() {
        return dataDirectory;
    }

    public Path getBooksPath() {
        return booksPath;
    }

    public Path getMembersPath() {
        return membersPath;
    }

    public Path getTransactionsPath() {
        return transactionsPath;
    }

    public Path getSettingsPath() {
        return settingsPath;
    }

    @Override
    public void initializeStorage() throws StorageException {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException ex) {
            throw new StorageException("Could not create data directory: " + dataDirectory, ex);
        }
        ensureFileWithHeader(booksPath, BOOKS_HEADER);
        ensureFileWithHeader(membersPath, MEMBERS_HEADER);
        ensureFileWithHeader(transactionsPath, TRANSACTIONS_HEADER);
        ensureFileWithHeader(settingsPath, SETTINGS_HEADER);
    }

    private void ensureFileWithHeader(Path path, String[] header) throws StorageException {
        if (!Files.exists(path)) {
            List<String> lines = new ArrayList<>();
            lines.add(CsvHelper.toCsvLine(header));
            CsvHelper.writeAllLinesAtomic(path, lines);
        }
    }

    @Override
    public HashMap<String, Book> loadBooks() throws StorageException {
        ensureFileWithHeader(booksPath, BOOKS_HEADER);
        String content = CsvHelper.readFileUtf8(booksPath);
        List<List<String>> rows = CsvHelper.parseDocument(content);
        HashMap<String, Book> books = new HashMap<>();

        for (int i = 1; i < rows.size(); i++) {
            List<String> cols = rows.get(i);
            if (cols.size() < BOOKS_HEADER.length) {
                throw new StorageException(
                        "Invalid book record at row " + (i + 1) + " in " + BOOKS_FILE
                                + " (expected " + BOOKS_HEADER.length + " columns, found " + cols.size() + ").");
            }
            try {
                String id = cols.get(0).trim();
                String title = cols.get(1);
                String author = cols.get(2);
                String isbn = cols.get(3);
                String category = cols.get(4);
                String publisher = cols.get(5);
                int publicationYear = Integer.parseInt(cols.get(6).trim());
                int totalCopies = Integer.parseInt(cols.get(7).trim());
                int availableCopies = Integer.parseInt(cols.get(8).trim());
                String shelfLocation = cols.get(9);
                LocalDate createdDate = cols.get(10).trim().isEmpty()
                        ? LocalDate.now()
                        : LocalDate.parse(cols.get(10).trim(), InputValidator.DATE_FORMATTER);

                Book book = new Book(
                        id, title, author, isbn, category, publisher,
                        publicationYear, totalCopies, availableCopies, shelfLocation, createdDate);
                if (books.containsKey(id.toUpperCase())) {
                    throw new StorageException("Duplicate book ID found in CSV: " + id);
                }
                books.put(id.toUpperCase(), book);
            } catch (StorageException ex) {
                throw ex;
            } catch (RuntimeException ex) {
                throw new StorageException(
                        "Corrupted book data at row " + (i + 1) + " in " + BOOKS_FILE + ": " + ex.getMessage(), ex);
            }
        }
        return books;
    }

    @Override
    public void saveBooks(HashMap<String, Book> books) throws StorageException {
        List<Book> sorted = new ArrayList<>(books.values());
        sorted.sort(Comparator.comparing(Book::getId, String.CASE_INSENSITIVE_ORDER));

        List<String> lines = new ArrayList<>();
        lines.add(CsvHelper.toCsvLine(BOOKS_HEADER));
        for (Book b : sorted) {
            lines.add(CsvHelper.toCsvLine(
                    b.getId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getIsbn(),
                    b.getCategory(),
                    b.getPublisher(),
                    String.valueOf(b.getPublicationYear()),
                    String.valueOf(b.getTotalCopies()),
                    String.valueOf(b.getAvailableCopies()),
                    b.getShelfLocation(),
                    InputValidator.formatDate(b.getCreatedDate())));
        }
        CsvHelper.writeAllLinesAtomic(booksPath, lines);
    }

    @Override
    public HashMap<String, Member> loadMembers() throws StorageException {
        ensureFileWithHeader(membersPath, MEMBERS_HEADER);
        String content = CsvHelper.readFileUtf8(membersPath);
        List<List<String>> rows = CsvHelper.parseDocument(content);
        HashMap<String, Member> members = new HashMap<>();

        for (int i = 1; i < rows.size(); i++) {
            List<String> cols = rows.get(i);
            if (cols.size() < MEMBERS_HEADER.length) {
                throw new StorageException(
                        "Invalid member record at row " + (i + 1) + " in " + MEMBERS_FILE
                                + " (expected " + MEMBERS_HEADER.length + " columns, found " + cols.size() + ").");
            }
            try {
                String id = cols.get(0).trim();
                String name = cols.get(1);
                String email = cols.get(2);
                String phone = cols.get(3);
                MemberType type = MemberType.fromString(cols.get(4));
                LocalDate expiry = LocalDate.parse(cols.get(5).trim(), InputValidator.DATE_FORMATTER);
                boolean active = Boolean.parseBoolean(cols.get(6).trim());
                LocalDate createdDate = cols.get(7).trim().isEmpty()
                        ? LocalDate.now()
                        : LocalDate.parse(cols.get(7).trim(), InputValidator.DATE_FORMATTER);

                Member member = new Member(id, name, email, phone, type, expiry, active, createdDate);
                if (members.containsKey(id.toUpperCase())) {
                    throw new StorageException("Duplicate member ID found in CSV: " + id);
                }
                members.put(id.toUpperCase(), member);
            } catch (StorageException ex) {
                throw ex;
            } catch (RuntimeException ex) {
                throw new StorageException(
                        "Corrupted member data at row " + (i + 1) + " in " + MEMBERS_FILE + ": " + ex.getMessage(), ex);
            }
        }
        return members;
    }

    @Override
    public void saveMembers(HashMap<String, Member> members) throws StorageException {
        List<Member> sorted = new ArrayList<>(members.values());
        sorted.sort(Comparator.comparing(Member::getId, String.CASE_INSENSITIVE_ORDER));

        List<String> lines = new ArrayList<>();
        lines.add(CsvHelper.toCsvLine(MEMBERS_HEADER));
        for (Member m : sorted) {
            lines.add(CsvHelper.toCsvLine(
                    m.getId(),
                    m.getName(),
                    m.getEmail(),
                    m.getPhone(),
                    m.getMemberType().name(),
                    InputValidator.formatDate(m.getMembershipExpiry()),
                    String.valueOf(m.isActive()),
                    InputValidator.formatDate(m.getCreatedDate())));
        }
        CsvHelper.writeAllLinesAtomic(membersPath, lines);
    }

    @Override
    public HashMap<String, Transaction> loadTransactions() throws StorageException {
        ensureFileWithHeader(transactionsPath, TRANSACTIONS_HEADER);
        String content = CsvHelper.readFileUtf8(transactionsPath);
        List<List<String>> rows = CsvHelper.parseDocument(content);
        HashMap<String, Transaction> transactions = new HashMap<>();

        for (int i = 1; i < rows.size(); i++) {
            List<String> cols = rows.get(i);
            if (cols.size() < TRANSACTIONS_HEADER.length) {
                throw new StorageException(
                        "Invalid transaction record at row " + (i + 1) + " in " + TRANSACTIONS_FILE
                                + " (expected " + TRANSACTIONS_HEADER.length + " columns, found " + cols.size() + ").");
            }
            try {
                String id = cols.get(0).trim();
                String bookId = cols.get(1).trim();
                String memberId = cols.get(2).trim();
                String bookTitleSnapshot = cols.get(3);
                String memberNameSnapshot = cols.get(4);
                LocalDate checkoutDate = LocalDate.parse(cols.get(5).trim(), InputValidator.DATE_FORMATTER);
                LocalDate dueDate = LocalDate.parse(cols.get(6).trim(), InputValidator.DATE_FORMATTER);
                String returnDateRaw = cols.get(7).trim();
                LocalDate returnDate = returnDateRaw.isEmpty()
                        ? null
                        : LocalDate.parse(returnDateRaw, InputValidator.DATE_FORMATTER);
                TransactionStatus status = TransactionStatus.fromString(cols.get(8));
                double fineAmount = Double.parseDouble(cols.get(9).trim());
                double finePaid = Double.parseDouble(cols.get(10).trim());

                Transaction tx = new Transaction(
                        id, bookId, memberId, bookTitleSnapshot, memberNameSnapshot,
                        checkoutDate, dueDate, returnDate, status, fineAmount, finePaid);
                if (transactions.containsKey(id.toUpperCase())) {
                    throw new StorageException("Duplicate transaction ID found in CSV: " + id);
                }
                transactions.put(id.toUpperCase(), tx);
            } catch (StorageException ex) {
                throw ex;
            } catch (RuntimeException ex) {
                throw new StorageException(
                        "Corrupted transaction data at row " + (i + 1) + " in " + TRANSACTIONS_FILE
                                + ": " + ex.getMessage(), ex);
            }
        }
        return transactions;
    }

    @Override
    public void saveTransactions(HashMap<String, Transaction> transactions) throws StorageException {
        List<Transaction> sorted = new ArrayList<>(transactions.values());
        sorted.sort(Comparator.comparing(Transaction::getId, String.CASE_INSENSITIVE_ORDER));

        List<String> lines = new ArrayList<>();
        lines.add(CsvHelper.toCsvLine(TRANSACTIONS_HEADER));
        for (Transaction tx : sorted) {
            lines.add(CsvHelper.toCsvLine(
                    tx.getId(),
                    tx.getBookId(),
                    tx.getMemberId(),
                    tx.getBookTitleSnapshot(),
                    tx.getMemberNameSnapshot(),
                    InputValidator.formatDate(tx.getCheckoutDate()),
                    InputValidator.formatDate(tx.getDueDate()),
                    InputValidator.formatDate(tx.getReturnDate()),
                    tx.getStatus().name(),
                    String.format(java.util.Locale.ROOT, "%.2f", tx.getFineAmount()),
                    String.format(java.util.Locale.ROOT, "%.2f", tx.getFinePaid())));
        }
        CsvHelper.writeAllLinesAtomic(transactionsPath, lines);
    }

    @Override
    public double loadDailyFineRate(double defaultRate) throws StorageException {
        ensureFileWithHeader(settingsPath, SETTINGS_HEADER);
        String content = CsvHelper.readFileUtf8(settingsPath);
        List<List<String>> rows = CsvHelper.parseDocument(content);
        for (int i = 1; i < rows.size(); i++) {
            List<String> cols = rows.get(i);
            if (cols.size() >= 2 && KEY_DAILY_FINE_RATE.equalsIgnoreCase(cols.get(0).trim())) {
                try {
                    double parsed = Double.parseDouble(cols.get(1).trim());
                    if (parsed >= 0.0 && !Double.isNaN(parsed) && !Double.isInfinite(parsed)) {
                        return Math.round(parsed * 100.0) / 100.0;
                    }
                } catch (NumberFormatException ex) {
                    throw new StorageException("Invalid dailyFineRate in " + SETTINGS_FILE + ": " + cols.get(1), ex);
                }
            }
        }
        return defaultRate;
    }

    @Override
    public void saveDailyFineRate(double rate) throws StorageException {
        if (rate < 0.0 || Double.isNaN(rate) || Double.isInfinite(rate)) {
            throw new StorageException("Daily fine rate must be a non-negative number.");
        }
        saveSetting(KEY_DAILY_FINE_RATE, String.format(java.util.Locale.ROOT, "%.2f", rate));
    }

    @Override
    public boolean loadSampleDataFlag() throws StorageException {
        String raw = loadSetting(KEY_SAMPLE_DATA_LOADED);
        return raw != null && Boolean.parseBoolean(raw.trim());
    }

    @Override
    public void saveSampleDataFlag(boolean isSampleData) throws StorageException {
        saveSetting(KEY_SAMPLE_DATA_LOADED, String.valueOf(isSampleData));
    }

    private String loadSetting(String key) throws StorageException {
        ensureFileWithHeader(settingsPath, SETTINGS_HEADER);
        String content = CsvHelper.readFileUtf8(settingsPath);
        List<List<String>> rows = CsvHelper.parseDocument(content);
        for (int i = 1; i < rows.size(); i++) {
            List<String> cols = rows.get(i);
            if (cols.size() >= 2 && key.equalsIgnoreCase(cols.get(0).trim())) {
                return cols.get(1);
            }
        }
        return null;
    }

    private void saveSetting(String key, String value) throws StorageException {
        ensureFileWithHeader(settingsPath, SETTINGS_HEADER);
        String content = CsvHelper.readFileUtf8(settingsPath);
        List<List<String>> rows = CsvHelper.parseDocument(content);
        java.util.LinkedHashMap<String, String> settings = new java.util.LinkedHashMap<>();
        for (int i = 1; i < rows.size(); i++) {
            List<String> cols = rows.get(i);
            if (cols.size() >= 2 && !cols.get(0).trim().isEmpty()) {
                settings.put(cols.get(0).trim(), cols.get(1).trim());
            }
        }
        settings.put(key, value);

        List<String> lines = new ArrayList<>();
        lines.add(CsvHelper.toCsvLine(SETTINGS_HEADER));
        settings.forEach((k, v) -> lines.add(CsvHelper.toCsvLine(k, v)));
        CsvHelper.writeAllLinesAtomic(settingsPath, lines);
    }

    @Override
    public void exportCsv(Path targetFile, String[] headers, List<String[]> rows) throws StorageException {
        List<String> lines = new ArrayList<>();
        lines.add(CsvHelper.toCsvLine(headers));
        for (String[] row : rows) {
            lines.add(CsvHelper.toCsvLine(row));
        }
        CsvHelper.writeAllLinesAtomic(targetFile, lines);
    }

    @Override
    public Path backupDataDirectory(Path destinationFolder) throws StorageException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path backupDir = destinationFolder.resolve("library_backup_" + timestamp);
        try {
            Files.createDirectories(backupDir);
            Path[] sources = {booksPath, membersPath, transactionsPath, settingsPath};
            for (Path source : sources) {
                if (Files.exists(source)) {
                    Files.copy(source, backupDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            return backupDir;
        } catch (IOException ex) {
            throw new StorageException("Failed to create data backup: " + ex.getMessage(), ex);
        }
    }
}
