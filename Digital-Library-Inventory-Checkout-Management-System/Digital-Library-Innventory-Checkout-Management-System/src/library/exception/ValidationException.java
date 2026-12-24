package library.exception;

/**
 * Thrown when user input or entity data fails validation rules.
 */
public class ValidationException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
