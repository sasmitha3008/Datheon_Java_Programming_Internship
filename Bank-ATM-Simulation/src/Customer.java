/**
 * Represents a bank customer with encapsulated personal details and secure PIN verification.
 * Tracks consecutive invalid PIN attempts and locks access after MAX_PIN_ATTEMPTS failures.
 */
public class Customer {

    public static final int MAX_PIN_ATTEMPTS = 3;

    private final String customerId;
    private String name;
    private String pin;
    private int failedPinAttempts;
    private boolean locked;

    /**
     * Constructs a new Customer with validated details.
     *
     * @param customerId unique customer identifier
     * @param name       customer's full name
     * @param pin        4-digit numeric PIN
     */
    public Customer(String customerId, String name, String pin) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        this.customerId = customerId.trim();
        this.name = validateName(name);
        this.pin = validatePin(pin);
        this.failedPinAttempts = 0;
        this.locked = false;
    }

    /**
     * Validates whether a PIN string matches the required 4-digit numeric format.
     *
     * @param pin candidate PIN string
     * @return true if valid, false otherwise
     */
    public static boolean isValidPinFormat(String pin) {
        return pin != null && pin.matches("\\d{4}");
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public void setPin(String pin) {
        this.pin = validatePin(pin);
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        String trimmed = name.trim();
        if (!trimmed.matches(".*\\p{L}.*")) {
            throw new IllegalArgumentException("Customer name must contain at least one letter.");
        }
        return trimmed;
    }

    private static String validatePin(String pin) {
        if (!isValidPinFormat(pin)) {
            throw new IllegalArgumentException("PIN must be exactly 4 numeric digits.");
        }
        return pin;
    }

    public int getFailedPinAttempts() {
        return failedPinAttempts;
    }

    public boolean isLocked() {
        return locked;
    }

    /**
     * Verifies the supplied PIN against the stored PIN.
     * Resets failed attempts on success and locks access after MAX_PIN_ATTEMPTS failures.
     *
     * @param enteredPin PIN supplied by the user
     * @throws InvalidPINException if the account is locked or the PIN is invalid/incorrect
     */
    public void verifyPin(String enteredPin) throws InvalidPINException {
        if (locked) {
            throw new InvalidPINException(
                    "Account access is locked due to " + MAX_PIN_ATTEMPTS
                            + " consecutive invalid PIN attempts. Please contact bank support.",
                    0,
                    true);
        }

        if (!isValidPinFormat(enteredPin)) {
            handleFailedAttempt("Invalid PIN format. PIN must be exactly 4 numeric digits.");
        }

        if (!this.pin.equals(enteredPin)) {
            handleFailedAttempt("Incorrect PIN.");
        }

        this.failedPinAttempts = 0;
    }

    /**
     * Changes the customer's PIN after verifying the existing PIN.
     *
     * @param oldPin current 4-digit PIN
     * @param newPin new 4-digit PIN (must differ from oldPin)
     * @throws InvalidPINException      if oldPin is invalid, incorrect, or the account is locked
     * @throws IllegalArgumentException if newPin is invalid or identical to oldPin
     */
    public void changePin(String oldPin, String newPin) throws InvalidPINException {
        verifyPin(oldPin);
        String validatedNewPin = validatePin(newPin);
        if (this.pin.equals(validatedNewPin)) {
            throw new IllegalArgumentException("New PIN must be different from your current PIN.");
        }
        this.pin = validatedNewPin;
    }

    private void handleFailedAttempt(String reason) throws InvalidPINException {
        failedPinAttempts++;
        int remaining = MAX_PIN_ATTEMPTS - failedPinAttempts;

        if (remaining <= 0) {
            locked = true;
            throw new InvalidPINException(
                    reason + " Maximum attempts reached. Account access has been locked.",
                    0,
                    true);
        }

        throw new InvalidPINException(
                reason + " Attempts remaining: " + remaining + ".",
                remaining,
                false);
    }

    @Override
    public String toString() {
        return "Customer ID: " + customerId
                + " | Name: " + name
                + " | Status: " + (locked ? "LOCKED" : "ACTIVE");
    }
}
