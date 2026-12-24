package library.exception;

/**
 * Thrown when CSV persistence operations (load, save, export) fail.
 */
public class StorageException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
