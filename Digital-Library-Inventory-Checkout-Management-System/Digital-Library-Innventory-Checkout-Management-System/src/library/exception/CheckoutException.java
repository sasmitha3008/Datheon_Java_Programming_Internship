package library.exception;

/**
 * Thrown when a checkout, return, or restricted deletion rule is violated.
 */
public class CheckoutException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public CheckoutException(String message) {
        super(message);
    }
}
