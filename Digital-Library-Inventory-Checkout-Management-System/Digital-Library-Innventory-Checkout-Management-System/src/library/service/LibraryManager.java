package library.service;

import library.exception.CheckoutException;
import library.exception.DuplicateRecordException;
import library.exception.LibraryException;
import library.exception.RecordNotFoundException;
import library.exception.StorageException;
import library.exception.ValidationException;
import library.model.Book;
import library.model.LibraryStatistics;
import library.model.Member;
import library.model.MemberType;
import library.model.Transaction;
import library.model.TransactionStatus;
import library.storage.DataStorage;
import library.storage.SampleDataLoader;
import library.util.InputValidator;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Core service coordinating books, members, checkouts, returns, overdue fines,
 * dashboard statistics, CSV persistence, and report exports.
 *
 * Collections used:
 * - HashMap<String, Book>, HashMap<String, Member>, HashMap<String, Transaction> for O(1) ID lookup.
 * - ArrayList<...> for filtered, sorted query results and CSV report rows.
 * - LocalDate for issue dates, due dates, return dates, membership expiry, and overdue calculation.
 */
public class LibraryManager {
    public static final double DEFAULT_DAILY_FINE_RATE = 1.00;

    private final DataStorage storage;
    private final FineCalculator fineCalculator;

    private HashMap<String, Book> books = new HashMap<>();
    private HashMap<String, Member> members = new HashMap<>();
    private HashMap<String, Transaction> transactions = new HashMap<>();
    private boolean sampleDataLoaded = false;

    public LibraryManager(DataStorage storage) throws StorageException {
        this.storage = storage;
        this.fineCalculator = new StandardFineCalculator(DEFAULT_DAILY_FINE_RATE);
        this.storage.initializeStorage();
        reloadFromStorage();
    }

    public DataStorage getStorage() {
        return storage;
    }

    public double getDailyFineRate() {
        return fineCalculator.getDailyRate();
    }

    public void updateDailyFineRate(double newRate) throws ValidationException, StorageException {
        if (Double.isNaN(newRate) || Double.isInfinite(newRate) || newRate < 0.0) {
            throw new ValidationException("Daily fine rate must be a non-negative number.");
        }
        double rounded = Math.round(newRate * 100.0) / 100.0;
        double previous = fineCalculator.getDailyRate();
        fineCalculator.setDailyRate(rounded);
        try {
            storage.saveDailyFineRate(rounded);
        } catch (StorageException ex) {
            fineCalculator.setDailyRate(previous);
            throw ex;
        }
    }

    public final void reloadFromStorage() throws StorageException {
        HashMap<String, Book> loadedBooks = storage.loadBooks();
        HashMap<String, Member> loadedMembers = storage.loadMembers();
        HashMap<String, Transaction> loadedTransactions = storage.loadTransactions();
        double loadedRate = storage.loadDailyFineRate(DEFAULT_DAILY_FINE_RATE);
        boolean loadedDemoFlag = storage.loadSampleDataFlag();

        this.books = loadedBooks;
        this.members = loadedMembers;
        this.transactions = loadedTransactions;
        this.fineCalculator.setDailyRate(loadedRate);
        this.sampleDataLoaded = loadedDemoFlag
                && (!loadedBooks.isEmpty() || !loadedMembers.isEmpty() || !loadedTransactions.isEmpty());
    }

    public boolean isSampleDataLoaded() {
        return sampleDataLoaded;
    }

    public boolean loadSampleDataIfEmpty() throws LibraryException {
        boolean loaded = SampleDataLoader.loadIfEmpty(storage, LocalDate.now());
        if (loaded) {
            reloadFromStorage();
        }
        return loaded;
    }

    public void saveAllToStorage() throws StorageException {
        storage.saveBooks(books);
        storage.saveMembers(members);
        storage.saveTransactions(transactions);
        storage.saveDailyFineRate(fineCalculator.getDailyRate());
    }

    // ==================== BOOK INVENTORY ====================

    public Book addBook(
            String optionalId,
            String title,
            String author,
            String isbn,
            String category,
            String publisher,
            int publicationYear,
            int totalCopies,
            String shelfLocation)
            throws ValidationException, DuplicateRecordException, StorageException {

        String cleanTitle = InputValidator.requireNonEmpty(title, "Book title");
        String cleanAuthor = InputValidator.requireNonEmpty(author, "Author");
        String cleanIsbn = InputValidator.validateIsbn(isbn);
        String cleanCategory = InputValidator.requireNonEmpty(category, "Category");
        String cleanPublisher = InputValidator.cleanOptional(publisher);
        String cleanShelf = InputValidator.cleanOptional(shelfLocation);

        int maxYear = LocalDate.now().getYear() + 1;
        if (publicationYear < 1000 || publicationYear > maxYear) {
            throw new ValidationException("Publication year must be between 1000 and " + maxYear + ".");
        }
        if (totalCopies < 1) {
            throw new ValidationException("Total copies must be at least 1.");
        }

        String id = InputValidator.validateOptionalId(optionalId, "Book ID");
        if (id.isEmpty()) {
            id = generateNextId("BK", books.keySet());
        }
        String key = id.toUpperCase(Locale.ROOT);
        if (books.containsKey(key)) {
            throw new DuplicateRecordException("A book with ID '" + id + "' already exists.");
        }
        ensureUniqueIsbn(cleanIsbn, null);

        Book book = new Book(
                id, cleanTitle, cleanAuthor, cleanIsbn, cleanCategory, cleanPublisher,
                publicationYear, totalCopies, totalCopies, cleanShelf, LocalDate.now());
        books.put(key, book);
        try {
            storage.saveBooks(books);
        } catch (StorageException ex) {
            books.remove(key);
            throw ex;
        }
        return book;
    }

