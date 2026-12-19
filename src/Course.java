/**
 * Represents an academic course offered by the institution.
 * Demonstrates Encapsulation with validated fields, constructors, and accessors.
 */
public class Course {
    private String courseCode;
    private String courseName;
    private double credits;

    /**
     * Constructs a new Course instance.
     *
     * @param courseCode unique alphanumeric course code (e.g., CS101)
     * @param courseName full name of the course
     * @param credits    credit value (greater than 0 and at most 10)
     */
    public Course(String courseCode, String courseName, double credits) {
        setCourseCode(courseCode);
        setCourseName(courseName);
        setCredits(credits);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public final void setCourseCode(String courseCode) {
        if (!InputValidator.isValidCourseCode(courseCode)) {
            throw new IllegalArgumentException(
                    "Course code must be 2-15 characters using letters, digits, or hyphens.");
        }
        this.courseCode = courseCode.trim().toUpperCase();
    }

    public String getCourseName() {
        return courseName;
    }

    public final void setCourseName(String courseName) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be empty.");
        }
        if (courseName.trim().length() < 2 || courseName.trim().length() > 60) {
            throw new IllegalArgumentException("Course name must be between 2 and 60 characters.");
        }
        this.courseName = courseName.trim();
    }

    public double getCredits() {
        return credits;
    }

    public final void setCredits(double credits) {
        if (!InputValidator.isValidCredits(credits)) {
            throw new IllegalArgumentException("Course credits must be greater than 0 and at most 10.");
        }
        this.credits = credits;
    }

    /**
     * Formats credits cleanly without unnecessary trailing zeros (e.g., "3" or "3.5").
     */
    public String getFormattedCredits() {
        if (credits == Math.rint(credits)) {
            return String.format("%.0f", credits);
        }
        return String.format("%.1f", credits);
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s credits)", courseCode, courseName, getFormattedCredits());
    }
}
