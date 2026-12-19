import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * CSV-based implementation of {@link DataStorage}.
 * Handles UTF-8 reading/writing with proper RFC-4180 CSV escaping and error recovery.
 */
public class CsvStorageManager implements DataStorage {
    private static final String STUDENTS_HEADER = "studentId,name,department,year,email";
    private static final String COURSES_HEADER = "courseCode,courseName,credits";
    private static final String GRADES_HEADER = "studentId,courseCode,semester,marks,letterGrade,gradePoint";
    private static final String SCALE_HEADER = "letterGrade,minMarks,maxMarks,gradePoint,description";

    private final Path dataDir;
    private final Path studentsFile;
    private final Path coursesFile;
    private final Path gradesFile;
    private final Path scaleFile;

    public CsvStorageManager() {
        this("data");
    }

    public CsvStorageManager(String dataDirectory) {
        this.dataDir = Paths.get(dataDirectory);
        this.studentsFile = dataDir.resolve("students.csv");
        this.coursesFile = dataDir.resolve("courses.csv");
        this.gradesFile = dataDir.resolve("grades.csv");
        this.scaleFile = dataDir.resolve("grading_scale.csv");
        ensureDataDirectory();
    }

    private void ensureDataDirectory() {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
        } catch (IOException ex) {
            System.out.println("[WARNING] Could not create data directory '" + dataDir + "': " + ex.getMessage());
        }
    }

    @Override
    public List<GradeScaleEntry> loadGradingScale() {
        List<GradeScaleEntry> entries = new ArrayList<>();
        if (!Files.exists(scaleFile)) {
            List<GradeScaleEntry> defaults = StandardGradeCalculator.createDefaultScale();
            saveGradingScale(defaults);
            return defaults;
        }
        try (BufferedReader reader = Files.newBufferedReader(scaleFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 4) {
                    System.out.println("[WARNING] Skipping malformed grading scale row " + lineNum);
                    continue;
                }
                try {
                    String letter = cols.get(0);
                    double minMarks = Double.parseDouble(cols.get(1));
                    double maxMarks = Double.parseDouble(cols.get(2));
                    double gradePoint = Double.parseDouble(cols.get(3));
                    String description = cols.size() >= 5 ? cols.get(4) : "Standard";
                    entries.add(new GradeScaleEntry(letter, minMarks, maxMarks, gradePoint, description));
                } catch (IllegalArgumentException ex) {
                    System.out.println("[WARNING] Skipping invalid grading scale row " + lineNum + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("[WARNING] Error reading grading scale file: " + ex.getMessage());
        }

        if (entries.isEmpty()) {
            return StandardGradeCalculator.createDefaultScale();
        }
        return entries;
    }

    @Override
    public void saveGradingScale(List<GradeScaleEntry> entries) {
        ensureDataDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(scaleFile, StandardCharsets.UTF_8)) {
            writer.write(SCALE_HEADER);
            writer.newLine();
            for (GradeScaleEntry entry : entries) {
                writer.write(String.join(",",
                        escapeCsv(entry.getLetterGrade()),
                        String.format(Locale.US, "%.2f", entry.getMinMarks()),
                        String.format(Locale.US, "%.2f", entry.getMaxMarks()),
                        String.format(Locale.US, "%.2f", entry.getGradePoint()),
                        escapeCsv(entry.getDescription())));
                writer.newLine();
            }
        } catch (IOException ex) {
            System.out.println("[ERROR] Failed to save grading scale: " + ex.getMessage());
        }
    }

    @Override
    public List<Course> loadCourses() {
        List<Course> courses = new ArrayList<>();
        Set<String> seenCodes = new HashSet<>();
        if (!Files.exists(coursesFile)) {
            return courses;
        }
        try (BufferedReader reader = Files.newBufferedReader(coursesFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 3) {
                    System.out.println("[WARNING] Skipping malformed course row " + lineNum);
                    continue;
                }
                try {
                    String code = cols.get(0).trim().toUpperCase();
                    if (seenCodes.contains(code)) {
                        System.out.println("[WARNING] Skipping duplicate course code '" + code + "' on row " + lineNum);
                        continue;
                    }
                    Course course = new Course(code, cols.get(1), Double.parseDouble(cols.get(2)));
                    seenCodes.add(course.getCourseCode());
                    courses.add(course);
                } catch (IllegalArgumentException ex) {
                    System.out.println("[WARNING] Skipping invalid course row " + lineNum + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("[WARNING] Error reading courses file: " + ex.getMessage());
        }
        return courses;
    }

    @Override
    public void saveCourses(List<Course> courses) {
        ensureDataDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(coursesFile, StandardCharsets.UTF_8)) {
            writer.write(COURSES_HEADER);
            writer.newLine();
            for (Course course : courses) {
                writer.write(String.join(",",
                        escapeCsv(course.getCourseCode()),
                        escapeCsv(course.getCourseName()),
                        String.format(Locale.US, "%.2f", course.getCredits())));
                writer.newLine();
            }
        } catch (IOException ex) {
            System.out.println("[ERROR] Failed to save courses: " + ex.getMessage());
        }
    }

    @Override
    public List<Student> loadStudents() {
        List<Student> students = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();
        if (!Files.exists(studentsFile)) {
            return students;
        }
        try (BufferedReader reader = Files.newBufferedReader(studentsFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 5) {
                    System.out.println("[WARNING] Skipping malformed student row " + lineNum);
                    continue;
                }
                try {
                    String id = cols.get(0).trim().toUpperCase();
                    if (seenIds.contains(id)) {
                        System.out.println("[WARNING] Skipping duplicate student ID '" + id + "' on row " + lineNum);
                        continue;
                    }
                    int year = Integer.parseInt(cols.get(3).trim());
                    Student student = new Student(id, cols.get(1), cols.get(2), year, cols.get(4));
                    seenIds.add(student.getId());
                    students.add(student);
                } catch (IllegalArgumentException ex) {
                    System.out.println("[WARNING] Skipping invalid student row " + lineNum + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("[WARNING] Error reading students file: " + ex.getMessage());
        }
        return students;
    }

    @Override
    public void saveStudents(List<Student> students) {
        ensureDataDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(studentsFile, StandardCharsets.UTF_8)) {
            writer.write(STUDENTS_HEADER);
            writer.newLine();
            for (Student student : students) {
                writer.write(String.join(",",
                        escapeCsv(student.getId()),
                        escapeCsv(student.getName()),
                        escapeCsv(student.getDepartment()),
                        String.valueOf(student.getYear()),
                        escapeCsv(student.getEmail())));
                writer.newLine();
            }
        } catch (IOException ex) {
            System.out.println("[ERROR] Failed to save students: " + ex.getMessage());
        }
    }

    @Override
    public void loadGrades(Map<String, Student> studentMap, Map<String, Course> courseMap,
                           GradeCalculator calculator) {
        if (!Files.exists(gradesFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(gradesFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 4) {
                    System.out.println("[WARNING] Skipping malformed grade row " + lineNum);
                    continue;
                }
                try {
                    String studentId = cols.get(0).trim().toUpperCase();
                    String courseCode = cols.get(1).trim().toUpperCase();
                    int semester = Integer.parseInt(cols.get(2).trim());
                    double marks = Double.parseDouble(cols.get(3).trim());

                    Student student = studentMap.get(studentId);
                    Course course = courseMap.get(courseCode);
                    if (student == null) {
                        System.out.println("[WARNING] Skipping grade row " + lineNum
                                + ": student '" + studentId + "' not found.");
                        continue;
                    }
                    if (course == null) {
                        System.out.println("[WARNING] Skipping grade row " + lineNum
                                + ": course '" + courseCode + "' not found.");
                        continue;
                    }
                    // Always derive grade/gradePoint from active calculator for consistency.
                    Grade grade = new Grade(studentId, course, semester, marks, calculator);
                    student.addOrUpdateGrade(grade);
                } catch (IllegalArgumentException ex) {
                    System.out.println("[WARNING] Skipping invalid grade row " + lineNum + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("[WARNING] Error reading grades file: " + ex.getMessage());
        }
    }

    @Override
    public void saveGrades(List<Student> students) {
        ensureDataDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(gradesFile, StandardCharsets.UTF_8)) {
            writer.write(GRADES_HEADER);
            writer.newLine();
            for (Student student : students) {
                for (Grade grade : student.getGrades()) {
                    writer.write(String.join(",",
                            escapeCsv(grade.getStudentId()),
                            escapeCsv(grade.getCourse().getCourseCode()),
                            String.valueOf(grade.getSemester()),
                            String.format(Locale.US, "%.2f", grade.getMarks()),
                            escapeCsv(grade.getLetterGrade()),
                            String.format(Locale.US, "%.2f", grade.getGradePoint())));
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            System.out.println("[ERROR] Failed to save grades: " + ex.getMessage());
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.contains(",") || trimmed.contains("\"")
                || trimmed.contains("\n") || trimmed.contains("\r")) {
            return "\"" + trimmed.replace("\"", "\"\"") + "\"";
        }
        return trimmed;
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString().trim());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }
}
