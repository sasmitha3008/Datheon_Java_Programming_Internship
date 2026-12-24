package library.service;

import library.model.Transaction;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Standard daily-rate fine calculator using LocalDate arithmetic.
 */
public class StandardFineCalculator implements FineCalculator {
    private double dailyRate;

    public StandardFineCalculator(double dailyRate) {
        setDailyRate(dailyRate);
    }

    @Override
    public double getDailyRate() {
        return dailyRate;
    }

    @Override
    public final void setDailyRate(double dailyRate) {
        if (Double.isNaN(dailyRate) || Double.isInfinite(dailyRate) || dailyRate < 0.0) {
            throw new IllegalArgumentException("Daily fine rate must be a non-negative number.");
        }
        this.dailyRate = Math.round(dailyRate * 100.0) / 100.0;
    }

    @Override
    public long calculateOverdueDays(LocalDate dueDate, LocalDate referenceDate) {
        if (dueDate == null || referenceDate == null) {
            return 0L;
        }
        long days = ChronoUnit.DAYS.between(dueDate, referenceDate);
        return Math.max(0L, days);
    }

    @Override
    public double calculateFine(long overdueDays) {
        if (overdueDays <= 0L) {
            return 0.0;
        }
        return Math.round(overdueDays * dailyRate * 100.0) / 100.0;
    }

    @Override
    public double calculateEffectiveFine(Transaction transaction, LocalDate referenceDate) {
        if (transaction == null) {
            return 0.0;
        }
        if (transaction.isReturned()) {
            return transaction.getFineAmount();
        }
        long overdueDays = calculateOverdueDays(transaction.getDueDate(),
                referenceDate != null ? referenceDate : LocalDate.now());
        return calculateFine(overdueDays);
    }
}