    public Book updateBook(
            String id,
            String title,
            String author,
            String isbn,
            String category,
            String publisher,
            int publicationYear,
            int newTotalCopies,
            String shelfLocation)
            throws ValidationException, DuplicateRecordException, RecordNotFoundException, StorageException {

        Book existing = getBookById(id);
        String cleanTitle = InputValidator.requireNonEmpty(title, "Book title");
        String cleanAuthor = InputValidator.requireNonEmpty(author, "Author");
        String cleanIsbn = InputValidator.validateIsbn(isbn);
        String cleanCategory = InputValidator.requireNonEmpty(category, "Category");
        String cleanPublisher = InputValidator.cleanOptional(publisher);
        String cleanShelf = InputValidator.cleanOptional(shelfLocation);

        int maxYear = LocalDate.now().getYear() + 1;
        if (publicationYear < 1000 || publicationYear > maxYear) {
            throw new ValidationException("Publication year must be between 1000 and " + maxYear + ".");
        }
        int borrowed = existing.getBorrowedCopies();
        if (newTotalCopies < 1) {
            throw new ValidationException("Total copies must be at least 1.");
        }
        if (newTotalCopies < borrowed) {
            throw new ValidationException(
                    "Total copies (" + newTotalCopies + ") cannot be less than currently borrowed copies ("
                            + borrowed + ").");
        }
        ensureUniqueIsbn(cleanIsbn, existing.getId());

        // Snapshot for rollback on storage failure
        Book backup = new Book(
                existing.getId(), existing.getTitle(), existing.getAuthor(), existing.getIsbn(),
                existing.getCategory(), existing.getPublisher(), existing.getPublicationYear(),
                existing.getTotalCopies(), existing.getAvailableCopies(), existing.getShelfLocation(),
                existing.getCreatedDate());

        existing.setTitle(cleanTitle);
        existing.setAuthor(cleanAuthor);
        existing.setIsbn(cleanIsbn);
        existing.setCategory(cleanCategory);
        existing.setPublisher(cleanPublisher);
        existing.setPublicationYear(publicationYear);
        existing.updateTotalCopies(newTotalCopies);
        existing.setShelfLocation(cleanShelf);

        try {
            storage.saveBooks(books);
        } catch (StorageException ex) {
            books.put(existing.getId().toUpperCase(Locale.ROOT), backup);
            throw ex;
        }
        return existing;
    }

    public void deleteBook(String id)
            throws RecordNotFoundException, CheckoutException, StorageException {
        Book existing = getBookById(id);
        int activeLoans = countActiveLoansForBook(existing.getId());
        if (activeLoans > 0) {
            throw new CheckoutException(
                    "Cannot delete '" + existing.getTitle() + "' because it has "
                            + activeLoans + " active checkout(s). Please return all copies first.");
        }
        String key = existing.getId().toUpperCase(Locale.ROOT);
        books.remove(key);
        try {
            storage.saveBooks(books);
        } catch (StorageException ex) {
            books.put(key, existing);
            throw ex;
        }
    }

    public Book getBookById(String id) throws RecordNotFoundException {
        if (id == null || id.trim().isEmpty()) {
            throw new RecordNotFoundException("Book ID is required.");
        }
        Book book = books.get(id.trim().toUpperCase(Locale.ROOT));
        if (book == null) {
            throw new RecordNotFoundException("Book not found with ID: " + id.trim());
        }
        return book;
    }

