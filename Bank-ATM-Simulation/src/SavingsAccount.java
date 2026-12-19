/**
 * Savings account that earns configurable annual interest and does not allow overdrafts.
 * Demonstrates inheritance and polymorphism by overriding BankAccount methods.
 */
public class SavingsAccount extends BankAccount {

    public static final double DEFAULT_ANNUAL_INTEREST_RATE = 4.0;

    private double annualInterestRate;

    /**
     * Constructs a SavingsAccount with a configurable annual interest rate (percentage).
     *
     * @param accountNumber      unique account number
     * @param customer           account holder
     * @param initialDeposit     opening deposit (must be >= 0)
     * @param annualInterestRate annual interest rate percentage (e.g., 4.0 for 4%)
     */
    public SavingsAccount(String accountNumber, Customer customer,
                          double initialDeposit, double annualInterestRate) {
        super(accountNumber, customer, initialDeposit);
        this.annualInterestRate = validateInterestRate(annualInterestRate);
    }

    /**
     * Constructs a SavingsAccount with the default annual interest rate.
     *
     * @param accountNumber  unique account number
     * @param customer       account holder
     * @param initialDeposit opening deposit (must be >= 0)
     */
    public SavingsAccount(String accountNumber, Customer customer, double initialDeposit) {
        this(accountNumber, customer, initialDeposit, DEFAULT_ANNUAL_INTEREST_RATE);
    }

    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(double annualInterestRate) {
        this.annualInterestRate = validateInterestRate(annualInterestRate);
    }

    private static double validateInterestRate(double annualInterestRate) {
        if (Double.isNaN(annualInterestRate) || Double.isInfinite(annualInterestRate)
                || annualInterestRate < 0 || annualInterestRate > 100) {
            throw new IllegalArgumentException("Annual interest rate must be between 0% and 100%.");
        }
        return roundCurrency(annualInterestRate);
    }

    /**
     * Withdraws funds if the balance covers the requested amount (no overdraft allowed).
     *
     * @param amount amount to withdraw (must be > 0)
     * @throws InsufficientFundsException if requested amount exceeds current balance
     */
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        double validatedAmount = validatePositiveAmount(amount, "Withdrawal");
        double currentBalance = getBalance();

        if (validatedAmount > currentBalance) {
            throw new InsufficientFundsException(
                    String.format(
                            "Insufficient funds. Requested: %s, Available balance: %s (no overdraft on Savings Account).",
                            formatCurrency(validatedAmount), formatCurrency(currentBalance)),
                    validatedAmount,
                    currentBalance);
        }

        setBalance(currentBalance - validatedAmount);
        recordTransaction("WITHDRAWAL", validatedAmount, "ATM withdrawal");
    }

    /**
     * Calculates simple interest for the given number of months without modifying the balance.
     *
     * @param months number of months (must be > 0)
     * @return calculated interest rounded to two decimal places
     */
    public double calculateInterest(int months) {
        if (months <= 0) {
            throw new IllegalArgumentException("Number of months must be greater than 0.");
        }
        double interest = getBalance() * (annualInterestRate / 100.0) * (months / 12.0);
        return roundCurrency(interest);
    }

    /**
     * Calculates annual (12-month) interest without modifying the balance.
     *
     * @return calculated annual interest
     */
    public double calculateAnnualInterest() {
        return calculateInterest(12);
    }

    /**
     * Calculates and credits interest for the given number of months to this account.
     *
     * @param months number of months (must be > 0)
     * @return interest amount credited to the account
     */
    public double applyInterest(int months) {
        double interest = calculateInterest(months);
        if (interest > 0) {
            setBalance(getBalance() + interest);
            recordTransaction("INTEREST", interest,
                    String.format("Interest credit (%.2f%% p.a. for %d month%s)",
                            annualInterestRate, months, months == 1 ? "" : "s"));
        }
        return interest;
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }

    @Override
    public String getAccountSpecificDetails() {
        return String.format(
                "Interest Rate  : %.2f%% per annum%nEst. Annual Int: %s",
                annualInterestRate, formatCurrency(calculateAnnualInterest()));
    }
}
