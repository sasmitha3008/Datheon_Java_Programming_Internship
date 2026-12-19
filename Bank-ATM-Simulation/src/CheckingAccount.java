/**
 * Checking account that supports a configurable overdraft limit.
 * Demonstrates inheritance and polymorphism by overriding BankAccount methods.
 */
public class CheckingAccount extends BankAccount {

    public static final double DEFAULT_OVERDRAFT_LIMIT = 500.00;

    private double overdraftLimit;

    /**
     * Constructs a CheckingAccount with a custom overdraft limit.
     *
     * @param accountNumber  unique account number
     * @param customer       account holder
     * @param initialDeposit opening deposit (must be >= 0)
     * @param overdraftLimit maximum negative balance allowed (must be >= 0)
     */
    public CheckingAccount(String accountNumber, Customer customer,
                           double initialDeposit, double overdraftLimit) {
        super(accountNumber, customer, initialDeposit);
        this.overdraftLimit = validateOverdraftLimit(overdraftLimit);
    }

    /**
     * Constructs a CheckingAccount using the default overdraft limit.
     *
     * @param accountNumber  unique account number
     * @param customer       account holder
     * @param initialDeposit opening deposit (must be >= 0)
     */
    public CheckingAccount(String accountNumber, Customer customer, double initialDeposit) {
        this(accountNumber, customer, initialDeposit, DEFAULT_OVERDRAFT_LIMIT);
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(double overdraftLimit) {
        this.overdraftLimit = validateOverdraftLimit(overdraftLimit);
    }

    private static double validateOverdraftLimit(double overdraftLimit) {
        if (Double.isNaN(overdraftLimit) || Double.isInfinite(overdraftLimit) || overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }
        if (overdraftLimit > MAX_ALLOWED_AMOUNT) {
            throw new IllegalArgumentException(
                    "Overdraft limit cannot exceed " + formatCurrency(MAX_ALLOWED_AMOUNT) + ".");
        }
        return roundCurrency(overdraftLimit);
    }

    /**
     * Returns the total amount currently available to withdraw, including overdraft.
     *
     * @return balance plus overdraft limit
     */
    public double getAvailableWithdrawalAmount() {
        return roundCurrency(getBalance() + overdraftLimit);
    }

    @Override
    public double getAvailableFunds() {
        return getAvailableWithdrawalAmount();
    }

    /**
     * Withdraws funds up to the current balance plus the allowed overdraft limit.
     *
     * @param amount amount to withdraw (must be > 0)
     * @throws InsufficientFundsException if the amount exceeds balance + overdraft limit
     */
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        double validatedAmount = validatePositiveAmount(amount, "Withdrawal");
        double available = getAvailableWithdrawalAmount();

        if (validatedAmount > available) {
            throw new InsufficientFundsException(
                    String.format(
                            "Insufficient funds. Requested: %s, Available (including %s overdraft limit): %s.",
                            formatCurrency(validatedAmount),
                            formatCurrency(overdraftLimit),
                            formatCurrency(available)),
                    validatedAmount,
                    available);
        }

        double newBalance = roundCurrency(getBalance() - validatedAmount);
        setBalance(newBalance);

        String note = (newBalance < 0)
                ? "ATM withdrawal (overdraft used: " + formatCurrency(Math.abs(newBalance)) + ")"
                : "ATM withdrawal";
        recordTransaction("WITHDRAWAL", validatedAmount, note);
    }

    @Override
    public String getAccountType() {
        return "Checking Account";
    }

    @Override
    public String getAccountSpecificDetails() {
        return String.format(
                "Overdraft Limit: %s%nAvailable Funds: %s (Balance + Overdraft)",
                formatCurrency(overdraftLimit), formatCurrency(getAvailableWithdrawalAmount()));
    }
}
