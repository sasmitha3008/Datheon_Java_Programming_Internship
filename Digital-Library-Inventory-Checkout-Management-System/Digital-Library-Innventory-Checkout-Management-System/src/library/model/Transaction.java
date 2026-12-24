package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a book checkout/return transaction with overdue tracking and fine state.
 */
public class Transaction extends LibraryEntity {
    private final String bookId;
    private final String memberId;
    private final String bookTitleSnapshot;
    private final String memberNameSnapshot;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private TransactionStatus status;
    private double fineAmount;
    private double finePaid;

    public Transaction(
            String id,
            String bookId,
            String memberId,
            String bookTitleSnapshot,
            String memberNameSnapshot,
            LocalDate checkoutDate,
            LocalDate dueDate,
            LocalDate returnDate,
            TransactionStatus status,
            double fineAmount,
            double finePaid) {
        super(id, checkoutDate);
        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException("Book ID cannot be empty.");
        }
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }
        if (checkoutDate == null) {
            throw new IllegalArgumentException("Checkout date is required.");
        }
        if (dueDate == null || dueDate.isBefore(checkoutDate)) {
            throw new IllegalArgumentException("Due date cannot be before checkout date.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Transaction status is required.");
        }
        if (status == TransactionStatus.RETURNED && returnDate == null) {
            throw new IllegalArgumentException("Return date is required for returned transactions.");
        }
        if (returnDate != null && returnDate.isBefore(checkoutDate)) {
            throw new IllegalArgumentException("Return date cannot be before checkout date.");
        }
        if (fineAmount < 0.0) {
            throw new IllegalArgumentException("Fine amount cannot be negative.");
        }
        if (finePaid < 0.0) {
            throw new IllegalArgumentException("Fine paid cannot be negative.");
        }

        this.bookId = bookId.trim();
        this.memberId = memberId.trim();
        this.bookTitleSnapshot = (bookTitleSnapshot == null) ? "" : bookTitleSnapshot.trim();
        this.memberNameSnapshot = (memberNameSnapshot == null) ? "" : memberNameSnapshot.trim();
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.fineAmount = roundCurrency(fineAmount);
        this.finePaid = roundCurrency(finePaid);
    }

    public String getBookId() {
        return bookId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getBookTitleSnapshot() {
        return bookTitleSnapshot;
    }

    public String getMemberNameSnapshot() {
        return memberNameSnapshot;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public double getFinePaid() {
        return finePaid;
    }

    public boolean isReturned() {
        return status == TransactionStatus.RETURNED;
    }

    /**
     * Computes overdue days as of the given reference date (or returnDate if already returned).
     */
    public long getOverdueDays(LocalDate referenceDate) {
        LocalDate effectiveDate = isReturned() ? returnDate : (referenceDate != null ? referenceDate : LocalDate.now());
        long days = ChronoUnit.DAYS.between(dueDate, effectiveDate);
        return Math.max(0L, days);
    }

    /**
     * Returns true if the transaction is currently checked out and past its due date.
     */
    public boolean isCurrentlyOverdue(LocalDate referenceDate) {
        if (isReturned()) {
            return false;
        }
        LocalDate today = (referenceDate != null) ? referenceDate : LocalDate.now();
        return today.isAfter(dueDate);
    }

    /**
     * Marks this transaction as returned with its finalized assessed fine and optional payment.
     */
    public void markReturned(LocalDate returnDate, double assessedFine, double amountPaidNow) {
        if (isReturned()) {
            throw new IllegalStateException("Transaction " + getId() + " has already been returned.");
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date is required.");
        }
        if (returnDate.isBefore(checkoutDate)) {
            throw new IllegalArgumentException("Return date cannot be before checkout date (" + checkoutDate + ").");
        }
        if (assessedFine < 0.0) {
            throw new IllegalArgumentException("Fine amount cannot be negative.");
        }
        if (amountPaidNow < 0.0) {
            throw new IllegalArgumentException("Payment amount cannot be negative.");
        }
        double updatedPaid = roundCurrency(this.finePaid + amountPaidNow);
        double roundedAssessed = roundCurrency(assessedFine);
        if (updatedPaid > roundedAssessed + 0.001) {
            throw new IllegalArgumentException(
                    String.format("Payment exceeds fine balance due (%.2f).", Math.max(0.0, roundedAssessed - this.finePaid)));
        }
        this.returnDate = returnDate;
        this.status = TransactionStatus.RETURNED;
        this.fineAmount = roundedAssessed;
        this.finePaid = Math.min(updatedPaid, roundedAssessed);
    }

    /**
     * Records a fine payment against this transaction.
     */
    public void addFinePayment(double amount, double effectiveTotalFine) {
        if (amount <= 0.0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        double maxAllowed = roundCurrency(Math.max(0.0, effectiveTotalFine - this.finePaid));
        if (amount > maxAllowed + 0.001) {
            throw new IllegalArgumentException(
                    String.format("Payment (%.2f) exceeds outstanding balance (%.2f).", amount, maxAllowed));
        }
        this.finePaid = roundCurrency(Math.min(effectiveTotalFine, this.finePaid + amount));
        if (isReturned()) {
            this.fineAmount = roundCurrency(Math.max(this.fineAmount, effectiveTotalFine));
        }
    }

    public double getBalanceDue(double effectiveTotalFine) {
        return roundCurrency(Math.max(0.0, effectiveTotalFine - this.finePaid));
    }

    private static double roundCurrency(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public String getSummary() {
        return getId() + " | Book " + bookId + " -> Member " + memberId + " [" + status.getDisplayName() + "]";
    }
}
