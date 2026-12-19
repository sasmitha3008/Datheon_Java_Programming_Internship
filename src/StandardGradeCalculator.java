import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete customizable 4.0 grading scale implementation of {@link GradeCalculator}.
 * Demonstrates Inheritance and Polymorphism.
 */
public class StandardGradeCalculator extends GradeCalculator {
    private static final String DEFAULT_SCALE_NAME = "Standard Customizable 4.0 Scale";
    private final List<GradeScaleEntry> scaleEntries;

    /**
     * Creates a calculator initialized with the default documented 4.0 grading scale.
     */
    public StandardGradeCalculator() {
        this.scaleEntries = new ArrayList<>();
        resetToDefaultScale();
    }

    /**
     * Creates a calculator using a custom list of grading scale entries.
     * Falls back to the default scale if the provided list is invalid or empty.
     */
    public StandardGradeCalculator(List<GradeScaleEntry> customEntries) {
        this.scaleEntries = new ArrayList<>();
        if (customEntries != null && !customEntries.isEmpty()) {
            setScaleEntries(customEntries);
        } else {
            resetToDefaultScale();
        }
    }

    /**
     * Builds the default documented 4.0 grading scale.
     */
    public static List<GradeScaleEntry> createDefaultScale() {
        List<GradeScaleEntry> defaults = new ArrayList<>();
        defaults.add(new GradeScaleEntry("A",  90.0, 100.00, 4.0, "Excellent"));
        defaults.add(new GradeScaleEntry("A-", 85.0,  89.99, 3.7, "Very Good"));
        defaults.add(new GradeScaleEntry("B+", 80.0,  84.99, 3.3, "Good Plus"));
        defaults.add(new GradeScaleEntry("B",  75.0,  79.99, 3.0, "Good"));
        defaults.add(new GradeScaleEntry("B-", 70.0,  74.99, 2.7, "Above Average"));
        defaults.add(new GradeScaleEntry("C+", 65.0,  69.99, 2.3, "Satisfactory Plus"));
        defaults.add(new GradeScaleEntry("C",  60.0,  64.99, 2.0, "Satisfactory"));
        defaults.add(new GradeScaleEntry("C-", 55.0,  59.99, 1.7, "Marginal Pass"));
        defaults.add(new GradeScaleEntry("D",  50.0,  54.99, 1.0, "Minimum Pass"));
        defaults.add(new GradeScaleEntry("F",   0.0,  49.99, 0.0, "Fail"));
        return defaults;
    }

    /**
     * Resets this calculator back to the default 4.0 grading scale.
     */
    public final void resetToDefaultScale() {
        this.scaleEntries.clear();
        this.scaleEntries.addAll(createDefaultScale());
        Collections.sort(this.scaleEntries);
    }

    /**
     * Replaces the current grading scale after validating thresholds.
     * Automatically normalizes upper bounds to eliminate gaps or overlaps.
     */
    public final void setScaleEntries(List<GradeScaleEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new IllegalArgumentException("Grading scale must contain at least one band.");
        }
        List<GradeScaleEntry> sorted = new ArrayList<>();
        for (GradeScaleEntry e : entries) {
            if (e == null) {
                throw new IllegalArgumentException("Grading scale band cannot be null.");
            }
            sorted.add(new GradeScaleEntry(
                    e.getLetterGrade(),
                    e.getMinMarks(),
                    e.getMaxMarks(),
                    e.getGradePoint(),
                    e.getDescription()));
        }
        Collections.sort(sorted);

        // Ensure lowest band starts at 0 and thresholds are strictly descending
        if (sorted.get(sorted.size() - 1).getMinMarks() != 0.0) {
            throw new IllegalArgumentException("The lowest grade band must have a minimum mark of 0.");
        }
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0 && sorted.get(i).getMinMarks() >= sorted.get(i - 1).getMinMarks()) {
                throw new IllegalArgumentException(
                        "Duplicate minimum mark threshold found: " + sorted.get(i).getMinMarks());
            }
            double computedMax = (i == 0)
                    ? 100.0
                    : Math.round((sorted.get(i - 1).getMinMarks() - 0.01) * 100.0) / 100.0;
            sorted.get(i).setMaxMarks(Math.max(sorted.get(i).getMinMarks(), computedMax));
        }

        this.scaleEntries.clear();
        this.scaleEntries.addAll(sorted);
    }

    /**
     * Updates the minimum mark threshold and grade point of a specific letter grade band.
     */
    public void updateBand(String letterGrade, double newMinMarks, double newGradePoint) {
        updateBand(letterGrade, newMinMarks, newGradePoint, null);
    }

    /**
     * Updates the minimum mark threshold, grade point, and optional description
     * of a specific letter grade band.
     */
    public void updateBand(String letterGrade, double newMinMarks, double newGradePoint,
                           String newDescription) {
        if (letterGrade == null || letterGrade.trim().isEmpty()) {
            throw new IllegalArgumentException("Letter grade cannot be empty.");
        }
        String target = letterGrade.trim().toUpperCase();
        List<GradeScaleEntry> copy = new ArrayList<>();
        boolean found = false;
        for (GradeScaleEntry entry : scaleEntries) {
            if (entry.getLetterGrade().equalsIgnoreCase(target)) {
                String updatedDesc = (newDescription == null || newDescription.trim().isEmpty())
                        ? entry.getDescription() : newDescription.trim();
                copy.add(new GradeScaleEntry(
                        entry.getLetterGrade(),
                        newMinMarks,
                        entry.getMaxMarks(),
                        newGradePoint,
                        updatedDesc));
                found = true;
            } else {
                copy.add(new GradeScaleEntry(
                        entry.getLetterGrade(),
                        entry.getMinMarks(),
                        entry.getMaxMarks(),
                        entry.getGradePoint(),
                        entry.getDescription()));
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Grade band '" + target + "' was not found in the scale.");
        }
        setScaleEntries(copy);
    }

    private GradeScaleEntry findBand(double marks) {
        if (!InputValidator.isValidMarks(marks)) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        // Check from highest minimum mark downward to avoid floating-point gap issues.
        for (GradeScaleEntry entry : scaleEntries) {
            if (marks >= entry.getMinMarks()) {
                return entry;
            }
        }
        return scaleEntries.get(scaleEntries.size() - 1);
    }

    @Override
    public String determineLetterGrade(double marks) {
        return findBand(marks).getLetterGrade();
    }

    @Override
    public double determineGradePoint(double marks) {
        return findBand(marks).getGradePoint();
    }

    @Override
    public String getScaleName() {
        return DEFAULT_SCALE_NAME;
    }

    @Override
    public List<GradeScaleEntry> getScaleEntries() {
        List<GradeScaleEntry> copy = new ArrayList<>();
        for (GradeScaleEntry e : scaleEntries) {
            copy.add(new GradeScaleEntry(
                    e.getLetterGrade(),
                    e.getMinMarks(),
                    e.getMaxMarks(),
                    e.getGradePoint(),
                    e.getDescription()));
        }
        return Collections.unmodifiableList(copy);
    }
}
