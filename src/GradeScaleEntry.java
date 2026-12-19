/**
 * Represents a single configurable band in a 4.0 grading scale.
 * Example: Letter "A", minMarks 90.0, maxMarks 100.0, gradePoint 4.0, description "Excellent".
 */
public class GradeScaleEntry implements Comparable<GradeScaleEntry> {
    private String letterGrade;
    private double minMarks;
    private double maxMarks;
    private double gradePoint;
    private String description;

    public GradeScaleEntry(String letterGrade, double minMarks, double maxMarks,
                           double gradePoint, String description) {
        setLetterGrade(letterGrade);
        setMinMarks(minMarks);
        setMaxMarks(maxMarks);
        setGradePoint(gradePoint);
        setDescription(description);
    }

    public String getLetterGrade() {
        return letterGrade;
    }

    public final void setLetterGrade(String letterGrade) {
        if (letterGrade == null || letterGrade.trim().isEmpty()) {
            throw new IllegalArgumentException("Letter grade cannot be empty.");
        }
        this.letterGrade = letterGrade.trim().toUpperCase();
    }

    public double getMinMarks() {
        return minMarks;
    }

    public final void setMinMarks(double minMarks) {
        if (!InputValidator.isValidMarks(minMarks)) {
            throw new IllegalArgumentException("Minimum marks must be between 0 and 100.");
        }
        this.minMarks = minMarks;
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public final void setMaxMarks(double maxMarks) {
        if (!InputValidator.isValidMarks(maxMarks)) {
            throw new IllegalArgumentException("Maximum marks must be between 0 and 100.");
        }
        this.maxMarks = maxMarks;
    }

    public double getGradePoint() {
        return gradePoint;
    }

    public final void setGradePoint(double gradePoint) {
        if (Double.isNaN(gradePoint) || Double.isInfinite(gradePoint)
                || gradePoint < 0.0 || gradePoint > 4.0) {
            throw new IllegalArgumentException("Grade point must be between 0.0 and 4.0.");
        }
        this.gradePoint = gradePoint;
    }

    public String getDescription() {
        return description;
    }

    public final void setDescription(String description) {
        this.description = (description == null || description.trim().isEmpty())
                ? "Standard" : description.trim();
    }

    /**
     * Sorts entries from highest minimum mark threshold to lowest.
     */
    @Override
    public int compareTo(GradeScaleEntry other) {
        return Double.compare(other.minMarks, this.minMarks);
    }

    @Override
    public String toString() {
        return String.format("%-4s | %6.2f - %6.2f | %.2f | %s",
                letterGrade, minMarks, maxMarks, gradePoint, description);
    }
}
