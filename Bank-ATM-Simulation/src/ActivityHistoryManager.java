import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Persistent Activity History Management System backed by a local UTF-8 log file.
 * Loads previously saved activity records on startup, appends new records immediately,
 * guarantees unique record IDs, and provides flexible filtering by type, date, and account number.
 */
public class ActivityHistoryManager {

    public static final Path DEFAULT_STORAGE_PATH = Paths.get("data", "activity_history.log");

    public static final String[] ALL_ACTIVITY_TYPES = {
            "ALL",
            ActivityRecord.TYPE_LOGIN,
            ActivityRecord.TYPE_LOGOUT,
            ActivityRecord.TYPE_REGISTRATION,
            ActivityRecord.TYPE_DEPOSIT,
            ActivityRecord.TYPE_WITHDRAWAL,
            ActivityRecord.TYPE_TRANSFER,
            ActivityRecord.TYPE_PIN_CHANGE,
            ActivityRecord.TYPE_FAILED_LOGIN
    };

    private final Path storagePath;
    private final List<ActivityRecord> records;
    private final Set<String> seenRecordIds;
    private int nextSequence;
    private String lastStorageError;

    /**
     * Creates an ActivityHistoryManager using the default local storage path (data/activity_history.log).
     */
    public ActivityHistoryManager() {
        this(DEFAULT_STORAGE_PATH);
    }

    /**
     * Creates an ActivityHistoryManager backed by the specified file path.
     *
     * @param storagePath path to the local history file
     */
    public ActivityHistoryManager(Path storagePath) {
        if (storagePath == null) {
            throw new IllegalArgumentException("Storage path cannot be null.");
        }
        this.storagePath = storagePath;
        this.records = new ArrayList<ActivityRecord>();
        this.seenRecordIds = new HashSet<String>();
        this.nextSequence = 1;
        this.lastStorageError = null;
        ensureStorageReadyAndLoad();
    }

    public Path getStoragePath() {
        return storagePath;
    }

    public String getLastStorageError() {
        return lastStorageError;
    }

    /**
     * Records a new activity entry in memory and persists it immediately to the local file.
     * Callers must never pass PINs, passwords, or other sensitive secrets into description.
     *
     * @param accountNumber related account number (or "N/A")
     * @param activityType  one of the ActivityRecord.TYPE_* constants
     * @param amount        monetary amount when applicable, or null
     * @param status        ActivityRecord.STATUS_SUCCESS or STATUS_FAILED
     * @param description   clear summary of the activity
     * @return the newly persisted ActivityRecord
     */
    public synchronized ActivityRecord log(String accountNumber, String activityType,
                                           Double amount, String status, String description) {
        String id = generateUniqueRecordId();
        ActivityRecord record = new ActivityRecord(
                id, accountNumber, activityType, amount, status, description);
        records.add(record);
        seenRecordIds.add(record.getRecordId());
        appendToDisk(record);
        return record;
    }

    /**
     * Returns all activity records ordered newest first.
     */
    public synchronized List<ActivityRecord> getAllRecords() {
        List<ActivityRecord> copy = new ArrayList<ActivityRecord>(records);
        Collections.reverse(copy);
        return Collections.unmodifiableList(copy);
    }

    /**
     * Returns filtered activity records ordered newest first.
     *
     * @param activityType  "ALL" or a specific activity type
     * @param dateFilter    "ALL", empty, or date string in yyyy-MM-dd format
     * @param accountSearch empty or partial/full account number (case-insensitive)
     * @return filtered unmodifiable list of records (newest first)
     */
    public synchronized List<ActivityRecord> filter(String activityType, String dateFilter,
                                                    String accountSearch) {
        String normalizedType = (activityType == null || activityType.trim().isEmpty())
                ? "ALL"
                : activityType.trim().toUpperCase();
        String normalizedDate = (dateFilter == null || dateFilter.trim().isEmpty()
                || "ALL".equalsIgnoreCase(dateFilter.trim()))
                ? ""
                : dateFilter.trim();
        String normalizedAccount = (accountSearch == null)
                ? ""
                : accountSearch.trim().toUpperCase();

        List<ActivityRecord> result = new ArrayList<ActivityRecord>();
        for (int i = records.size() - 1; i >= 0; i--) {
            ActivityRecord r = records.get(i);
            if (!"ALL".equals(normalizedType) && !r.getActivityType().equals(normalizedType)) {
                continue;
            }
            if (!normalizedDate.isEmpty() && !r.getFormattedDate().equals(normalizedDate)) {
                continue;
            }
            if (!normalizedAccount.isEmpty() && !r.getAccountNumber().contains(normalizedAccount)) {
                continue;
            }
            result.add(r);
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Returns distinct activity dates (yyyy-MM-dd) sorted newest first for filter dropdowns.
     */
    public synchronized List<String> getAvailableDates() {
        TreeSet<String> sorted = new TreeSet<String>(Collections.reverseOrder());
        for (ActivityRecord r : records) {
            sorted.add(r.getFormattedDate());
        }
        return new ArrayList<String>(sorted);
    }

    public synchronized int getTotalCount() {
        return records.size();
    }

    /**
     * Reloads records cleanly from disk (used by the Refresh button to pick up external/disk state).
     */
    public synchronized void reloadFromDisk() {
        records.clear();
        seenRecordIds.clear();
        nextSequence = 1;
        ensureStorageReadyAndLoad();
    }

    private String generateUniqueRecordId() {
        String candidate;
        do {
            candidate = String.format("ACT%05d", nextSequence++);
        } while (seenRecordIds.contains(candidate));
        return candidate;
    }

    private void ensureStorageReadyAndLoad() {
        try {
            Path parent = storagePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(storagePath)) {
                Files.createFile(storagePath);
                lastStorageError = null;
                return;
            }

            try (BufferedReader reader = Files.newBufferedReader(storagePath, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    ActivityRecord record = ActivityRecord.fromStorageLine(line);
                    if (record == null) {
                        continue;
                    }
                    // Prevent duplicate IDs on load
                    if (seenRecordIds.contains(record.getRecordId())) {
                        continue;
                    }
                    records.add(record);
                    seenRecordIds.add(record.getRecordId());
                    advanceSequencePast(record.getRecordId());
                }
            }
            lastStorageError = null;
        } catch (IOException e) {
            lastStorageError = "Could not read activity history file: " + e.getMessage();
        }
    }

    private void appendToDisk(ActivityRecord record) {
        try {
            Path parent = storagePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(
                    storagePath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(record.toStorageLine());
                writer.newLine();
            }
            lastStorageError = null;
        } catch (IOException e) {
            lastStorageError = "Could not save activity record: " + e.getMessage();
        }
    }

    private void advanceSequencePast(String recordId) {
        if (recordId != null && recordId.startsWith("ACT") && recordId.length() > 3) {
            try {
                int numeric = Integer.parseInt(recordId.substring(3));
                if (numeric >= nextSequence) {
                    nextSequence = numeric + 1;
                }
            } catch (NumberFormatException ignored) {
                // Ignore custom/non-numeric ID suffix
            }
        }
    }
}
