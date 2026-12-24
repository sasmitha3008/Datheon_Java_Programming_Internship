package library.model;

import java.time.LocalDate;

/**
 * Represents a registered library member.
 */
public class Member extends Person {
    private MemberType memberType;
    private LocalDate membershipExpiry;
    private boolean active;

    public Member(
            String id,
            String name,
            String email,
            String phone,
            MemberType memberType,
            LocalDate membershipExpiry,
            boolean active,
            LocalDate createdDate) {
        super(id, name, email, phone, createdDate);
        setMemberType(memberType);
        setMembershipExpiry(membershipExpiry);
        this.active = active;
    }

    public MemberType getMemberType() {
        return memberType;
    }

    public final void setMemberType(MemberType memberType) {
        if (memberType == null) {
            throw new IllegalArgumentException("Member type is required.");
        }
        this.memberType = memberType;
    }

    public LocalDate getMembershipExpiry() {
        return membershipExpiry;
    }

    public final void setMembershipExpiry(LocalDate membershipExpiry) {
        if (membershipExpiry == null) {
            throw new IllegalArgumentException("Membership expiry date is required.");
        }
        this.membershipExpiry = membershipExpiry;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isExpired(LocalDate referenceDate) {
        LocalDate date = (referenceDate != null) ? referenceDate : LocalDate.now();
        return membershipExpiry.isBefore(date);
    }

    public boolean isExpired() {
        return isExpired(LocalDate.now());
    }

    public boolean isEligibleToBorrow(LocalDate referenceDate) {
        return active && !isExpired(referenceDate);
    }

    public int getMaxBorrowLimit() {
        return memberType.getMaxBorrowLimit();
    }

    public int getLoanPeriodDays() {
        return memberType.getLoanPeriodDays();
    }

    public String getStatusLabel(LocalDate referenceDate) {
        if (!active) {
            return "Inactive";
        }
        if (isExpired(referenceDate)) {
            return "Expired";
        }
        return "Active";
    }

    @Override
    public String getSummary() {
        return getId() + " - " + getName() + " [" + memberType.getDisplayName() + ", "
                + getStatusLabel(LocalDate.now()) + "]";
    }

    @Override
    public String toString() {
        return getId() + " | " + getName() + " (" + memberType.getDisplayName() + ")";
    }
}
