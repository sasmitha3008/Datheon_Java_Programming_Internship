package library.storage;

import library.exception.LibraryException;
import library.model.Book;
import library.model.Member;
import library.model.MemberType;
import library.model.Transaction;
import library.model.TransactionStatus;

import java.time.LocalDate;
import java.util.HashMap;

/**
 * Provides realistic, internally consistent demonstration sample data.
 * Never overwrites existing user records: only populates when all CSV datasets are empty.
 */
public final class SampleDataLoader {
    public static final String DEMO_TAG = "Demonstration sample records (BK-0001–BK-0010, MB-0001–MB-0005, TX-0001–TX-0008)";

    private SampleDataLoader() {
    }

    /**
     * Loads the demonstration dataset into storage only if books, members, and transactions are all empty.
     *
     * @return true if sample data was loaded; false if existing records were preserved.
     */
    public static boolean loadIfEmpty(DataStorage storage, LocalDate referenceDate) throws LibraryException {
        storage.initializeStorage();
        HashMap<String, Book> existingBooks = storage.loadBooks();
        HashMap<String, Member> existingMembers = storage.loadMembers();
        HashMap<String, Transaction> existingTransactions = storage.loadTransactions();

        if (!existingBooks.isEmpty() || !existingMembers.isEmpty() || !existingTransactions.isEmpty()) {
            return false;
        }

        LocalDate today = (referenceDate != null) ? referenceDate : LocalDate.now();
        HashMap<String, Book> books = buildSampleBooks(today);
        HashMap<String, Member> members = buildSampleMembers(today);
        HashMap<String, Transaction> transactions = buildSampleTransactions(today);

        storage.saveBooks(books);
        storage.saveMembers(members);
        storage.saveTransactions(transactions);
        storage.saveDailyFineRate(1.00);
        storage.saveSampleDataFlag(true);
        return true;
    }

    public static HashMap<String, Book> buildSampleBooks(LocalDate today) {
        HashMap<String, Book> books = new HashMap<>();
        putBook(books, new Book("BK-0001", "Clean Code", "Robert C. Martin", "978-0-13-235088-4",
                "Software Engineering", "Prentice Hall", 2008, 4, 3, "SE-A1", today.minusDays(120)));
        putBook(books, new Book("BK-0002", "Introduction to Algorithms", "Thomas H. Cormen", "978-0-262-03384-8",
                "Computer Science", "MIT Press", 2009, 3, 2, "CS-B2", today.minusDays(115)));
        putBook(books, new Book("BK-0003", "The Pragmatic Programmer", "David Thomas & Andrew Hunt", "978-0-13-595705-9",
                "Software Engineering", "Addison-Wesley", 2019, 3, 2, "SE-A2", today.minusDays(110)));
        putBook(books, new Book("BK-0004", "Database System Concepts", "Abraham Silberschatz", "978-0-07-802215-9",
                "Databases", "McGraw-Hill", 2019, 2, 1, "DB-C1", today.minusDays(105)));
        putBook(books, new Book("BK-0005", "Artificial Intelligence: A Modern Approach", "Stuart Russell & Peter Norvig", "978-0-13-461099-3",
                "Artificial Intelligence", "Pearson", 2020, 3, 3, "AI-D1", today.minusDays(100)));
        putBook(books, new Book("BK-0006", "Computer Networking: A Top-Down Approach", "James Kurose & Keith Ross", "978-0-13-359414-0",
                "Networking", "Pearson", 2017, 2, 1, "NW-E1", today.minusDays(95)));
        putBook(books, new Book("BK-0007", "Operating System Concepts", "Abraham Silberschatz", "978-1-119-80036-1",
                "Operating Systems", "Wiley", 2018, 3, 3, "OS-F2", today.minusDays(90)));
        putBook(books, new Book("BK-0008", "Designing Data-Intensive Applications", "Martin Kleppmann", "978-1-4493-7332-0",
                "Databases", "O'Reilly Media", 2017, 2, 2, "DB-C3", today.minusDays(85)));
        putBook(books, new Book("BK-0009", "Atomic Habits", "James Clear", "978-0-7352-1129-2",
                "Self-Development", "Avery", 2018, 4, 4, "SD-G1", today.minusDays(80)));
        putBook(books, new Book("BK-0010", "The Art of Electronics", "Paul Horowitz & Winfield Hill", "978-0-521-80926-9",
                "Electrical Engineering", "Cambridge Univ. Press", 2015, 2, 2, "EE-H1", today.minusDays(75)));
        return books;
    }

