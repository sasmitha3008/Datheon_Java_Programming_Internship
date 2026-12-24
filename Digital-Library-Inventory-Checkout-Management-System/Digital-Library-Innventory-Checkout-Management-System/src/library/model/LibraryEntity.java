package library.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Abstract base class for all persisted library entities.
 * Demonstrates abstraction and encapsulation of shared identity metadata.
 */
public abstract class LibraryEntity {
    private final String id;
    private final LocalDate createdDate;

    protected LibraryEntity(String id, LocalDate createdDate) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Entity ID cannot be empty.");
        }
        this.id = id.trim();
        this.createdDate = (createdDate != null) ? createdDate : LocalDate.now();
    }

    public String getId() {
        return id;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    /**
     * Returns a concise human-readable description of this entity.
     */
    public abstract String getSummary();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LibraryEntity other = (LibraryEntity) obj;
        return id.equalsIgnoreCase(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id.toLowerCase());
    }
}
