package library.model;

/**
 * Defines membership tiers with polymorphic borrowing rules.
 */
public enum MemberType {
    STANDARD("Standard", 3, 14),
    STUDENT("Student", 5, 21),
    FACULTY("Faculty", 10, 30),
    PREMIUM("Premium", 8, 28);

    private final String displayName;
    private final int maxBorrowLimit;
    private final int loanPeriodDays;

    MemberType(String displayName, int maxBorrowLimit, int loanPeriodDays) {
        this.displayName = displayName;
        this.maxBorrowLimit = maxBorrowLimit;
        this.loanPeriodDays = loanPeriodDays;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMaxBorrowLimit() {
        return maxBorrowLimit;
    }

    public int getLoanPeriodDays() {
        return loanPeriodDays;
    }

    @Override
    public String toString() {
        return displayName + " (" + maxBorrowLimit + " books, " + loanPeriodDays + " days)";
    }

    public static MemberType fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Member type cannot be empty.");
        }
        String normalized = value.trim().toUpperCase();
        for (MemberType type : values()) {
            if (type.name().equals(normalized) || type.displayName.equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown member type: " + value);
    }
}
