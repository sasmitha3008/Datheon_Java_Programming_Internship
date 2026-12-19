/**
 * Custom checked exception thrown when a withdrawal cannot be completed
 * due to insufficient funds (or exceeding the allowed overdraft limit).
 */
public class InsufficientFundsException extends Exception {

    private static final long serialVersionUID = 1L;

    private final double requestedAmount;
    private final double availableAmount;

    /**
     * Constructs an InsufficientFundsException with a detail message.
     *
     * @param message descriptive error message
     */
    public InsufficientFundsException(String message) {
        super(message);
        this.requestedAmount = 0.0;
        this.availableAmount = 0.0;
    }

    /**
     * Constructs an InsufficientFundsException with context about the failed withdrawal.
     *
     * @param message         descriptive error message
     * @param requestedAmount amount the user attempted to withdraw
     * @param availableAmount maximum amount currently available to withdraw
     */
    public InsufficientFundsException(String message, double requestedAmount, double availableAmount) {
        super(message);
        this.requestedAmount = requestedAmount;
        this.availableAmount = availableAmount;
    }

    public double getRequestedAmount() {
        return requestedAmount;
    }

    public double getAvailableAmount() {
        return availableAmount;
    }
}
