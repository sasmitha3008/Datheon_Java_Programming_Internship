package library.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable snapshot of dashboard statistics computed from live library data.
 */
public class LibraryStatistics {
    public static class CategoryStat {
        private final String category;
        private final int titleCount;
        private final int totalCopies;
        private final int availableCopies;

        public CategoryStat(String category, int titleCount, int totalCopies, int availableCopies) {
            this.category = category;
            this.titleCount = titleCount;
            this.totalCopies = totalCopies;
            this.availableCopies = availableCopies;
        }

        public String getCategory() {
            return category;
        }

        public int getTitleCount() {
            return titleCount;
        }

        public int getTotalCopies() {
            return totalCopies;
        }

        public int getAvailableCopies() {
            return availableCopies;
        }

        public int getBorrowedCopies() {
            return totalCopies - availableCopies;
        }
    }

    private final int totalBookTitles;
    private final int totalCopies;
    private final int availableCopies;
    private final int borrowedCopies;
    private final int outOfStockTitles;

    private final int totalMembers;
    private final int activeMembers;
    private final int inactiveMembers;
    private final int expiredMembers;

    private final int totalTransactions;
    private final int activeCheckouts;
    private final int returnedTransactions;
    private final int overdueCheckouts;
    private final int returnedUnpaidCount;

    private final double dailyFineRate;
    private final double totalAssessedFines;
    private final double totalFinesCollected;
    private final double totalOutstandingFines;

    private final Map<String, CategoryStat> categoryStats;

    public LibraryStatistics(
            int totalBookTitles,
            int totalCopies,
            int availableCopies,
            int borrowedCopies,
            int outOfStockTitles,
            int totalMembers,
            int activeMembers,
            int inactiveMembers,
            int expiredMembers,
            int totalTransactions,
            int activeCheckouts,
            int returnedTransactions,
            int overdueCheckouts,
            int returnedUnpaidCount,
            double dailyFineRate,
            double totalAssessedFines,
            double totalFinesCollected,
            double totalOutstandingFines,
            Map<String, CategoryStat> categoryStats) {
        this.totalBookTitles = totalBookTitles;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.borrowedCopies = borrowedCopies;
        this.outOfStockTitles = outOfStockTitles;
        this.totalMembers = totalMembers;
        this.activeMembers = activeMembers;
        this.inactiveMembers = inactiveMembers;
        this.expiredMembers = expiredMembers;
        this.totalTransactions = totalTransactions;
        this.activeCheckouts = activeCheckouts;
        this.returnedTransactions = returnedTransactions;
        this.overdueCheckouts = overdueCheckouts;
        this.returnedUnpaidCount = returnedUnpaidCount;
        this.dailyFineRate = dailyFineRate;
        this.totalAssessedFines = totalAssessedFines;
        this.totalFinesCollected = totalFinesCollected;
        this.totalOutstandingFines = totalOutstandingFines;
        this.categoryStats = Collections.unmodifiableMap(new LinkedHashMap<>(categoryStats));
    }

    public int getTotalBookTitles() { return totalBookTitles; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getBorrowedCopies() { return borrowedCopies; }
    public int getOutOfStockTitles() { return outOfStockTitles; }
    public int getTotalMembers() { return totalMembers; }
    public int getActiveMembers() { return activeMembers; }
    public int getInactiveMembers() { return inactiveMembers; }
    public int getExpiredMembers() { return expiredMembers; }
    public int getTotalTransactions() { return totalTransactions; }
    public int getActiveCheckouts() { return activeCheckouts; }
    public int getReturnedTransactions() { return returnedTransactions; }
    public int getOverdueCheckouts() { return overdueCheckouts; }
    public int getReturnedUnpaidCount() { return returnedUnpaidCount; }
    public double getDailyFineRate() { return dailyFineRate; }
    public double getTotalAssessedFines() { return totalAssessedFines; }
    public double getTotalFinesCollected() { return totalFinesCollected; }
    public double getTotalOutstandingFines() { return totalOutstandingFines; }
    public Map<String, CategoryStat> getCategoryStats() { return categoryStats; }
}
