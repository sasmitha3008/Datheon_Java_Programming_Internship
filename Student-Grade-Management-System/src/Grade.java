/**
 * Represents a student's enrollment and calculated grade for a single course.
 * Links a student ID, a {@link Course}, semester, raw marks, letter grade, and grade points.
 */
public class Grade {
    private String studentId;
    private Course course;
    private int semester;
    private double marks;
    private String letterGrade;
    private double gradePoint;

    /**
     * Constructs a Grade record and automatically computes letter grade and grade points
     * using the supplied {@link GradeCalculator}.
     *
     * @param studentId  unique ID of the enrolled student
     * @param course     course object
     * @param semester   semester number (1-12)
     * @param marks      marks obtained (0-100)
     * @param calculator calculator used to derive grade and grade points
     */
    public Grade(String studentId, Course course, int semester, double marks, GradeCalculator calculator) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }
        if (calculator == null) {
            throw new IllegalArgumentException("Grade calculator cannot be null.");
        }
        this.studentId = studentId.trim().toUpperCase();
        this.course = course;
        setSemester(semester);
        setMarks(marks);
        recalculate(calculator);
    }

    /**
     * Constructs a Grade record from persisted values (e.g., CSV storage).
     */
    public Grade(String studentId, Course course, int semester, double marks,
                 String letterGrade, double gradePoint) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }
        this.studentId = studentId.trim().toUpperCase();
        this.course = course;
        setSemester(semester);
        setMarks(marks);
        this.letterGrade = (letterGrade == null || letterGrade.trim().isEmpty())
                ? "F" : letterGrade.trim().toUpperCase();
        this.gradePoint = gradePoint;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        this.studentId = studentId.trim().toUpperCase();
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }
        this.course = course;
    }

    public int getSemester() {
        return semester;
    }

    public final void setSemester(int semester) {
        if (!InputValidator.isValidSemester(semester)) {
            throw new IllegalArgumentException("Semester must be between 1 and 12.");
        }
        this.semester = semester;
    }

    public double getMarks() {
        return marks;
    }

    public final void setMarks(double marks) {
        if (!InputValidator.isValidMarks(marks)) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.marks = marks;
    }

    public String getLetterGrade() {
        return letterGrade;
    }

    public double getGradePoint() {
        return gradePoint;
    }

    /**
     * Recomputes the letter grade and grade point using the given calculator.
     * Useful when marks or the grading scale are updated.
     */
    public final void recalculate(GradeCalculator calculator) {
        if (calculator == null) {
            throw new IllegalArgumentException("Grade calculator cannot be null.");
        }
        this.letterGrade = calculator.determineLetterGrade(this.marks);
        this.gradePoint = calculator.determineGradePoint(this.marks);
    }

    /**
     * Returns weighted quality points (gradePoint * course credits).
     */
    public double getQualityPoints() {
        return this.gradePoint * this.course.getCredits();
    }

    @Override
    public String toString() {
        return String.format("%s | Sem %d | %.2f | %s | %.2f | %s cr",
                course.getCourseCode(), semester, marks, letterGrade,
                gradePoint, course.getFormattedCredits());
    }
}
