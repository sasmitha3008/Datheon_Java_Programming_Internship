package library.exception;

/**
 * Thrown when a requested book, member, or transaction cannot be found.
 */
public class RecordNotFoundException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String message) {
        super(message);
    }
}
