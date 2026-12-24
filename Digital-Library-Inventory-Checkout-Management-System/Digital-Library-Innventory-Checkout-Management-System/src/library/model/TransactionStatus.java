package library.model;

/**
 * Lifecycle state of a book checkout transaction.
 */
public enum TransactionStatus {
    CHECKED_OUT("Checked Out"),
    RETURNED("Returned");

    private final String displayName;

    TransactionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static TransactionStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction status cannot be empty.");
        }
        String normalized = value.trim().toUpperCase();
        for (TransactionStatus status : values()) {
            if (status.name().equals(normalized) || status.displayName.equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown transaction status: " + value);
    }
}
