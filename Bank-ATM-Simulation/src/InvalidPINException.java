/**
 * Custom checked exception thrown when a PIN is invalid, incorrect,
 * or when an account is locked after too many failed PIN attempts.
 */
public class InvalidPINException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int remainingAttempts;
    private final boolean accountLocked;

    /**
     * Constructs an InvalidPINException with a detail message.
     *
     * @param message descriptive error message
     */
    public InvalidPINException(String message) {
        super(message);
        this.remainingAttempts = -1;
        this.accountLocked = false;
    }

    /**
     * Constructs an InvalidPINException with failed-attempt tracking details.
     *
     * @param message           descriptive error message
     * @param remainingAttempts number of attempts left before lockout
     * @param accountLocked     true if the account has been locked
     */
    public InvalidPINException(String message, int remainingAttempts, boolean accountLocked) {
        super(message);
        this.remainingAttempts = remainingAttempts;
        this.accountLocked = accountLocked;
    }

    public int getRemainingAttempts() {
        return remainingAttempts;
    }

    public boolean isAccountLocked() {
        return accountLocked;
    }
}