    public static HashMap<String, Member> buildSampleMembers(LocalDate today) {
        HashMap<String, Member> members = new HashMap<>();
        putMember(members, new Member("MB-0001", "Aarav Patel", "aarav.patel@example.edu", "+1 555-0101",
                MemberType.STUDENT, today.plusMonths(8), true, today.minusDays(114)));
        putMember(members, new Member("MB-0002", "Maya Fernando", "maya.fernando@example.edu", "+1 555-0102",
                MemberType.FACULTY, today.plusMonths(12), true, today.minusDays(192)));
        putMember(members, new Member("MB-0003", "Daniel Perera", "daniel.perera@example.com", "+1 555-0103",
                MemberType.STANDARD, today.plusMonths(6), true, today.minusDays(75)));
        putMember(members, new Member("MB-0004", "Sophia Nguyen", "sophia.nguyen@example.com", "+1 555-0104",
                MemberType.PREMIUM, today.plusMonths(11), true, today.minusDays(126)));
        putMember(members, new Member("MB-0005", "Ethan Brooks", "ethan.brooks@example.edu", "+1 555-0105",
                MemberType.STUDENT, today.plusMonths(9), true, today.minusDays(103)));
        return members;
    }

    public static HashMap<String, Transaction> buildSampleTransactions(LocalDate today) {
        HashMap<String, Transaction> txs = new HashMap<>();

        // 3 completed return records (returned on time)
        putTx(txs, new Transaction(
                "TX-0001", "BK-0008", "MB-0001",
                "Designing Data-Intensive Applications", "Aarav Patel",
                today.minusDays(53), today.minusDays(32), today.minusDays(34),
                TransactionStatus.RETURNED, 0.00, 0.00));
        putTx(txs, new Transaction(
                "TX-0002", "BK-0009", "MB-0004",
                "Atomic Habits", "Sophia Nguyen",
                today.minusDays(49), today.minusDays(21), today.minusDays(23),
                TransactionStatus.RETURNED, 0.00, 0.00));
        putTx(txs, new Transaction(
                "TX-0003", "BK-0010", "MB-0002",
                "The Art of Electronics", "Maya Fernando",
                today.minusDays(65), today.minusDays(35), today.minusDays(36),
                TransactionStatus.RETURNED, 0.00, 0.00));

        // 3 active on-time checkout records
        putTx(txs, new Transaction(
                "TX-0004", "BK-0001", "MB-0001",
                "Clean Code", "Aarav Patel",
                today.minusDays(10), today.plusDays(11), null,
                TransactionStatus.CHECKED_OUT, 0.00, 0.00));
        putTx(txs, new Transaction(
                "TX-0005", "BK-0003", "MB-0002",
                "The Pragmatic Programmer", "Maya Fernando",
                today.minusDays(14), today.plusDays(16), null,
                TransactionStatus.CHECKED_OUT, 0.00, 0.00));
        putTx(txs, new Transaction(
                "TX-0006", "BK-0006", "MB-0004",
                "Computer Networking: A Top-Down Approach", "Sophia Nguyen",
                today.minusDays(8), today.plusDays(20), null,
                TransactionStatus.CHECKED_OUT, 0.00, 0.00));

        // 2 active overdue records (7 days overdue and 4 days overdue)
        putTx(txs, new Transaction(
                "TX-0007", "BK-0002", "MB-0003",
                "Introduction to Algorithms", "Daniel Perera",
                today.minusDays(21), today.minusDays(7), null,
                TransactionStatus.CHECKED_OUT, 0.00, 0.00));
        putTx(txs, new Transaction(
                "TX-0008", "BK-0004", "MB-0005",
                "Database System Concepts", "Ethan Brooks",
                today.minusDays(25), today.minusDays(4), null,
                TransactionStatus.CHECKED_OUT, 0.00, 0.00));

        return txs;
    }

    private static void putBook(HashMap<String, Book> map, Book book) {
        map.put(book.getId().toUpperCase(), book);
    }

    private static void putMember(HashMap<String, Member> map, Member member) {
        map.put(member.getId().toUpperCase(), member);
    }

    private static void putTx(HashMap<String, Transaction> map, Transaction tx) {
        map.put(tx.getId().toUpperCase(), tx);
    }
}
