package library.storage;

import library.exception.StorageException;
import library.model.Book;
import library.model.Member;
import library.model.Transaction;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;

/**
 * Storage contract abstracting persistence away from business logic.
 */
public interface DataStorage {
    Path getDataDirectory();

    void initializeStorage() throws StorageException;

    HashMap<String, Book> loadBooks() throws StorageException;

    void saveBooks(HashMap<String, Book> books) throws StorageException;

    HashMap<String, Member> loadMembers() throws StorageException;

    void saveMembers(HashMap<String, Member> members) throws StorageException;

    HashMap<String, Transaction> loadTransactions() throws StorageException;

    void saveTransactions(HashMap<String, Transaction> transactions) throws StorageException;

    double loadDailyFineRate(double defaultRate) throws StorageException;

    void saveDailyFineRate(double rate) throws StorageException;

    boolean loadSampleDataFlag() throws StorageException;

    void saveSampleDataFlag(boolean isSampleData) throws StorageException;

    void exportCsv(Path targetFile, String[] headers, List<String[]> rows) throws StorageException;

    Path backupDataDirectory(Path destinationFolder) throws StorageException;
}
