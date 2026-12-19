import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract base class representing a generic bank account.
 * Demonstrates abstraction, encapsulation, inheritance, and polymorphism.
 */
public abstract class BankAccount {

    /** Maximum allowed single deposit, withdrawal, opening deposit, or overdraft limit. */
    public static final double MAX_ALLOWED_AMOUNT = 1_000_000_000.00;

    private final String accountNumber;
    private final Customer customer;
    private double balance;
    private final LocalDate createdDate;
    private final List<Transaction> transactions;
    private int transactionCounter;

    /**
     * Initializes a new bank account with an optional opening balance.
     *
     * @param accountNumber  unique account number
     * @param customer       account holder
     * @param initialDeposit opening deposit (must be >= 0)
     */
    protected BankAccount(String accountNumber, Customer customer, double initialDeposit) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (Double.isNaN(initialDeposit) || Double.isInfinite(initialDeposit) || initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }
        if (initialDeposit > MAX_ALLOWED_AMOUNT) {
            throw new IllegalArgumentException(
                    "Initial deposit cannot exceed " + formatCurrency(MAX_ALLOWED_AMOUNT) + ".");
        }

        this.accountNumber = accountNumber.trim().toUpperCase();
        this.customer = customer;
        this.balance = roundCurrency(initialDeposit);
        this.createdDate = LocalDate.now();
        this.transactions = new ArrayList<Transaction>();
        this.transactionCounter = 1;

