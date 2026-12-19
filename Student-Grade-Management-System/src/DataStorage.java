import java.util.List;
import java.util.Map;

/**
 * Abstraction interface for loading and persisting academic records.
 * Decouples business logic in {@link StudentManager} from the storage format (CSV).
 */
public interface DataStorage {

    List<GradeScaleEntry> loadGradingScale();

    void saveGradingScale(List<GradeScaleEntry> entries);

    List<Course> loadCourses();

    void saveCourses(List<Course> courses);

    List<Student> loadStudents();

    void saveStudents(List<Student> students);

    void loadGrades(Map<String, Student> studentMap, Map<String, Course> courseMap,
                    GradeCalculator calculator);

    void saveGrades(List<Student> students);
}
