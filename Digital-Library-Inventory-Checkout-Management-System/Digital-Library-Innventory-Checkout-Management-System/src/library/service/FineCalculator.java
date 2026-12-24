package library.service;

import library.model.Transaction;

import java.time.LocalDate;

/**
 * Strategy interface for calculating overdue days and fines.
 * Demonstrates polymorphism and clean separation of fine policy rules.
 */
public interface FineCalculator {
    double getDailyRate();

    void setDailyRate(double dailyRate);

    long calculateOverdueDays(LocalDate dueDate, LocalDate referenceDate);

    double calculateFine(long overdueDays);

    double calculateEffectiveFine(Transaction transaction, LocalDate referenceDate);
}
