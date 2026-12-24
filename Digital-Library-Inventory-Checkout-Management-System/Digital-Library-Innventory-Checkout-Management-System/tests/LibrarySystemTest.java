import library.exception.CheckoutException;
import library.exception.DuplicateRecordException;
import library.exception.RecordNotFoundException;
import library.exception.StorageException;
import library.exception.ValidationException;
import library.model.Book;
import library.model.LibraryStatistics;
import library.model.Member;
import library.model.MemberType;
import library.model.Transaction;
import library.model.TransactionStatus;
import library.service.LibraryManager;
import library.storage.CsvHelper;
import library.storage.CsvStorageManager;
import library.storage.SampleDataLoader;
import library.ui.BooksPanel;
import library.ui.CheckoutPanel;
import library.ui.DashboardPanel;
import library.ui.MembersPanel;
import library.ui.OverduePanel;
import library.ui.ReportsPanel;
import library.ui.ReturnPanel;
import library.util.InputValidator;

import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import javax.swing.JButton;

/**
 * Comprehensive automated test suite covering all business rules, CSV persistence,
 * validation, overdue fines, dashboard stats, exports, and Swing panel wiring.
 */
public class LibrarySystemTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        Path tempRoot = Files.createTempDirectory("digital_library_test_");
        try {
            runTest("Empty start has zero dummy data", () -> testEmptyStart(tempRoot.resolve("empty")));
            runTest("Book CRUD, search, ISBN uniqueness & copy invariant", () -> testBookLifecycle(tempRoot.resolve("books")));
            runTest("Member CRUD, email uniqueness, renewal & search", () -> testMemberLifecycle(tempRoot.resolve("members")));
            runTest("Checkout rules, due dates & limit enforcement", () -> testCheckoutRules(tempRoot.resolve("checkout")));
            runTest("Return workflow, copy restoration & overdue fines", () -> testReturnAndOverdue(tempRoot.resolve("returns")));
            runTest("Overdue fine rate update & partial/full payments", () -> testFinePaymentsAndRate(tempRoot.resolve("fines")));
            runTest("Delete blocked during active loans & allowed after return", () -> testDeletionConstraints(tempRoot.resolve("delete")));
            runTest("CSV round-trip persistence with special characters", () -> testCsvRoundTripSpecialChars(tempRoot.resolve("csv")));
            runTest("Dashboard statistics accuracy", () -> testDashboardStatistics(tempRoot.resolve("stats")));
            runTest("CSV report exports & backup", () -> testExportsAndBackup(tempRoot.resolve("exports")));
            runTest("InputValidator edge cases", LibrarySystemTest::testInputValidator);
            runTest("Sample demo dataset consistency & no-overwrite guard", () -> testSampleDataset(tempRoot.resolve("demo")));
            runTest("All Swing panels instantiate and wire buttons", () -> testSwingPanelsWiring(tempRoot.resolve("ui")));
        } finally {
            deleteRecursively(tempRoot);
        }

        System.out.println();
        System.out.println("===========================================");
        System.out.println("Test Results: " + passed + " passed, " + failed + " failed.");
        System.out.println("===========================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void runTest(String name, ThrowingRunnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static void testEmptyStart(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        assertEq(0, mgr.getAllBooks().size(), "Books should start empty");
        assertEq(0, mgr.getAllMembers().size(), "Members should start empty");
        assertEq(0, mgr.getAllTransactions().size(), "Transactions should start empty");
        assertTrue(Files.exists(dir.resolve(CsvStorageManager.BOOKS_FILE)), "books.csv should exist");
        assertTrue(Files.exists(dir.resolve(CsvStorageManager.MEMBERS_FILE)), "members.csv should exist");
        assertTrue(Files.exists(dir.resolve(CsvStorageManager.TRANSACTIONS_FILE)), "transactions.csv should exist");
        assertTrue(Files.exists(dir.resolve(CsvStorageManager.SETTINGS_FILE)), "settings.csv should exist");
    }

    private static void testBookLifecycle(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Book b1 = mgr.addBook("", "Clean Code", "Robert Martin", "978-0-13-235088-4",
                "Software", "Prentice Hall", 2008, 3, "A-101");
        assertEq("BK-0001", b1.getId(), "Auto ID generation");
        assertEq(3, b1.getAvailableCopies(), "Initial available copies");

        // Duplicate ISBN (even with different hyphenation) must fail
        assertThrows(DuplicateRecordException.class, () ->
                mgr.addBook("", "Duplicate ISBN", "Someone", "9780132350884", "Software", "Pub", 2020, 1, "B-1"));

        // Duplicate ID must fail
        assertThrows(DuplicateRecordException.class, () ->
                mgr.addBook("BK-0001", "Another", "Author", "0-201-63361-2", "CS", "Pub", 1994, 2, "A-2"));

        Book b2 = mgr.addBook("LIB-99", "Design Patterns", "GoF", "0201633612",
                "Software", "Addison-Wesley", 1994, 2, "A-102");
        assertEq("LIB-99", b2.getId(), "Custom ID preserved");

        // Search by normalized ISBN, author, category
        assertEq(1, mgr.searchBooks("9780132350884", "All Categories").size(), "Normalized ISBN search");
        assertEq(1, mgr.searchBooks("GoF", "Software").size(), "Author + category search");
        assertEq(2, mgr.searchBooks("", "Software").size(), "Category filter");

        // Update copies invariant after checkout
        Member m = mgr.registerMember("", "Alice", "alice@example.com", "+1 555-0100",
                MemberType.STANDARD, LocalDate.now().plusYears(1), true);
        mgr.checkoutBook(b1.getId(), m.getId(), LocalDate.now(), 14);
        assertThrows(ValidationException.class, () ->
                mgr.updateBook(b1.getId(), "Clean Code", "Robert Martin", "978-0-13-235088-4",
                        "Software", "Prentice Hall", 2008, 0, "A-101"));
        Book updated = mgr.updateBook(b1.getId(), "Clean Code (2nd Ed)", "Robert C. Martin",
                "978-0-13-235088-4", "Programming", "Prentice Hall", 2009, 5, "A-105");
        assertEq(5, updated.getTotalCopies(), "Updated total copies");
        assertEq(4, updated.getAvailableCopies(), "Available = newTotal - borrowed(1)");
    }

    private static void testMemberLifecycle(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Member m = mgr.registerMember("", "Bob Smith", "bob@example.com", "555-0101",
                MemberType.STUDENT, LocalDate.now().minusDays(5), true);
        assertEq("MB-0001", m.getId(), "Auto member ID");
        assertEq(5, m.getMaxBorrowLimit(), "Student borrow limit");
        assertEq(21, m.getLoanPeriodDays(), "Student loan period");
        assertTrue(m.isExpired(), "Member should be expired");

        // Duplicate email rejected case-insensitively
        assertThrows(DuplicateRecordException.class, () ->
                mgr.registerMember("", "Bob Two", "BOB@example.com", "555-0102",
                        MemberType.STANDARD, LocalDate.now().plusMonths(6), true));

        // Renewal extends from today when already expired
        Member renewed = mgr.renewMembership(m.getId(), 6);
        assertTrue(!renewed.isExpired(), "Renewed member is no longer expired");
        assertEq(LocalDate.now().plusMonths(6), renewed.getMembershipExpiry(), "Expiry from today + 6 months");

        // Search and status filter
        assertEq(1, mgr.searchMembers("bob@example", "Active").size(), "Active email search");
        assertEq(0, mgr.searchMembers("bob", "Expired").size(), "No longer in expired filter");

        // Update member to inactive
        mgr.updateMember(m.getId(), "Robert Smith", "robert@example.com", "555-0199",
                MemberType.FACULTY, LocalDate.now().plusYears(1), false);
        assertEq("Inactive", mgr.getMemberById(m.getId()).getStatusLabel(LocalDate.now()), "Inactive status");
    }

    private static void testCheckoutRules(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Book b1 = mgr.addBook("", "Book One", "Author A", "0000000001", "Cat", "", 2020, 1, "");
        Book b2 = mgr.addBook("", "Book Two", "Author B", "0000000002", "Cat", "", 2020, 2, "");
        Book b3 = mgr.addBook("", "Book Three", "Author C", "0000000003", "Cat", "", 2020, 2, "");
        Book b4 = mgr.addBook("", "Book Four", "Author D", "0000000004", "Cat", "", 2020, 2, "");

        Member active = mgr.registerMember("", "Standard User", "std@example.com", "555-1000",
                MemberType.STANDARD, LocalDate.now().plusYears(1), true);
        Member expired = mgr.registerMember("", "Expired User", "exp@example.com", "555-1001",
                MemberType.STANDARD, LocalDate.now().minusDays(1), true);
        Member inactive = mgr.registerMember("", "Inactive User", "ina@example.com", "555-1002",
                MemberType.STANDARD, LocalDate.now().plusYears(1), false);

        LocalDate issueDate = LocalDate.of(2026, 12, 1);
        Transaction tx1 = mgr.checkoutBook(b1.getId(), active.getId(), issueDate, 14);
        assertEq(LocalDate.of(2026, 12, 15), tx1.getDueDate(), "Due date = issue + 14 days");
        assertEq(0, mgr.getBookById(b1.getId()).getAvailableCopies(), "Copy decremented");

        // No available copies
        assertThrows(CheckoutException.class, () ->
                mgr.checkoutBook(b1.getId(), active.getId(), issueDate, 14));

        // Expired & inactive blocked
        assertThrows(CheckoutException.class, () ->
                mgr.checkoutBook(b2.getId(), expired.getId(), LocalDate.now(), 14));
        assertThrows(CheckoutException.class, () ->
                mgr.checkoutBook(b2.getId(), inactive.getId(), issueDate, 14));

        // Same book twice by same member blocked
        mgr.checkoutBook(b2.getId(), active.getId(), issueDate, 14);
        assertThrows(CheckoutException.class, () ->
                mgr.checkoutBook(b2.getId(), active.getId(), issueDate, 14));

        // Borrow limit (3 for Standard)
        mgr.checkoutBook(b3.getId(), active.getId(), issueDate, 14);
        assertThrows(CheckoutException.class, () ->
                mgr.checkoutBook(b4.getId(), active.getId(), issueDate, 14));
    }

    private static void testReturnAndOverdue(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Book b = mgr.addBook("", "Algorithms", "CLRS", "9780262033848", "CS", "MIT Press", 2009, 2, "C-1");
        Member m = mgr.registerMember("", "Carol", "carol@example.com", "555-2000",
                MemberType.STANDARD, LocalDate.now().plusYears(1), true);

        LocalDate checkoutDate = LocalDate.now().minusDays(20);
        Transaction tx = mgr.checkoutBook(b.getId(), m.getId(), checkoutDate, 14); // due 6 days ago
        assertTrue(tx.isCurrentlyOverdue(LocalDate.now()), "Should be overdue");
        assertEq(6L, mgr.getOverdueDays(tx, LocalDate.now()), "6 days overdue");
        assertEq(6.00, mgr.getEffectiveFine(tx, LocalDate.now()), "$6.00 fine at $1/day");

        // Return before checkout rejected
        assertThrows(ValidationException.class, () ->
                mgr.returnBook(tx.getId(), checkoutDate.minusDays(1), 0.0));

        // Overpayment rejected
        assertThrows(ValidationException.class, () ->
                mgr.returnBook(tx.getId(), LocalDate.now(), 10.0));

        // Partial payment on return
        Transaction returned = mgr.returnBook(tx.getId(), LocalDate.now(), 2.50);
        assertEq(TransactionStatus.RETURNED, returned.getStatus(), "Status returned");
        assertEq(2, mgr.getBookById(b.getId()).getAvailableCopies(), "Copy restored");
        assertEq(6.00, returned.getFineAmount(), "Assessed fine locked on return");
        assertEq(2.50, returned.getFinePaid(), "Partial payment saved");
        assertEq(3.50, returned.getBalanceDue(returned.getFineAmount()), "Remaining balance");

        // Double return rejected
        assertThrows(CheckoutException.class, () ->
                mgr.returnBook(tx.getId(), LocalDate.now(), 0.0));
    }

    private static void testFinePaymentsAndRate(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        mgr.updateDailyFineRate(2.50);
        assertEq(2.50, mgr.getDailyFineRate(), "Fine rate updated");

        Book b = mgr.addBook("", "Networks", "Tanenbaum", "0132126958", "CS", "Pearson", 2011, 1, "N-1");
        Member m = mgr.registerMember("", "Dan", "dan@example.com", "555-3000",
                MemberType.PREMIUM, LocalDate.now().plusYears(1), true);

        Transaction tx = mgr.checkoutBook(b.getId(), m.getId(), LocalDate.now().minusDays(10), 6); // 4 days overdue -> $10
        assertEq(10.00, mgr.getEffectiveFine(tx, LocalDate.now()), "4 * $2.50 = $10.00");

        // Record partial payment while active overdue
        mgr.recordFinePayment(tx.getId(), 4.00, LocalDate.now());
        assertEq(6.00, mgr.getTransactionById(tx.getId()).getBalanceDue(10.00), "Balance after $4 payment");

        // Overpayment blocked
        assertThrows(ValidationException.class, () ->
                mgr.recordFinePayment(tx.getId(), 7.00, LocalDate.now()));

        // Reload persists rate & finePaid
        LibraryManager reloaded = new LibraryManager(new CsvStorageManager(dir));
        assertEq(2.50, reloaded.getDailyFineRate(), "Fine rate persisted in settings.csv");
        assertEq(4.00, reloaded.getTransactionById(tx.getId()).getFinePaid(), "Fine payment persisted");

        // Return and pay remaining balance
        reloaded.returnBook(tx.getId(), LocalDate.now(), 6.00);
        assertEq(0.00, reloaded.getTransactionById(tx.getId()).getBalanceDue(10.00), "Fully paid");
    }

    private static void testDeletionConstraints(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Book b = mgr.addBook("", "Refactoring", "Martin Fowler", "9780134757599", "Software", "", 2018, 1, "");
        Member m = mgr.registerMember("", "Eve", "eve@example.com", "555-4000",
                MemberType.STANDARD, LocalDate.now().plusYears(1), true);
        Transaction tx = mgr.checkoutBook(b.getId(), m.getId(), LocalDate.now(), 14);

        // Both blocked while active checkout exists
        assertThrows(CheckoutException.class, () -> mgr.deleteBook(b.getId()));
        assertThrows(CheckoutException.class, () -> mgr.deleteMember(m.getId()));

        mgr.returnBook(tx.getId(), LocalDate.now(), 0.0);

        // Allowed after return; transaction history still resolves snapshot names cleanly
        mgr.deleteBook(b.getId());
        mgr.deleteMember(m.getId());
        assertEq(0, mgr.getAllBooks().size(), "Book deleted");
        assertEq(0, mgr.getAllMembers().size(), "Member deleted");
        Transaction hist = mgr.getTransactionById(tx.getId());
        assertTrue(mgr.resolveBookTitle(hist).contains("Refactoring"), "Snapshot title preserved");
        assertTrue(mgr.resolveMemberName(hist).contains("Eve"), "Snapshot member name preserved");
    }

    private static void testCsvRoundTripSpecialChars(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Book b = mgr.addBook("", "Code, \"Craft\" & Design", "O'Brien, Jane", "9781234567890",
                "Art, Tech", "Acme \"Books\", Inc.", 2022, 4, "S-1, Top");
        Member m = mgr.registerMember("", "Lee, \"Max\"", "max@example.com", "+44 (20) 7946 0958",
                MemberType.FACULTY, LocalDate.now().plusYears(2), true);
        mgr.checkoutBook(b.getId(), m.getId(), LocalDate.now(), 30);

        // Fresh manager reads from CSV files on disk
        LibraryManager reloaded = new LibraryManager(new CsvStorageManager(dir));
        Book rb = reloaded.getBookById(b.getId());
        Member rm = reloaded.getMemberById(m.getId());
        assertEq("Code, \"Craft\" & Design", rb.getTitle(), "Quoted commas & quotes in book title");
        assertEq("O'Brien, Jane", rb.getAuthor(), "Comma in author");
        assertEq("Art, Tech", rb.getCategory(), "Comma in category");
        assertEq(3, rb.getAvailableCopies(), "Available copies persisted");
        assertEq("Lee, \"Max\"", rm.getName(), "Quotes & comma in member name");
        assertEq(1, reloaded.getAllTransactions().size(), "Transaction persisted");
    }

    private static void testDashboardStatistics(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Book b1 = mgr.addBook("", "B1", "A1", "1111111111", "Fiction", "", 2020, 1, "");
        Book b2 = mgr.addBook("", "B2", "A2", "2222222222", "Science", "", 2021, 3, "");
        Member m1 = mgr.registerMember("", "M1", "m1@example.com", "555-0001",
                MemberType.STANDARD, LocalDate.now().plusYears(1), true);
        mgr.registerMember("", "M2", "m2@example.com", "555-0002",
                MemberType.STANDARD, LocalDate.now().minusDays(2), true);
        mgr.registerMember("", "M3", "m3@example.com", "555-0003",
                MemberType.STANDARD, LocalDate.now().plusYears(1), false);

        mgr.checkoutBook(b1.getId(), m1.getId(), LocalDate.now().minusDays(20), 14); // out of stock + overdue 6d
        Transaction t2 = mgr.checkoutBook(b2.getId(), m1.getId(), LocalDate.now().minusDays(5), 14);
        mgr.returnBook(t2.getId(), LocalDate.now(), 0.0);

        LibraryStatistics s = mgr.getStatistics(LocalDate.now());
        assertEq(2, s.getTotalBookTitles(), "Total titles");
        assertEq(4, s.getTotalCopies(), "Total copies");
        assertEq(3, s.getAvailableCopies(), "Available copies");
        assertEq(1, s.getBorrowedCopies(), "Borrowed copies");
        assertEq(1, s.getOutOfStockTitles(), "Out of stock titles");
        assertEq(3, s.getTotalMembers(), "Total members");
        assertEq(1, s.getActiveMembers(), "Active members");
        assertEq(1, s.getExpiredMembers(), "Expired members");
        assertEq(1, s.getInactiveMembers(), "Inactive members");
        assertEq(2, s.getTotalTransactions(), "Total transactions");
        assertEq(1, s.getActiveCheckouts(), "Active checkouts");
        assertEq(1, s.getReturnedTransactions(), "Returned transactions");
        assertEq(1, s.getOverdueCheckouts(), "Overdue checkouts");
        assertEq(6.00, s.getTotalOutstandingFines(), "Outstanding fines");
        assertEq(2, s.getCategoryStats().size(), "Category breakdown count");
    }

    private static void testExportsAndBackup(Path dir) throws Exception {
        Path dataDir = dir.resolve("data");
        Path outDir = dir.resolve("out");
        Files.createDirectories(outDir);
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dataDir));
        Book b = mgr.addBook("", "Dune, Special", "Frank Herbert", "9780441172719", "Sci-Fi", "Ace", 1965, 2, "SF-1");
        Member m = mgr.registerMember("", "Paul Atreides", "paul@example.com", "555-9999",
                MemberType.STANDARD, LocalDate.now().plusYears(1), true);
        mgr.checkoutBook(b.getId(), m.getId(), LocalDate.now().minusDays(20), 14);

        Path inv = outDir.resolve("inventory.csv");
        Path mem = outDir.resolve("members.csv");
        Path txs = outDir.resolve("transactions.csv");
        Path ovd = outDir.resolve("overdue.csv");

        mgr.exportInventoryCsv(inv);
        mgr.exportMembersCsv(mem);
        mgr.exportTransactionsCsv(txs, LocalDate.now());
        mgr.exportOverdueCsv(ovd, LocalDate.now());

        assertEq(2, CsvHelper.parseDocument(Files.readString(inv, StandardCharsets.UTF_8)).size(), "Inventory CSV rows (header + 1)");
        assertEq(2, CsvHelper.parseDocument(Files.readString(mem, StandardCharsets.UTF_8)).size(), "Members CSV rows");
        assertEq(2, CsvHelper.parseDocument(Files.readString(txs, StandardCharsets.UTF_8)).size(), "Transactions CSV rows");
        assertEq(2, CsvHelper.parseDocument(Files.readString(ovd, StandardCharsets.UTF_8)).size(), "Overdue CSV rows");

        Path backupDir = mgr.backupData(outDir);
        assertTrue(Files.exists(backupDir.resolve(CsvStorageManager.BOOKS_FILE)), "Backup books.csv exists");
        assertTrue(Files.exists(backupDir.resolve(CsvStorageManager.MEMBERS_FILE)), "Backup members.csv exists");
        assertTrue(Files.exists(backupDir.resolve(CsvStorageManager.TRANSACTIONS_FILE)), "Backup transactions.csv exists");
    }

    private static void testInputValidator() throws Exception {
        assertEq("valid@example.com", InputValidator.validateEmail("  valid@example.com "), "Email trim");
        assertThrows(ValidationException.class, () -> InputValidator.validateEmail("not-an-email"));
        assertThrows(ValidationException.class, () -> InputValidator.validatePhone("123"));
        assertThrows(ValidationException.class, () -> InputValidator.validateIsbn("12345"));
        assertEq("0-306-40615-X", InputValidator.validateIsbn("0-306-40615-X"), "ISBN-10 with X");
        assertThrows(ValidationException.class, () -> InputValidator.parseDate("24-12-2026", "Date"));
        assertEq(LocalDate.of(2026, 12, 24), InputValidator.parseDate("2026-12-24", "Date"), "ISO LocalDate");
        assertThrows(ValidationException.class, () -> InputValidator.parseIntInRange("abc", "Copies", 1, 10));
        assertThrows(ValidationException.class, () -> InputValidator.parseNonNegativeDouble("-1.5", "Fine"));
    }

    private static void testSampleDataset(Path dir) throws Exception {
        CsvStorageManager storage = new CsvStorageManager(dir);
        LocalDate ref = LocalDate.now();
        assertTrue(SampleDataLoader.loadIfEmpty(storage, ref), "Sample data should load into empty directory");

        LibraryManager mgr = new LibraryManager(storage);
        assertTrue(mgr.isSampleDataLoaded(), "Sample data flag should be true");
        assertEq(10, mgr.getAllBooks().size(), "10 sample books");
        assertEq(5, mgr.getAllMembers().size(), "5 sample members");
        assertEq(8, mgr.getAllTransactions().size(), "8 total sample transactions");
        assertEq(5, mgr.getActiveTransactions().size(), "5 active checkouts (including 2 overdue)");
        assertEq(3, mgr.getReturnedTransactions().size(), "3 completed returns");
        assertEq(2, mgr.getOverdueAndUnpaidTransactions(ref, "Overdue Active").size(), "2 overdue transactions");
        assertEq(8, mgr.getAllCategories().size(), "8 distinct book categories");

        // Verify copy invariant for every book
        for (Book b : mgr.getAllBooks()) {
            int activeLoans = mgr.countActiveLoansForBook(b.getId());
            assertEq(b.getTotalCopies() - activeLoans, b.getAvailableCopies(),
                    "Available copies mismatch for " + b.getId());
        }

        // Verify unique normalized ISBNs
        java.util.Set<String> isbns = new java.util.HashSet<>();
        for (Book b : mgr.getAllBooks()) {
            assertTrue(isbns.add(InputValidator.normalizeIsbn(b.getIsbn())), "Duplicate ISBN: " + b.getIsbn());
        }

        // Verify unique emails
        java.util.Set<String> emails = new java.util.HashSet<>();
        for (Member m : mgr.getAllMembers()) {
            assertTrue(emails.add(m.getEmail().toLowerCase()), "Duplicate email: " + m.getEmail());
        }

        // Verify dashboard statistics match exact sample counts
        LibraryStatistics s = mgr.getStatistics(ref);
        assertEq(10, s.getTotalBookTitles(), "Dashboard book titles");
        assertEq(28, s.getTotalCopies(), "Dashboard total copies");
        assertEq(23, s.getAvailableCopies(), "Dashboard available copies");
        assertEq(5, s.getBorrowedCopies(), "Dashboard borrowed copies");
        assertEq(5, s.getTotalMembers(), "Dashboard total members");
        assertEq(5, s.getActiveCheckouts(), "Dashboard active checkouts");
        assertEq(3, s.getReturnedTransactions(), "Dashboard returned count");
        assertEq(2, s.getOverdueCheckouts(), "Dashboard overdue count");
        assertEq(11.00, s.getTotalOutstandingFines(), "Dashboard overdue fines ($7 + $4)");

        // Calling loadSampleDataIfEmpty again must NOT overwrite existing records
        mgr.addBook("USR-0001", "User Custom Book", "User Author", "9780000000001", "Custom", "Self", 2026, 2, "Z-9");
        assertTrue(!mgr.loadSampleDataIfEmpty(), "Must not overwrite existing records");
        assertEq(11, mgr.getAllBooks().size(), "User record preserved");
    }

    private static void testSwingPanelsWiring(Path dir) throws Exception {
        LibraryManager mgr = new LibraryManager(new CsvStorageManager(dir));
        Runnable noop = () -> {};

        DashboardPanel dashboard = new DashboardPanel(mgr, s -> {});
        BooksPanel books = new BooksPanel(mgr, noop);
        MembersPanel members = new MembersPanel(mgr, noop);
        CheckoutPanel checkout = new CheckoutPanel(mgr, noop);
        ReturnPanel returns = new ReturnPanel(mgr, noop);
        OverduePanel overdue = new OverduePanel(mgr, noop, s -> {});
        ReportsPanel reports = new ReportsPanel(mgr, noop);

        dashboard.refreshData();
        books.refreshData();
        members.refreshData();
        checkout.refreshData();
        returns.refreshData();
        overdue.refreshData();
        reports.refreshData();

        Container[] all = {dashboard, books, members, checkout, returns, overdue, reports};
        int buttonCount = 0;
        for (Container panel : all) {
            List<JButton> buttons = findButtons(panel);
            for (JButton btn : buttons) {
                String label = btn.getText();
                if (label == null || label.trim().isEmpty()) {
                    // Internal Swing LAF buttons (e.g., JSplitPane divider, JScrollBar arrows, JComboBox arrow)
                    continue;
                }
                buttonCount++;
                assertTrue(btn.getActionListeners().length > 0,
                        "Button '" + label + "' in " + panel.getClass().getSimpleName() + " must have an ActionListener");
            }
        }
        assertTrue(buttonCount >= 30, "Expected at least 30 wired buttons across panels, found " + buttonCount);
        System.out.println("  Verified " + buttonCount + " labeled Swing buttons have active listeners.");
    }

    private static List<JButton> findButtons(Container root) {
        List<JButton> buttons = new ArrayList<>();
        for (Component c : root.getComponents()) {
            if (c instanceof javax.swing.JComboBox<?> || c instanceof javax.swing.JSpinner
                    || c instanceof javax.swing.JScrollBar || c instanceof javax.swing.plaf.basic.BasicSplitPaneDivider) {
                continue;
            }
            if (c instanceof JButton btn) {
                buttons.add(btn);
            } else if (c instanceof Container child) {
                buttons.addAll(findButtons(child));
            }
        }
        return buttons;
    }

    private static void assertEq(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, ThrowingRunnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                return;
            }
            throw new AssertionError("Expected " + expectedType.getSimpleName()
                    + " but threw " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
        throw new AssertionError("Expected " + expectedType.getSimpleName() + " to be thrown, but nothing was thrown.");
    }

    private static void deleteRecursively(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // Best-effort cleanup
                }
            });
        }
    }
}
