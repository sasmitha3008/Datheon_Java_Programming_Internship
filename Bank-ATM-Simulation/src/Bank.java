import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Central bank repository that manages customer registration, unique account number
 * generation, account lookup, and PIN authentication.
 */
public class Bank {

    private static final String ACCOUNT_PREFIX = "ACC";

    private final Map<String, BankAccount> accounts;
    private final Set<String> registeredCustomerIds;
    private int nextAccountSequence;

    /**
     * Constructs an empty Bank system ready to register accounts.
     */
    public Bank() {
        this.accounts = new LinkedHashMap<String, BankAccount>();
        this.registeredCustomerIds = new HashSet<String>();
        this.nextAccountSequence = 100001;
    }

    /**
     * Generates a guaranteed unique account number.
     *
     * @return unique account number (e.g., ACC100001)
     */
    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            accountNumber = ACCOUNT_PREFIX + nextAccountSequence++;
        } while (accounts.containsKey(accountNumber));
        return accountNumber;
    }

    /**
     * Returns the next suggested unique account number without reserving it.
     *
     * @return next unused account number (e.g., ACC100001)
     */
    public String peekNextAccountNumber() {
        int candidate = nextAccountSequence;
        while (accounts.containsKey(ACCOUNT_PREFIX + candidate)) {
            candidate++;
        }
        return ACCOUNT_PREFIX + candidate;
    }

    /**
     * Validates whether an account number matches the allowed format.
     *
     * @param accountNumber candidate account number
     * @return true if valid format (4-20 alphanumeric/dash characters)
     */
    public static boolean isValidAccountNumberFormat(String accountNumber) {
        return accountNumber != null && accountNumber.trim().matches("[A-Za-z0-9-]{4,20}");
    }

    /**
     * Checks whether an account number has already been registered.
     *
     * @param accountNumber candidate account number
     * @return true if already taken
     */
    public boolean isAccountNumberTaken(String accountNumber) {
        if (accountNumber == null) {
            return false;
        }
        return accounts.containsKey(accountNumber.trim().toUpperCase());
    }

    /**
     * Checks whether a customer ID has already been registered.
     *
     * @param customerId candidate customer ID
     * @return true if already registered
     */
    public boolean isCustomerIdTaken(String customerId) {
        if (customerId == null) {
            return false;
        }
        return registeredCustomerIds.contains(customerId.trim().toUpperCase());
    }

    /**
     * Registers a new customer and creates a CheckingAccount.
     *
     * @param customerId     unique customer ID
     * @param name           customer full name
     * @param pin            4-digit numeric PIN
     * @param initialDeposit opening deposit (>= 0)
     * @param overdraftLimit allowed overdraft limit (>= 0)
     * @return the newly created CheckingAccount
     */
    public CheckingAccount createCheckingAccount(String customerId, String name, String pin,
                                                 double initialDeposit, double overdraftLimit) {
        validateUniqueCustomerId(customerId);
        Customer customer = new Customer(customerId, name, pin);
        String accountNumber = generateUniqueAccountNumber();
        CheckingAccount account = new CheckingAccount(accountNumber, customer, initialDeposit, overdraftLimit);
        registerAccount(account);
        return account;
    }

    /**
     * Registers a new customer and creates a SavingsAccount.
     *
     * @param customerId         unique customer ID
     * @param name               customer full name
     * @param pin                4-digit numeric PIN
     * @param initialDeposit     opening deposit (>= 0)
     * @param annualInterestRate annual interest rate percentage (0 to 100)
     * @return the newly created SavingsAccount
     */
    public SavingsAccount createSavingsAccount(String customerId, String name, String pin,
                                               double initialDeposit, double annualInterestRate) {
        validateUniqueCustomerId(customerId);
        Customer customer = new Customer(customerId, name, pin);
        String accountNumber = generateUniqueAccountNumber();
        SavingsAccount account = new SavingsAccount(accountNumber, customer, initialDeposit, annualInterestRate);
        registerAccount(account);
        return account;
    }

    /**
     * Registers a new customer and creates a CheckingAccount with a chosen unique account number.
     *
     * @param customerId     unique customer ID
     * @param name           customer full name
     * @param accountNumber  desired unique account number
     * @param pin            4-digit numeric PIN
     * @param initialDeposit opening deposit (>= 0)
     * @param overdraftLimit allowed overdraft limit (>= 0)
     * @return newly created CheckingAccount
     */
    public CheckingAccount createCheckingAccountWithNumber(String customerId, String name,
                                                           String accountNumber, String pin,
                                                           double initialDeposit, double overdraftLimit) {
        String normalizedAccountNumber = validateCustomAccountNumber(accountNumber);
        validateUniqueCustomerId(customerId);
        Customer customer = new Customer(customerId, name, pin);
        CheckingAccount account = new CheckingAccount(
                normalizedAccountNumber, customer, initialDeposit, overdraftLimit);
        registerAccount(account);
        return account;
    }

    /**
     * Registers a new customer and creates a SavingsAccount with a chosen unique account number.
     *
     * @param customerId         unique customer ID
     * @param name               customer full name
     * @param accountNumber      desired unique account number
     * @param pin                4-digit numeric PIN
     * @param initialDeposit     opening deposit (>= 0)
     * @param annualInterestRate annual interest rate percentage (0 to 100)
     * @return newly created SavingsAccount
     */
    public SavingsAccount createSavingsAccountWithNumber(String customerId, String name,
                                                         String accountNumber, String pin,
                                                         double initialDeposit, double annualInterestRate) {
        String normalizedAccountNumber = validateCustomAccountNumber(accountNumber);
        validateUniqueCustomerId(customerId);
        Customer customer = new Customer(customerId, name, pin);
        SavingsAccount account = new SavingsAccount(
                normalizedAccountNumber, customer, initialDeposit, annualInterestRate);
        registerAccount(account);
        return account;
    }

    /**
     * Transfers money between two existing accounts.
     *
     * @param fromAccountNumber source account number
     * @param toAccountNumber   recipient account number
     * @param amount            amount to transfer (must be > 0)
     * @throws InsufficientFundsException if source account lacks sufficient available funds
     * @throws IllegalArgumentException   if either account is missing, identical, or amount invalid
     */
    public void transfer(String fromAccountNumber, String toAccountNumber, double amount)
            throws InsufficientFundsException {
        BankAccount source = findAccount(fromAccountNumber);
        if (source == null) {
            throw new IllegalArgumentException("Source account was not found.");
        }
        BankAccount recipient = findAccount(toAccountNumber);
        if (recipient == null) {
            throw new IllegalArgumentException(
                    "Recipient account '" + (toAccountNumber == null ? "" : toAccountNumber.trim())
                            + "' was not found.");
        }
        source.transferTo(recipient, amount);
    }

    /**
     * Finds an account by account number (case-insensitive).
     *
     * @param accountNumber account number to search for
     * @return matching BankAccount, or null if not found
     */
    public BankAccount findAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return null;
        }
        return accounts.get(accountNumber.trim().toUpperCase());
    }

    /**
     * Authenticates a customer using account number and PIN.
     *
     * @param accountNumber account number
     * @param pin           4-digit PIN
     * @return authenticated BankAccount
     * @throws IllegalArgumentException if the account number does not exist
     * @throws InvalidPINException      if the PIN is invalid, incorrect, or the account is locked
     */
    public BankAccount authenticate(String accountNumber, String pin) throws InvalidPINException {
        BankAccount account = findAccount(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException(
                    "Account not found. Please check your account number and try again.");
        }
        account.verifyPin(pin);
        return account;
    }

    public int getTotalAccounts() {
        return accounts.size();
    }

    public Collection<BankAccount> getAllAccounts() {
        return Collections.unmodifiableCollection(accounts.values());
    }

    private void validateUniqueCustomerId(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        if (isCustomerIdTaken(customerId)) {
            throw new IllegalArgumentException(
                    "Customer ID '" + customerId.trim() + "' is already registered. Please choose a unique ID.");
        }
    }

    private String validateCustomAccountNumber(String accountNumber) {
        if (!isValidAccountNumberFormat(accountNumber)) {
            throw new IllegalArgumentException(
                    "Account number must be 4-20 characters using only letters, digits, or hyphens.");
        }
        String normalized = accountNumber.trim().toUpperCase();
        if (accounts.containsKey(normalized)) {
            throw new IllegalArgumentException(
                    "Account number '" + normalized + "' is already registered. Please choose a unique account number.");
        }
        return normalized;
    }

    private void registerAccount(BankAccount account) {
        accounts.put(account.getAccountNumber(), account);
        registeredCustomerIds.add(account.getCustomer().getCustomerId().toUpperCase());
    }
}
