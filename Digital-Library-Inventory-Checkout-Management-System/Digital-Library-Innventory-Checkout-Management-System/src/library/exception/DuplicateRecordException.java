package library.exception;

/**
 * Thrown when attempting to create or update a record with a duplicate unique key.
 */
public class DuplicateRecordException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public DuplicateRecordException(String message) {
        super(message);
    }
}
