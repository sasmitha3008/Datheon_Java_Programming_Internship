import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Represents a registered student in the Student Grade Management System.
 * Extends {@link Person} to demonstrate Inheritance and Polymorphism.
 */
public class Student extends Person {
    private String department;
    private int year;
    private final List<Grade> grades;

    /**
     * Constructs a new Student record.
     *
     * @param studentId  unique student identifier
     * @param name       full name of the student
     * @param department academic department
     * @param year       academic year of study (1-6)
     * @param email      valid student email address
     */
    public Student(String studentId, String name, String department, int year, String email) {
        super(studentId, name, email);
        setDepartment(department);
        setYear(year);
        this.grades = new ArrayList<>();
    }

    public String getDepartment() {
        return department;
    }

    public final void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        if (department.trim().length() < 2 || department.trim().length() > 60) {
            throw new IllegalArgumentException("Department must be between 2 and 60 characters.");
        }
        this.department = department.trim();
    }

    public int getYear() {
        return year;
    }

    public final void setYear(int year) {
        if (!InputValidator.isValidYear(year)) {
            throw new IllegalArgumentException("Year must be between 1 and 6.");
        }
        this.year = year;
    }

    /**
     * Returns an unmodifiable view of this student's grade records.
     * Protects internal state (Encapsulation).
     */
    public List<Grade> getGrades() {
        return Collections.unmodifiableList(grades);
    }

    /**
     * Adds or replaces a grade record for the same course code.
     *
     * @param grade the grade record to store
     */
    public void addOrUpdateGrade(Grade grade) {
        if (grade == null) {
            throw new IllegalArgumentException("Grade record cannot be null.");
        }
        String targetCode = grade.getCourse().getCourseCode();
        for (int i = 0; i < grades.size(); i++) {
            if (grades.get(i).getCourse().getCourseCode().equalsIgnoreCase(targetCode)) {
                grades.set(i, grade);
                return;
            }
        }
        grades.add(grade);
    }

    /**
     * Finds a grade record by course code, or returns null if not enrolled.
     */
    public Grade findGradeByCourseCode(String courseCode) {
        if (courseCode == null) {
            return null;
        }
        for (Grade grade : grades) {
            if (grade.getCourse().getCourseCode().equalsIgnoreCase(courseCode.trim())) {
                return grade;
            }
        }
        return null;
    }

    /**
     * Returns all distinct semesters in which this student has recorded grades,
     * sorted in ascending order.
     */
    public List<Integer> getSemesters() {
        Set<Integer> semesterSet = new TreeSet<>();
        for (Grade grade : grades) {
            semesterSet.add(grade.getSemester());
        }
        return new ArrayList<>(semesterSet);
    }

    /**
     * Returns grade records belonging to a specific semester.
     */
    public List<Grade> getGradesBySemester(int semester) {
        List<Grade> semesterGrades = new ArrayList<>();
        for (Grade grade : grades) {
            if (grade.getSemester() == semester) {
                semesterGrades.add(grade);
            }
        }
        return semesterGrades;
    }

    /**
     * Returns the latest semester number recorded for this student, or 0 if none.
     */
    public int getLatestSemester() {
        int latest = 0;
        for (Grade grade : grades) {
            if (grade.getSemester() > latest) {
                latest = grade.getSemester();
            }
        }
        return latest;
    }

    /**
     * Returns total earned/attempted credit hours across all enrolled courses.
     */
    public double getTotalCredits() {
        double total = 0.0;
        for (Grade grade : grades) {
            total += grade.getCourse().getCredits();
        }
        return total;
    }

    /**
     * Clears all grade records (used during full reload or cleanup).
     */
    public void clearGrades() {
        grades.clear();
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String getSummary() {
        return String.format("[%s] %s | %s | Year %d | %s | Courses: %d",
                getId(), getName(), department, year, getEmail(), grades.size());
    }
}
