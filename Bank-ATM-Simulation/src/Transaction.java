import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single financial transaction (deposit, withdrawal, or interest credit)
 * associated with a bank account.
 */
public class Transaction {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String transactionId;
    private final LocalDateTime timestamp;
    private final String type;
    private final double amount;
    private final double balanceAfter;
    private final String description;

    /**
     * Constructs a new Transaction record.
     *
     * @param transactionId unique identifier for this transaction
     * @param type          transaction category (e.g., DEPOSIT, WITHDRAWAL, INTEREST)
     * @param amount        positive transaction amount
     * @param balanceAfter  account balance immediately after the transaction
     * @param description   short summary of the transaction
     */
    public Transaction(String transactionId, String type, double amount,
                       double balanceAfter, String description) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be empty.");
        }
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction type cannot be empty.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Transaction amount must be a finite non-negative number.");
        }
        if (Double.isNaN(balanceAfter) || Double.isInfinite(balanceAfter)) {
            throw new IllegalArgumentException("Transaction balance must be a finite number.");
        }

        this.transactionId = transactionId.trim();
        this.timestamp = LocalDateTime.now();
        this.type = type.trim().toUpperCase();
        this.amount = BankAccount.roundCurrency(amount);
        this.balanceAfter = BankAccount.roundCurrency(balanceAfter);
        this.description = (description == null) ? "" : description.trim();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(DATE_FORMATTER);
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-19s | %-11s | %10s | %11s | %s",
                transactionId,
                getFormattedTimestamp(),
                type,
                BankAccount.formatCurrency(amount),
                BankAccount.formatCurrency(balanceAfter),
                description);
    }
}