        if (this.balance > 0) {
            recordTransaction("DEPOSIT", this.balance, "Initial opening deposit");
        }
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getBalance() {
        return balance;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    /**
     * Returns an unmodifiable view of the account's transaction history.
     *
     * @return list of transactions in chronological order
     */
    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactions);
    }

    /**
     * Verifies the account holder's PIN before sensitive ATM operations.
     *
     * @param enteredPin PIN supplied by the user
     * @throws InvalidPINException if the PIN is invalid, incorrect, or the account is locked
     */
    public void verifyPin(String enteredPin) throws InvalidPINException {
        customer.verifyPin(enteredPin);
    }

    /**
     * Changes the account holder's PIN after verifying the current PIN.
     *
     * @param oldPin current 4-digit PIN
     * @param newPin new 4-digit PIN
     * @throws InvalidPINException      if oldPin is invalid, incorrect, or the account is locked
     * @throws IllegalArgumentException if newPin is invalid or matches oldPin
     */
    public void changePin(String oldPin, String newPin) throws InvalidPINException {
        customer.changePin(oldPin, newPin);
    }

    /**
     * Returns the maximum amount currently available to withdraw or transfer.
     * Subclasses with overdraft support override this method.
     *
     * @return available balance (default: current balance)
     */
    public double getAvailableFunds() {
        return getBalance();
    }

    /**
     * Transfers a positive monetary amount from this account to another account atomically.
     *
     * @param recipient target bank account
     * @param amount    amount to transfer (must be > 0)
     * @throws InsufficientFundsException if available funds are insufficient
     * @throws IllegalArgumentException   if recipient is null, same account, or amount invalid
     */
    public void transferTo(BankAccount recipient, double amount) throws InsufficientFundsException {
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient account cannot be null.");
        }
        if (this.accountNumber.equals(recipient.getAccountNumber())) {
            throw new IllegalArgumentException("Cannot transfer money to the same account.");
        }

        double validatedAmount = validatePositiveAmount(amount, "Transfer");
        double available = getAvailableFunds();

        if (validatedAmount > available) {
            throw new InsufficientFundsException(
                    String.format(
                            "Insufficient funds for transfer. Requested: %s, Available: %s.",
                            formatCurrency(validatedAmount), formatCurrency(available)),
                    validatedAmount,
                    available);
        }

        double newSourceBalance = roundCurrency(this.balance - validatedAmount);
        this.balance = newSourceBalance;

        String outDescription = (newSourceBalance < 0)
                ? "Transfer to " + recipient.getAccountNumber()
                        + " (overdraft used: " + formatCurrency(Math.abs(newSourceBalance)) + ")"
                : "Transfer to " + recipient.getAccountNumber();
        recordTransaction("TRANSFER OUT", validatedAmount, outDescription);

        recipient.receiveTransfer(validatedAmount, this.accountNumber);
    }

    /**
     * Credits an incoming transfer from another account and records the transaction.
     *
     * @param amount            positive transfer amount
     * @param fromAccountNumber sender's account number
     */
    protected final void receiveTransfer(double amount, String fromAccountNumber) {
        this.balance = roundCurrency(this.balance + amount);
        recordTransaction("TRANSFER IN", amount, "Transfer from " + fromAccountNumber);
    }

    /**
     * Deposits a positive monetary amount into this account.
     *
     * @param amount amount to deposit (must be > 0)
     * @throws IllegalArgumentException if amount is zero, negative, NaN, or infinite
     */
    public void deposit(double amount) {
        double validatedAmount = validatePositiveAmount(amount, "Deposit");
        this.balance = roundCurrency(this.balance + validatedAmount);
        recordTransaction("DEPOSIT", validatedAmount, "Cash deposit");
    }

    /**
     * Withdraws money according to the concrete account type's rules.
     *
     * @param amount amount to withdraw (must be > 0)
     * @throws InsufficientFundsException if funds (plus any overdraft limit) are insufficient
     */
    public abstract void withdraw(double amount) throws InsufficientFundsException;

    /**
     * Returns a human-readable label for the account type.
     *
     * @return account type name
     */
    public abstract String getAccountType();

    /**
     * Returns formatted account-type-specific details (e.g., overdraft limit or interest rate).
     *
     * @return multi-line detail string
     */
    public abstract String getAccountSpecificDetails();

    /**
     * Validates that an amount is finite and strictly greater than zero.
     *
     * @param amount    amount to check
     * @param operation operation name for error messages
     * @return rounded currency amount
     */
    protected double validatePositiveAmount(double amount, String operation) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(operation + " amount must be greater than $0.00.");
        }
        if (amount > MAX_ALLOWED_AMOUNT) {
            throw new IllegalArgumentException(
                    operation + " amount cannot exceed " + formatCurrency(MAX_ALLOWED_AMOUNT) + ".");
        }
        double rounded = roundCurrency(amount);
        if (rounded <= 0) {
            throw new IllegalArgumentException(operation + " amount must be at least $0.01.");
        }
        return rounded;
    }

    /**
     * Updates the account balance to a new rounded currency value.
     *
     * @param newBalance updated balance
     */
    protected void setBalance(double newBalance) {
        this.balance = roundCurrency(newBalance);
    }

    /**
     * Records a transaction in the account's history log.
     *
     * @param type        transaction type label
     * @param amount      transaction amount
     * @param description brief description
     */
    protected final void recordTransaction(String type, double amount, String description) {
        String transactionId = String.format("TXN%04d", transactionCounter++);
        Transaction transaction = new Transaction(transactionId, type, amount, balance, description);
        transactions.add(transaction);
    }

    /**
     * Rounds a finite monetary value to two decimal places using HALF_UP rounding.
     *
     * @param value raw double amount
     * @return value rounded to 2 decimal places
     */
    protected static double roundCurrency(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("Monetary amount must be a finite number.");
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Formats a monetary amount cleanly with a leading minus sign for negative balances.
     *
     * @param amount amount to format
     * @return formatted string such as "$100.00" or "-$300.00"
     */
    public static String formatCurrency(double amount) {
        double rounded = roundCurrency(amount);
        if (rounded < 0) {
            return String.format("-$%.2f", Math.abs(rounded));
        }
        return String.format("$%.2f", rounded);
    }

    /**
     * Returns a formatted summary of the account and account holder details.
     *
     * @return formatted account details string
     */
    public String getFormattedDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Account Number : ").append(accountNumber).append(System.lineSeparator());
        sb.append("Account Type   : ").append(getAccountType()).append(System.lineSeparator());
        sb.append("Customer ID    : ").append(customer.getCustomerId()).append(System.lineSeparator());
        sb.append("Account Holder : ").append(customer.getName()).append(System.lineSeparator());
        sb.append("Opened Date    : ").append(createdDate).append(System.lineSeparator());
        sb.append("Account Status : ").append(customer.isLocked() ? "LOCKED" : "ACTIVE").append(System.lineSeparator());
        sb.append("Current Balance: ").append(formatCurrency(balance)).append(System.lineSeparator());
        sb.append(getAccountSpecificDetails());
        return sb.toString();
    }
}
