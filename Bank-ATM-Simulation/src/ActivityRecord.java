import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Immutable audit record representing a single user or system activity
 * (login, logout, registration, deposit, withdrawal, transfer, PIN change, or failed login).
 * Never stores PINs, passwords, or sensitive credentials.
 */
public class ActivityRecord {

    // Standardized activity type constants
    public static final String TYPE_LOGIN        = "LOGIN";
    public static final String TYPE_LOGOUT       = "LOGOUT";
    public static final String TYPE_REGISTRATION = "REGISTRATION";
    public static final String TYPE_DEPOSIT      = "DEPOSIT";
    public static final String TYPE_WITHDRAWAL   = "WITHDRAWAL";
    public static final String TYPE_TRANSFER     = "TRANSFER";
    public static final String TYPE_PIN_CHANGE   = "PIN_CHANGE";
    public static final String TYPE_FAILED_LOGIN = "FAILED_LOGIN";

    // Standardized status constants
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED  = "FAILED";

    public static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final String recordId;
    private final LocalDateTime timestamp;
    private final String accountNumber;
    private final String activityType;
    private final Double amount;
    private final String status;
    private final String description;

    /**
     * Constructs an ActivityRecord stamped with the current date and time.
     *
     * @param recordId      unique record identifier (e.g., ACT00001)
     * @param accountNumber related account number (or "N/A" if not applicable)
     * @param activityType  standardized activity category
     * @param amount        monetary amount if applicable, or null
     * @param status        SUCCESS or FAILED
     * @param description   clear human-readable summary (must never include PINs)
     */
    public ActivityRecord(String recordId, String accountNumber, String activityType,
                          Double amount, String status, String description) {
        this(recordId, LocalDateTime.now(), accountNumber, activityType, amount, status, description);
    }

    /**
     * Constructs an ActivityRecord with an explicit timestamp (used when loading from disk).
     */
    public ActivityRecord(String recordId, LocalDateTime timestamp, String accountNumber,
                          String activityType, Double amount, String status, String description) {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new IllegalArgumentException("Record ID cannot be empty.");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp cannot be null.");
        }
        if (activityType == null || activityType.trim().isEmpty()) {
            throw new IllegalArgumentException("Activity type cannot be empty.");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Activity status cannot be empty.");
        }

        Double normalizedAmount = null;
        if (amount != null && !Double.isNaN(amount.doubleValue()) && !Double.isInfinite(amount.doubleValue())) {
            normalizedAmount = Double.valueOf(BankAccount.roundCurrency(amount.doubleValue()));
        }

        this.recordId = recordId.trim().toUpperCase();
        this.timestamp = timestamp;
        this.accountNumber = (accountNumber == null || accountNumber.trim().isEmpty())
                ? "N/A"
                : accountNumber.trim().toUpperCase();
        this.activityType = activityType.trim().toUpperCase();
        this.amount = normalizedAmount;
        this.status = status.trim().toUpperCase();
        this.description = (description == null) ? "" : description.trim();
    }

    public String getRecordId() {
        return recordId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(TIMESTAMP_FORMATTER);
    }

    public LocalDate getDate() {
        return timestamp.toLocalDate();
    }

    public String getFormattedDate() {
        return timestamp.format(DATE_FORMATTER);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getActivityType() {
        return activityType;
    }

    public Double getAmount() {
        return amount;
    }

    public String getFormattedAmount() {
        return (amount == null) ? "-" : BankAccount.formatCurrency(amount.doubleValue());
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Serializes this record to a single escaped pipe-delimited line for file persistence.
     */
    public String toStorageLine() {
        String amountToken = (amount == null) ? "" : String.format("%.2f", amount.doubleValue());
        return escape(recordId) + "|"
                + escape(getFormattedTimestamp()) + "|"
                + escape(accountNumber) + "|"
                + escape(activityType) + "|"
                + escape(amountToken) + "|"
                + escape(status) + "|"
                + escape(description);
    }

    /**
     * Parses a persisted pipe-delimited line back into an ActivityRecord.
     *
     * @param line raw line read from the history file
     * @return parsed ActivityRecord, or null if the line is empty or malformed
     */
    public static ActivityRecord fromStorageLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = splitEscaped(line);
        if (parts.length < 7) {
            return null;
        }
        try {
            String id = unescape(parts[0]);
            LocalDateTime ts = LocalDateTime.parse(unescape(parts[1]), TIMESTAMP_FORMATTER);
            String acc = unescape(parts[2]);
            String type = unescape(parts[3]);
            String amtRaw = unescape(parts[4]).trim();
            Double amt = amtRaw.isEmpty() ? null : Double.valueOf(Double.parseDouble(amtRaw));
            String st = unescape(parts[5]);
            String desc = unescape(parts[6]);
            return new ActivityRecord(id, ts, acc, type, amt, st, desc);
        } catch (DateTimeParseException e) {
            return null;
        } catch (NumberFormatException e) {
            return null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '|') {
                sb.append("\\|");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String unescape(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        boolean escaping = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (escaping) {
                if (c == 'n') {
                    sb.append('\n');
                } else if (c == 'r') {
                    sb.append('\r');
                } else {
                    sb.append(c);
                }
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else {
                sb.append(c);
            }
        }
        if (escaping) {
            sb.append('\\');
        }
        return sb.toString();
    }

    private static String[] splitEscaped(String line) {
        java.util.List<String> tokens = new java.util.ArrayList<String>(7);
        StringBuilder current = new StringBuilder();
        boolean escaping = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                current.append('\\').append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '|') {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (escaping) {
            current.append('\\');
        }
        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }
}
