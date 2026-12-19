/**
 * Abstract base class representing a person in the academic system.
 * Demonstrates Abstraction and serves as the parent class for Inheritance.
 */
public abstract class Person {
    private String id;
    private String name;
    private String email;

    /**
     * Constructs a Person with validated basic identity details.
     *
     * @param id    unique identifier for the person
     * @param name  full name (must not be empty)
     * @param email valid email address
     */
    public Person(String id, String name, String email) {
        setId(id);
        setName(name);
        setEmail(email);
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        this.id = id.trim().toUpperCase();
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (!InputValidator.isValidName(name)) {
            throw new IllegalArgumentException("Name contains invalid characters.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (email == null || !InputValidator.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        this.email = email.trim();
    }

    /**
     * Returns the role of this person in the institution.
     * Implemented by subclasses to demonstrate polymorphism.
     *
     * @return role name (e.g., "Student")
     */
    public abstract String getRole();

    /**
     * Returns a formatted summary describing this person.
     *
     * @return human-readable summary string
     */
    public abstract String getSummary();

    @Override
    public String toString() {
        return getSummary();
    }
}