    public Book findBookOrNull(String id) {
        if (id == null) {
            return null;
        }
        return books.get(id.trim().toUpperCase(Locale.ROOT));
    }

    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> list = new ArrayList<>(books.values());
        list.sort(Comparator.comparing(Book::getId, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public ArrayList<Book> searchBooks(String query, String categoryFilter) {
        String q = (query == null) ? "" : query.trim().toLowerCase(Locale.ROOT);
        String normalizedIsbnQuery = InputValidator.normalizeIsbn(q).toLowerCase(Locale.ROOT);
        String cat = (categoryFilter == null || categoryFilter.equalsIgnoreCase("All Categories"))
                ? ""
                : categoryFilter.trim();

        ArrayList<Book> results = new ArrayList<>();
        for (Book book : books.values()) {
            if (!cat.isEmpty() && !book.getCategory().equalsIgnoreCase(cat)) {
                continue;
            }
            if (q.isEmpty()
                    || book.getId().toLowerCase(Locale.ROOT).contains(q)
                    || book.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(q)
                    || book.getCategory().toLowerCase(Locale.ROOT).contains(q)
                    || book.getPublisher().toLowerCase(Locale.ROOT).contains(q)
                    || book.getShelfLocation().toLowerCase(Locale.ROOT).contains(q)
                    || book.getIsbn().toLowerCase(Locale.ROOT).contains(q)
                    || (!normalizedIsbnQuery.isEmpty()
                        && InputValidator.normalizeIsbn(book.getIsbn()).toLowerCase(Locale.ROOT).contains(normalizedIsbnQuery))) {
                results.add(book);
            }
        }
        results.sort(Comparator.comparing(Book::getId, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    public ArrayList<String> getAllCategories() {
        TreeSet<String> categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Book book : books.values()) {
            categories.add(book.getCategory());
        }
        return new ArrayList<>(categories);
    }

    // ==================== MEMBER MANAGEMENT ====================

    public Member registerMember(
            String optionalId,
            String name,
            String email,
            String phone,
            MemberType memberType,
            LocalDate membershipExpiry,
            boolean active)
            throws ValidationException, DuplicateRecordException, StorageException {

        String cleanName = InputValidator.requireNonEmpty(name, "Member name");
        String cleanEmail = InputValidator.validateEmail(email);
        String cleanPhone = InputValidator.validatePhone(phone);
        if (memberType == null) {
            throw new ValidationException("Membership type is required.");
        }
        if (membershipExpiry == null) {
            throw new ValidationException("Membership expiry date is required.");
        }

        String id = InputValidator.validateOptionalId(optionalId, "Member ID");
        if (id.isEmpty()) {
            id = generateNextId("MB", members.keySet());
        }
        String key = id.toUpperCase(Locale.ROOT);
        if (members.containsKey(key)) {
            throw new DuplicateRecordException("A member with ID '" + id + "' already exists.");
        }
        ensureUniqueEmail(cleanEmail, null);

        Member member = new Member(id, cleanName, cleanEmail, cleanPhone, memberType, membershipExpiry, active, LocalDate.now());
        members.put(key, member);
        try {
            storage.saveMembers(members);
        } catch (StorageException ex) {
            members.remove(key);
            throw ex;
        }
        return member;
    }

    public Member updateMember(
            String id,
            String name,
            String email,
            String phone,
            MemberType memberType,
            LocalDate membershipExpiry,
            boolean active)
            throws ValidationException, DuplicateRecordException, RecordNotFoundException, StorageException {

        Member existing = getMemberById(id);
        String cleanName = InputValidator.requireNonEmpty(name, "Member name");
        String cleanEmail = InputValidator.validateEmail(email);
        String cleanPhone = InputValidator.validatePhone(phone);
        if (memberType == null) {
            throw new ValidationException("Membership type is required.");
        }
        if (membershipExpiry == null) {
            throw new ValidationException("Membership expiry date is required.");
        }
        ensureUniqueEmail(cleanEmail, existing.getId());

        Member backup = new Member(
                existing.getId(), existing.getName(), existing.getEmail(), existing.getPhone(),
                existing.getMemberType(), existing.getMembershipExpiry(), existing.isActive(),
                existing.getCreatedDate());

        existing.setName(cleanName);
        existing.setEmail(cleanEmail);
        existing.setPhone(cleanPhone);
        existing.setMemberType(memberType);
        existing.setMembershipExpiry(membershipExpiry);
        existing.setActive(active);

        try {
            storage.saveMembers(members);
        } catch (StorageException ex) {
            members.put(existing.getId().toUpperCase(Locale.ROOT), backup);
            throw ex;
        }
        return existing;
    }

    public Member renewMembership(String id, int months)
            throws ValidationException, RecordNotFoundException, StorageException {
        if (months < 1 || months > 60) {
            throw new ValidationException("Renewal duration must be between 1 and 60 months.");
        }
        Member member = getMemberById(id);
        LocalDate oldExpiry = member.getMembershipExpiry();
        boolean oldActive = member.isActive();

        LocalDate baseDate = oldExpiry.isAfter(LocalDate.now()) ? oldExpiry : LocalDate.now();
        member.setMembershipExpiry(baseDate.plusMonths(months));
        member.setActive(true);
        try {
            storage.saveMembers(members);
        } catch (StorageException ex) {
            member.setMembershipExpiry(oldExpiry);
            member.setActive(oldActive);
            throw ex;
        }
        return member;
    }

    public void deleteMember(String id)
            throws RecordNotFoundException, CheckoutException, StorageException {
        Member existing = getMemberById(id);
        int activeLoans = countActiveLoansForMember(existing.getId());
        if (activeLoans > 0) {
            throw new CheckoutException(
                    "Cannot delete member '" + existing.getName() + "' because they have "
                            + activeLoans + " active checkout(s). Please return borrowed books first.");
        }
        String key = existing.getId().toUpperCase(Locale.ROOT);
        members.remove(key);
        try {
            storage.saveMembers(members);
        } catch (StorageException ex) {
            members.put(key, existing);
            throw ex;
        }
    }

    public Member getMemberById(String id) throws RecordNotFoundException {
        if (id == null || id.trim().isEmpty()) {
            throw new RecordNotFoundException("Member ID is required.");
        }
        Member member = members.get(id.trim().toUpperCase(Locale.ROOT));
        if (member == null) {
            throw new RecordNotFoundException("Member not found with ID: " + id.trim());
        }
        return member;
    }

    public Member findMemberOrNull(String id) {
        if (id == null) {
            return null;
        }
        return members.get(id.trim().toUpperCase(Locale.ROOT));
    }

    public ArrayList<Member> getAllMembers() {
        ArrayList<Member> list = new ArrayList<>(members.values());
        list.sort(Comparator.comparing(Member::getId, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public ArrayList<Member> searchMembers(String query, String statusFilter) {
        String q = (query == null) ? "" : query.trim().toLowerCase(Locale.ROOT);
        String status = (statusFilter == null || statusFilter.equalsIgnoreCase("All Members"))
                ? ""
                : statusFilter.trim();
        LocalDate today = LocalDate.now();

        ArrayList<Member> results = new ArrayList<>();
        for (Member member : members.values()) {
            if (!status.isEmpty() && !member.getStatusLabel(today).equalsIgnoreCase(status)) {
                continue;
            }
            if (q.isEmpty()
                    || member.getId().toLowerCase(Locale.ROOT).contains(q)
                    || member.getName().toLowerCase(Locale.ROOT).contains(q)
                    || member.getEmail().toLowerCase(Locale.ROOT).contains(q)
                    || member.getPhone().toLowerCase(Locale.ROOT).contains(q)
                    || member.getMemberType().getDisplayName().toLowerCase(Locale.ROOT).contains(q)) {
                results.add(member);
            }
        }
        results.sort(Comparator.comparing(Member::getId, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    // ==================== CHECKOUT & RETURN ====================

    public Transaction checkoutBook(String bookId, String memberId, LocalDate checkoutDate, int loanDays)
            throws RecordNotFoundException, ValidationException, CheckoutException, StorageException {

        Book book = getBookById(bookId);
        Member member = getMemberById(memberId);

        if (checkoutDate == null) {
            throw new ValidationException("Checkout date is required.");
        }
        if (loanDays < 1 || loanDays > 180) {
            throw new ValidationException("Loan period must be between 1 and 180 days.");
        }
        if (!member.isActive()) {
            throw new CheckoutException("Member '" + member.getName() + "' is inactive and cannot borrow books.");
        }
        if (member.isExpired(checkoutDate)) {
            throw new CheckoutException(
                    "Membership for '" + member.getName() + "' expired on "
                            + InputValidator.formatDate(member.getMembershipExpiry()) + ". Please renew first.");
        }
        int activeLoans = countActiveLoansForMember(member.getId());
        if (activeLoans >= member.getMaxBorrowLimit()) {
            throw new CheckoutException(
                    "Member '" + member.getName() + "' has reached the borrow limit of "
                            + member.getMaxBorrowLimit() + " book(s) for "
                            + member.getMemberType().getDisplayName() + " membership.");
        }
        if (!book.isAvailable()) {
            throw new CheckoutException("No available copies of '" + book.getTitle() + "' for checkout.");
        }
        if (hasActiveLoan(book.getId(), member.getId())) {
            throw new CheckoutException(
                    "Member '" + member.getName() + "' already has an active checkout for '" + book.getTitle() + "'.");
        }

        LocalDate dueDate = checkoutDate.plusDays(loanDays);
        String txId = generateNextId("TX", transactions.keySet());
        Transaction tx = new Transaction(
                txId, book.getId(), member.getId(), book.getTitle(), member.getName(),
                checkoutDate, dueDate, null, TransactionStatus.CHECKED_OUT, 0.0, 0.0);

        book.checkoutCopy();
        transactions.put(txId.toUpperCase(Locale.ROOT), tx);

        try {
            storage.saveBooks(books);
            storage.saveTransactions(transactions);
        } catch (StorageException ex) {
            book.returnCopy();
            transactions.remove(txId.toUpperCase(Locale.ROOT));
            throw ex;
        }
        return tx;
    }

    public Transaction returnBook(String transactionId, LocalDate returnDate, double finePaidNow)
            throws RecordNotFoundException, ValidationException, CheckoutException, StorageException {

        Transaction tx = getTransactionById(transactionId);
        if (tx.isReturned()) {
            throw new CheckoutException("Transaction " + tx.getId() + " has already been returned.");
        }
        if (returnDate == null) {
            throw new ValidationException("Return date is required.");
        }
        if (returnDate.isBefore(tx.getCheckoutDate())) {
            throw new ValidationException(
                    "Return date cannot be before checkout date (" + InputValidator.formatDate(tx.getCheckoutDate()) + ").");
        }
        if (finePaidNow < 0.0) {
            throw new ValidationException("Fine payment cannot be negative.");
        }

        long overdueDays = fineCalculator.calculateOverdueDays(tx.getDueDate(), returnDate);
        double assessedFine = fineCalculator.calculateFine(overdueDays);
        double remainingBeforePayment = tx.getBalanceDue(assessedFine);
        if (finePaidNow > remainingBeforePayment + 0.001) {
            throw new ValidationException(
                    "Fine payment (" + InputValidator.formatCurrency(finePaidNow)
                            + ") exceeds balance due (" + InputValidator.formatCurrency(remainingBeforePayment) + ").");
        }

        Book book = findBookOrNull(tx.getBookId());
        if (book != null && book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new CheckoutException(
                    "Inventory inconsistency: all copies of '" + book.getTitle() + "' are already marked available.");
        }

        // Snapshot before mutation for rollback
        Transaction backup = copyTransaction(tx);
        tx.markReturned(returnDate, assessedFine, finePaidNow);
        if (book != null) {
            book.returnCopy();
        }

        try {
            if (book != null) {
                storage.saveBooks(books);
            }
            storage.saveTransactions(transactions);
        } catch (StorageException ex) {
            transactions.put(tx.getId().toUpperCase(Locale.ROOT), backup);
            if (book != null) {
                book.checkoutCopy();
            }
            throw ex;
        }
        return tx;
    }

    public Transaction recordFinePayment(String transactionId, double amount, LocalDate referenceDate)
            throws RecordNotFoundException, ValidationException, StorageException {
        Transaction tx = getTransactionById(transactionId);
        if (amount <= 0.0) {
            throw new ValidationException("Payment amount must be greater than zero.");
        }
        double effectiveFine = getEffectiveFine(tx, referenceDate);
        double balanceDue = tx.getBalanceDue(effectiveFine);
        if (balanceDue <= 0.0) {
            throw new ValidationException("No outstanding fine balance for transaction " + tx.getId() + ".");
        }
        if (amount > balanceDue + 0.001) {
            throw new ValidationException(
                    "Payment (" + InputValidator.formatCurrency(amount)
                            + ") exceeds balance due (" + InputValidator.formatCurrency(balanceDue) + ").");
        }

        Transaction backup = copyTransaction(tx);
        tx.addFinePayment(amount, effectiveFine);
        try {
            storage.saveTransactions(transactions);
        } catch (StorageException ex) {
            transactions.put(tx.getId().toUpperCase(Locale.ROOT), backup);
            throw ex;
        }
        return tx;
    }

    public Transaction getTransactionById(String id) throws RecordNotFoundException {
        if (id == null || id.trim().isEmpty()) {
            throw new RecordNotFoundException("Transaction ID is required.");
        }
        Transaction tx = transactions.get(id.trim().toUpperCase(Locale.ROOT));
        if (tx == null) {
            throw new RecordNotFoundException("Transaction not found with ID: " + id.trim());
        }
        return tx;
    }

    public ArrayList<Transaction> getAllTransactions() {
        ArrayList<Transaction> list = new ArrayList<>(transactions.values());
        list.sort(Comparator.comparing(Transaction::getCheckoutDate).reversed()
                .thenComparing(Transaction::getId, Comparator.reverseOrder()));
        return list;
    }

    public ArrayList<Transaction> getActiveTransactions() {
        ArrayList<Transaction> list = new ArrayList<>();
        for (Transaction tx : transactions.values()) {
            if (!tx.isReturned()) {
                list.add(tx);
            }
        }
        list.sort(Comparator.comparing(Transaction::getDueDate)
                .thenComparing(Transaction::getId));
        return list;
    }

    public ArrayList<Transaction> getReturnedTransactions() {
        ArrayList<Transaction> list = new ArrayList<>();
        for (Transaction tx : transactions.values()) {
            if (tx.isReturned()) {
                list.add(tx);
            }
        }
        list.sort(Comparator.comparing(Transaction::getReturnDate, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Transaction::getId, Comparator.reverseOrder()));
        return list;
    }

    public ArrayList<Transaction> searchTransactions(String query, boolean activeOnly) {
        String q = (query == null) ? "" : query.trim().toLowerCase(Locale.ROOT);
        ArrayList<Transaction> source = activeOnly ? getActiveTransactions() : getAllTransactions();
        ArrayList<Transaction> results = new ArrayList<>();
        for (Transaction tx : source) {
            String bookTitle = resolveBookTitle(tx).toLowerCase(Locale.ROOT);
            String memberName = resolveMemberName(tx).toLowerCase(Locale.ROOT);
            if (q.isEmpty()
                    || tx.getId().toLowerCase(Locale.ROOT).contains(q)
                    || tx.getBookId().toLowerCase(Locale.ROOT).contains(q)
                    || tx.getMemberId().toLowerCase(Locale.ROOT).contains(q)
                    || bookTitle.contains(q)
                    || memberName.contains(q)) {
                results.add(tx);
            }
        }
        return results;
    }

    /**
     * Returns overdue active transactions and/or returned transactions with unpaid fines.
     */
    public ArrayList<Transaction> getOverdueAndUnpaidTransactions(LocalDate referenceDate, String mode) {
        LocalDate ref = (referenceDate != null) ? referenceDate : LocalDate.now();
        ArrayList<Transaction> results = new ArrayList<>();

        for (Transaction tx : transactions.values()) {
            boolean activeOverdue = tx.isCurrentlyOverdue(ref);
            double effectiveFine = getEffectiveFine(tx, ref);
            double balanceDue = tx.getBalanceDue(effectiveFine);
            boolean unpaidReturned = tx.isReturned() && balanceDue > 0.001;
            boolean paidOverdueReturned = tx.isReturned() && tx.getFineAmount() > 0.001;

            if ("Overdue Active".equalsIgnoreCase(mode)) {
                if (activeOverdue) {
                    results.add(tx);
                }
            } else if ("Unpaid Returned".equalsIgnoreCase(mode)) {
                if (unpaidReturned) {
                    results.add(tx);
                }
            } else if ("All with Fines".equalsIgnoreCase(mode)) {
                if (activeOverdue || unpaidReturned || paidOverdueReturned) {
                    results.add(tx);
                }
            } else {
                // Default: all requiring attention (active overdue + unpaid returned)
                if (activeOverdue || unpaidReturned) {
                    results.add(tx);
                }
            }
        }

        results.sort(Comparator.comparingLong((Transaction tx) -> tx.getOverdueDays(ref)).reversed()
                .thenComparing(Transaction::getDueDate));
        return results;
    }

    public long getOverdueDays(Transaction tx, LocalDate referenceDate) {
        if (tx == null) {
            return 0L;
        }
        return tx.getOverdueDays(referenceDate != null ? referenceDate : LocalDate.now());
    }

    public double calculateFineForDays(long overdueDays) {
        return fineCalculator.calculateFine(overdueDays);
    }

    public double getEffectiveFine(Transaction tx, LocalDate referenceDate) {
        return fineCalculator.calculateEffectiveFine(tx, referenceDate != null ? referenceDate : LocalDate.now());
    }

    public int countActiveLoansForMember(String memberId) {
        int count = 0;
        for (Transaction tx : transactions.values()) {
            if (!tx.isReturned() && tx.getMemberId().equalsIgnoreCase(memberId)) {
                count++;
            }
        }
        return count;
    }

    public int countActiveLoansForBook(String bookId) {
        int count = 0;
        for (Transaction tx : transactions.values()) {
            if (!tx.isReturned() && tx.getBookId().equalsIgnoreCase(bookId)) {
                count++;
            }
        }
        return count;
    }

    public int countOverdueLoansForMember(String memberId, LocalDate referenceDate) {
        LocalDate ref = (referenceDate != null) ? referenceDate : LocalDate.now();
        int count = 0;
        for (Transaction tx : transactions.values()) {
            if (tx.getMemberId().equalsIgnoreCase(memberId) && tx.isCurrentlyOverdue(ref)) {
                count++;
            }
        }
        return count;
    }

    public boolean hasActiveLoan(String bookId, String memberId) {
        for (Transaction tx : transactions.values()) {
            if (!tx.isReturned()
                    && tx.getBookId().equalsIgnoreCase(bookId)
                    && tx.getMemberId().equalsIgnoreCase(memberId)) {
                return true;
            }
        }
        return false;
    }

    public String resolveBookTitle(Transaction tx) {
        Book book = findBookOrNull(tx.getBookId());
        if (book != null) {
            return book.getTitle();
        }
        return tx.getBookTitleSnapshot().isEmpty()
                ? "(Deleted Book " + tx.getBookId() + ")"
                : tx.getBookTitleSnapshot() + " (Deleted)";
    }

    public String resolveMemberName(Transaction tx) {
        Member member = findMemberOrNull(tx.getMemberId());
        if (member != null) {
            return member.getName();
        }
        return tx.getMemberNameSnapshot().isEmpty()
                ? "(Deleted Member " + tx.getMemberId() + ")"
                : tx.getMemberNameSnapshot() + " (Deleted)";
    }

    public String resolveMemberContact(Transaction tx) {
        Member member = findMemberOrNull(tx.getMemberId());
        if (member == null) {
            return "N/A";
        }
        return member.getPhone() + " | " + member.getEmail();
    }

    // ==================== DASHBOARD STATISTICS ====================

    public LibraryStatistics getStatistics(LocalDate referenceDate) {
        LocalDate ref = (referenceDate != null) ? referenceDate : LocalDate.now();

        int totalBookTitles = books.size();
        int totalCopies = 0;
        int availableCopies = 0;
        int borrowedCopies = 0;
        int outOfStockTitles = 0;

        TreeMap<String, int[]> catAccum = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Book book : books.values()) {
            totalCopies += book.getTotalCopies();
            availableCopies += book.getAvailableCopies();
            borrowedCopies += book.getBorrowedCopies();
            if (book.getAvailableCopies() == 0) {
                outOfStockTitles++;
            }
            int[] counts = catAccum.computeIfAbsent(book.getCategory(), k -> new int[3]);
            counts[0] += 1;
            counts[1] += book.getTotalCopies();
            counts[2] += book.getAvailableCopies();
        }

        LinkedHashMap<String, LibraryStatistics.CategoryStat> categoryStats = new LinkedHashMap<>();
        catAccum.forEach((category, c) ->
                categoryStats.put(category, new LibraryStatistics.CategoryStat(category, c[0], c[1], c[2])));

        int totalMembers = members.size();
        int activeMembers = 0;
        int inactiveMembers = 0;
        int expiredMembers = 0;
        for (Member member : members.values()) {
            if (!member.isActive()) {
                inactiveMembers++;
            } else if (member.isExpired(ref)) {
                expiredMembers++;
            } else {
                activeMembers++;
            }
        }

        int totalTransactions = transactions.size();
        int activeCheckouts = 0;
        int returnedTransactions = 0;
        int overdueCheckouts = 0;
        int returnedUnpaidCount = 0;
        double totalAssessedFines = 0.0;
        double totalFinesCollected = 0.0;
        double totalOutstandingFines = 0.0;

        for (Transaction tx : transactions.values()) {
            double effectiveFine = getEffectiveFine(tx, ref);
            double balanceDue = tx.getBalanceDue(effectiveFine);
            totalAssessedFines += effectiveFine;
            totalFinesCollected += tx.getFinePaid();
            totalOutstandingFines += balanceDue;

            if (tx.isReturned()) {
                returnedTransactions++;
                if (balanceDue > 0.001) {
                    returnedUnpaidCount++;
                }
            } else {
                activeCheckouts++;
                if (tx.isCurrentlyOverdue(ref)) {
                    overdueCheckouts++;
                }
            }
        }

        return new LibraryStatistics(
                totalBookTitles, totalCopies, availableCopies, borrowedCopies, outOfStockTitles,
                totalMembers, activeMembers, inactiveMembers, expiredMembers,
                totalTransactions, activeCheckouts, returnedTransactions, overdueCheckouts, returnedUnpaidCount,
                fineCalculator.getDailyRate(),
                roundCurrency(totalAssessedFines),
                roundCurrency(totalFinesCollected),
                roundCurrency(totalOutstandingFines),
                categoryStats);
    }

    // ==================== CSV EXPORTS ====================

    public void exportInventoryCsv(Path targetFile) throws StorageException {
        String[] headers = {
                "Book ID", "Title", "Author", "ISBN", "Category", "Publisher",
                "Year", "Total Copies", "Available Copies", "Borrowed Copies",
                "Status", "Shelf Location", "Added Date"
        };
        List<String[]> rows = new ArrayList<>();
        for (Book b : getAllBooks()) {
            rows.add(new String[]{
                    b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCategory(),
                    b.getPublisher(), String.valueOf(b.getPublicationYear()),
                    String.valueOf(b.getTotalCopies()), String.valueOf(b.getAvailableCopies()),
                    String.valueOf(b.getBorrowedCopies()), b.getAvailabilityStatus(),
                    b.getShelfLocation(), InputValidator.formatDate(b.getCreatedDate())
            });
        }
        storage.exportCsv(targetFile, headers, rows);
    }

    public void exportMembersCsv(Path targetFile) throws StorageException {
        LocalDate today = LocalDate.now();
        String[] headers = {
                "Member ID", "Name", "Email", "Phone", "Membership Type",
                "Borrow Limit", "Loan Days", "Active Loans", "Status",
                "Membership Expiry", "Registered Date"
        };
        List<String[]> rows = new ArrayList<>();
        for (Member m : getAllMembers()) {
            rows.add(new String[]{
                    m.getId(), m.getName(), m.getEmail(), m.getPhone(),
                    m.getMemberType().getDisplayName(),
                    String.valueOf(m.getMaxBorrowLimit()),
                    String.valueOf(m.getLoanPeriodDays()),
                    String.valueOf(countActiveLoansForMember(m.getId())),
                    m.getStatusLabel(today),
                    InputValidator.formatDate(m.getMembershipExpiry()),
                    InputValidator.formatDate(m.getCreatedDate())
            });
        }
        storage.exportCsv(targetFile, headers, rows);
    }

    public void exportTransactionsCsv(Path targetFile, LocalDate referenceDate) throws StorageException {
        LocalDate ref = (referenceDate != null) ? referenceDate : LocalDate.now();
        String[] headers = {
                "Transaction ID", "Book ID", "Book Title", "Member ID", "Member Name",
                "Checkout Date", "Due Date", "Return Date", "Status",
                "Overdue Days", "Assessed Fine", "Fine Paid", "Balance Due"
        };
        List<String[]> rows = new ArrayList<>();
        for (Transaction tx : getAllTransactions()) {
            long overdueDays = getOverdueDays(tx, ref);
            double effectiveFine = getEffectiveFine(tx, ref);
            double balanceDue = tx.getBalanceDue(effectiveFine);
            String statusLabel = tx.isCurrentlyOverdue(ref) ? "Overdue" : tx.getStatus().getDisplayName();
            rows.add(new String[]{
                    tx.getId(), tx.getBookId(), resolveBookTitle(tx),
                    tx.getMemberId(), resolveMemberName(tx),
                    InputValidator.formatDate(tx.getCheckoutDate()),
                    InputValidator.formatDate(tx.getDueDate()),
                    InputValidator.formatDate(tx.getReturnDate()),
                    statusLabel,
                    String.valueOf(overdueDays),
                    String.format(Locale.ROOT, "%.2f", effectiveFine),
                    String.format(Locale.ROOT, "%.2f", tx.getFinePaid()),
                    String.format(Locale.ROOT, "%.2f", balanceDue)
            });
        }
        storage.exportCsv(targetFile, headers, rows);
    }

    public void exportOverdueCsv(Path targetFile, LocalDate referenceDate) throws StorageException {
        LocalDate ref = (referenceDate != null) ? referenceDate : LocalDate.now();
        String[] headers = {
                "Transaction ID", "Book ID", "Book Title", "Member ID", "Member Name",
                "Member Contact", "Checkout Date", "Due Date", "Return Date",
                "Overdue Days", "Daily Rate", "Total Fine", "Fine Paid", "Balance Due", "Status"
        };
        List<String[]> rows = new ArrayList<>();
        for (Transaction tx : getOverdueAndUnpaidTransactions(ref, "All Requiring Action")) {
            long overdueDays = getOverdueDays(tx, ref);
            double effectiveFine = getEffectiveFine(tx, ref);
            double balanceDue = tx.getBalanceDue(effectiveFine);
            String status = tx.isReturned() ? "Returned - Unpaid Fine" : "Overdue";
            rows.add(new String[]{
                    tx.getId(), tx.getBookId(), resolveBookTitle(tx),
                    tx.getMemberId(), resolveMemberName(tx), resolveMemberContact(tx),
                    InputValidator.formatDate(tx.getCheckoutDate()),
                    InputValidator.formatDate(tx.getDueDate()),
                    InputValidator.formatDate(tx.getReturnDate()),
                    String.valueOf(overdueDays),
                    String.format(Locale.ROOT, "%.2f", fineCalculator.getDailyRate()),
                    String.format(Locale.ROOT, "%.2f", effectiveFine),
                    String.format(Locale.ROOT, "%.2f", tx.getFinePaid()),
                    String.format(Locale.ROOT, "%.2f", balanceDue),
                    status
            });
        }
        storage.exportCsv(targetFile, headers, rows);
    }

    public Path backupData(Path destinationFolder) throws StorageException {
        saveAllToStorage();
        return storage.backupDataDirectory(destinationFolder);
    }

    // ==================== PRIVATE HELPERS ====================

    private void ensureUniqueIsbn(String isbn, String excludeBookId) throws DuplicateRecordException {
        String target = InputValidator.normalizeIsbn(isbn);
        for (Book book : books.values()) {
            if (excludeBookId != null && book.getId().equalsIgnoreCase(excludeBookId)) {
                continue;
            }
            if (InputValidator.normalizeIsbn(book.getIsbn()).equalsIgnoreCase(target)) {
                throw new DuplicateRecordException(
                        "A book with ISBN '" + isbn + "' already exists (" + book.getId() + ": " + book.getTitle() + ").");
            }
        }
    }

    private void ensureUniqueEmail(String email, String excludeMemberId) throws DuplicateRecordException {
        for (Member member : members.values()) {
            if (excludeMemberId != null && member.getId().equalsIgnoreCase(excludeMemberId)) {
                continue;
            }
            if (member.getEmail().equalsIgnoreCase(email)) {
                throw new DuplicateRecordException(
                        "A member with email '" + email + "' already exists (" + member.getId() + ": " + member.getName() + ").");
            }
        }
    }

    private String generateNextId(String prefix, Iterable<String> existingKeys) {
        int maxNum = 0;
        String dashPrefix = prefix + "-";
        for (String key : existingKeys) {
            String upper = key.toUpperCase(Locale.ROOT);
            if (upper.startsWith(dashPrefix)) {
                String suffix = upper.substring(dashPrefix.length());
                try {
                    int n = Integer.parseInt(suffix);
                    if (n > maxNum) {
                        maxNum = n;
                    }
                } catch (NumberFormatException ignored) {
                    // Skip custom non-numeric IDs
                }
            }
        }
        return String.format("%s-%04d", prefix, maxNum + 1);
    }

    private Transaction copyTransaction(Transaction tx) {
        return new Transaction(
                tx.getId(), tx.getBookId(), tx.getMemberId(),
                tx.getBookTitleSnapshot(), tx.getMemberNameSnapshot(),
                tx.getCheckoutDate(), tx.getDueDate(), tx.getReturnDate(),
                tx.getStatus(), tx.getFineAmount(), tx.getFinePaid());
    }

    private static double roundCurrency(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
