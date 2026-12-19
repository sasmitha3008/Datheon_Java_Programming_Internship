import java.util.List;

/**
 * Abstract base class defining the contract for grade, GPA, and CGPA calculation.
 * Demonstrates Abstraction and Polymorphism: subclasses define the concrete
 * grading scale while sharing the credit-weighted GPA and CGPA computation logic.
 */
public abstract class GradeCalculator {

    /**
     * Determines the letter grade corresponding to the given marks (0-100).
     */
    public abstract String determineLetterGrade(double marks);

    /**
     * Determines the grade point corresponding to the given marks (0-100).
     */
    public abstract double determineGradePoint(double marks);

    /**
     * Returns the human-readable name of the active grading scale.
     */
    public abstract String getScaleName();

    /**
     * Returns the ordered list of grade bands in the active scale.
     */
    public abstract List<GradeScaleEntry> getScaleEntries();

    /**
     * Calculates the credit-weighted GPA for a list of grades.
     *
     * @param grades list of grade records (e.g., for one semester)
     * @return weighted GPA on the 4.0 scale, or 0.0 if there are no credits
     */
    public double calculateGPA(List<Grade> grades) {
        if (grades == null || grades.isEmpty()) {
            return 0.0;
        }
        double totalQualityPoints = 0.0;
        double totalCredits = 0.0;
        for (Grade grade : grades) {
            if (grade != null && grade.getCourse() != null) {
                double credits = grade.getCourse().getCredits();
                totalQualityPoints += grade.getGradePoint() * credits;
                totalCredits += credits;
            }
        }
        if (totalCredits == 0.0) {
            return 0.0;
        }
        return roundToTwoDecimals(totalQualityPoints / totalCredits);
    }

    /**
     * Calculates the GPA of a student for a specific semester.
     */
    public double calculateSemesterGPA(Student student, int semester) {
        if (student == null) {
            return 0.0;
        }
        return calculateGPA(student.getGradesBySemester(semester));
    }

    /**
     * Calculates the Cumulative GPA (CGPA) across all courses taken by a student.
     */
    public double calculateCGPA(Student student) {
        if (student == null) {
            return 0.0;
        }
        return calculateGPA(student.getGrades());
    }

    /**
     * Returns a standing label based on CGPA.
     */
    public String getAcademicStanding(double cgpa) {
        if (cgpa >= 3.70) {
            return "Dean's List / First Class Honors";
        } else if (cgpa >= 3.30) {
            return "Second Class Upper";
        } else if (cgpa >= 2.70) {
            return "Second Class Lower";
        } else if (cgpa >= 2.00) {
            return "Good Standing / Pass";
        } else if (cgpa > 0.0) {
            return "Academic Probation";
        }
        return "No Graded Courses";
    }

    protected double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
