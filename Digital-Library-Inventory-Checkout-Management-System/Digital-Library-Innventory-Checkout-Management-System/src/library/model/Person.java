package library.model;

import java.time.LocalDate;

/**
 * Abstract representation of a person stored in the library system.
 * Demonstrates inheritance hierarchy: LibraryEntity -> Person -> Member.
 */
public abstract class Person extends LibraryEntity {
    private String name;
    private String email;
    private String phone;

    protected Person(String id, String name, String email, String phone, LocalDate createdDate) {
        super(id, createdDate);
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        this.email = email.trim();
    }

    public String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone cannot be empty.");
        }
        this.phone = phone.trim();
    }
}
