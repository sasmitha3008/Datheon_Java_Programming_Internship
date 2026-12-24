package library.model;

import java.time.LocalDate;

/**
 * Represents a book title in the library inventory.
 */
public class Book extends LibraryEntity {
    private String title;
    private String author;
    private String isbn;
    private String category;
    private String publisher;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;
    private String shelfLocation;

    public Book(
            String id,
            String title,
            String author,
            String isbn,
            String category,
            String publisher,
            int publicationYear,
            int totalCopies,
            int availableCopies,
            String shelfLocation,
            LocalDate createdDate) {
        super(id, createdDate);
        setTitle(title);
        setAuthor(author);
        setIsbn(isbn);
        setCategory(category);
        setPublisher(publisher);
        setPublicationYear(publicationYear);
        setCopyCounts(totalCopies, availableCopies);
        setShelfLocation(shelfLocation);
    }

    public String getTitle() {
        return title;
    }

    public final void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Book title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getAuthor() {
        return author;
    }

    public final void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getIsbn() {
        return isbn;
    }

    public final void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty.");
        }
        this.isbn = isbn.trim();
    }

    public String getCategory() {
        return category;
    }

    public final void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        this.category = category.trim();
    }

    public String getPublisher() {
        return publisher;
    }

    public final void setPublisher(String publisher) {
        this.publisher = (publisher == null) ? "" : publisher.trim();
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public final void setPublicationYear(int publicationYear) {
        int maxYear = LocalDate.now().getYear() + 1;
        if (publicationYear < 1000 || publicationYear > maxYear) {
            throw new IllegalArgumentException("Publication year must be between 1000 and " + maxYear + ".");
        }
        this.publicationYear = publicationYear;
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

    public final void setCopyCounts(int totalCopies, int availableCopies) {
        if (totalCopies < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new IllegalArgumentException("Available copies must be between 0 and total copies (" + totalCopies + ").");
        }
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    /**
     * Adjusts total copies while preserving the exact count of currently borrowed copies.
     */
    public void updateTotalCopies(int newTotalCopies) {
        int borrowed = getBorrowedCopies();
        if (newTotalCopies < borrowed) {
            throw new IllegalArgumentException(
                    "Total copies cannot be less than currently borrowed copies (" + borrowed + ").");
        }
        if (newTotalCopies < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }
        this.totalCopies = newTotalCopies;
        this.availableCopies = newTotalCopies - borrowed;
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public final void setShelfLocation(String shelfLocation) {
        this.shelfLocation = (shelfLocation == null) ? "" : shelfLocation.trim();
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void checkoutCopy() {
        if (availableCopies <= 0) {
            throw new IllegalStateException("No copies available for checkout: " + title);
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies are already in stock for: " + title);
        }
        availableCopies++;
    }

    public String getAvailabilityStatus() {
        if (availableCopies == 0) {
            return "Out of Stock";
        }
        if (availableCopies == totalCopies) {
            return "Available";
        }
        return "Partially Available";
    }

    @Override
    public String getSummary() {
        return getId() + " - " + title + " by " + author + " (" + availableCopies + "/" + totalCopies + " available)";
    }

    @Override
    public String toString() {
        return getId() + " | " + title + " — " + author;
    }
}
