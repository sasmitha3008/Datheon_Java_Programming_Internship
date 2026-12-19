import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Core service class managing students, courses, grades, GPA/CGPA calculation,
 * grading scale customization, CSV persistence, and formatted academic reports.
 */
public class StudentManager {
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^STU(\\d+)$");
    private static final String GRADE_SHEET_BORDER =
            "+------------+--------------------+--------------------------------+---------+-------+--------------+---------+--------+--------+";

    private final Map<String, Student> students;
    private final Map<String, Course> courses;
    private final DataStorage storage;
    private final GradeCalculator gradeCalculator; // Polymorphic reference to abstract base class
    private int nextStudentNumber;

    public StudentManager() {
        this(new CsvStorageManager());
    }

    public StudentManager(DataStorage storage) {
        this.students = new LinkedHashMap<>();
        this.courses = new LinkedHashMap<>();
        this.storage = storage;
        this.nextStudentNumber = 1;

        List<GradeScaleEntry> loadedScale = storage.loadGradingScale();
        StandardGradeCalculator concreteCalculator;
        try {
            concreteCalculator = new StandardGradeCalculator(loadedScale);
        } catch (IllegalArgumentException ex) {
            System.out.println("[WARNING] Invalid grading scale in storage (" + ex.getMessage()
                    + "). Restoring default 4.0 scale.");
            concreteCalculator = new StandardGradeCalculator();
            storage.saveGradingScale(concreteCalculator.getScaleEntries());
        }
        this.gradeCalculator = concreteCalculator;

        loadAllData();
    }

    private void loadAllData() {
        students.clear();
        courses.clear();

        for (Course course : storage.loadCourses()) {
            courses.put(course.getCourseCode(), course);
        }

        int maxIdNumber = 0;
        for (Student student : storage.loadStudents()) {
            if (!students.containsKey(student.getId())) {
                students.put(student.getId(), student);
                Matcher matcher = STUDENT_ID_PATTERN.matcher(student.getId());
                if (matcher.matches()) {
                    try {
                        int num = Integer.parseInt(matcher.group(1));
                        if (num > maxIdNumber) {
                            maxIdNumber = num;
                        }
                    } catch (NumberFormatException ignored) {
                        // Ignore oversized numeric suffix
                    }
                }
            }
        }
        this.nextStudentNumber = maxIdNumber + 1;

        storage.loadGrades(students, courses, gradeCalculator);
    }

    public void saveAllData() {
        storage.saveGradingScale(gradeCalculator.getScaleEntries());
        storage.saveCourses(new ArrayList<>(courses.values()));
        storage.saveStudents(new ArrayList<>(students.values()));
        storage.saveGrades(new ArrayList<>(students.values()));
    }

    /**
     * Generates a guaranteed unique student ID (e.g., STU001, STU002, ...).
     */
    public String generateUniqueStudentId() {
        String candidate;
        do {
            candidate = String.format("STU%03d", nextStudentNumber++);
        } while (students.containsKey(candidate));
        return candidate;
    }

    public Student registerStudent(String name, String department, int year, String email) {
        String uniqueId = generateUniqueStudentId();
        Student student = new Student(uniqueId, name, department, year, email);
        students.put(student.getId(), student);
        storage.saveStudents(new ArrayList<>(students.values()));
        return student;
    }

    public Student findStudentById(String studentId) {
        if (studentId == null) {
            return null;
        }
        return students.get(studentId.trim().toUpperCase());
    }

    public Collection<Student> getAllStudents() {
        return Collections.unmodifiableCollection(students.values());
    }

    public boolean updateStudent(String studentId, String newName, String newDepartment,
                                 int newYear, String newEmail) {
        Student student = findStudentById(studentId);
        if (student == null) {
            return false;
        }
        student.setName(newName);
        student.setDepartment(newDepartment);
        student.setYear(newYear);
        student.setEmail(newEmail);
        storage.saveStudents(new ArrayList<>(students.values()));
        return true;
    }

    public boolean deleteStudent(String studentId) {
        if (studentId == null) {
            return false;
        }
        Student removed = students.remove(studentId.trim().toUpperCase());
        if (removed == null) {
            return false;
        }
        storage.saveStudents(new ArrayList<>(students.values()));
        storage.saveGrades(new ArrayList<>(students.values()));
        return true;
    }

    public Course addCourse(String courseCode, String courseName, double credits) {
        String normalizedCode = courseCode.trim().toUpperCase();
        if (courses.containsKey(normalizedCode)) {
            throw new IllegalArgumentException("Course code '" + normalizedCode + "' already exists.");
        }
        Course course = new Course(normalizedCode, courseName, credits);
        courses.put(course.getCourseCode(), course);
        storage.saveCourses(new ArrayList<>(courses.values()));
        return course;
    }

    public Course findCourseByCode(String courseCode) {
        if (courseCode == null) {
            return null;
        }
        return courses.get(courseCode.trim().toUpperCase());
    }

    public Collection<Course> getAllCourses() {
        return Collections.unmodifiableCollection(courses.values());
    }

    public Grade assignCourseAndMarks(String studentId, String courseCode, int semester, double marks) {
        Student student = findStudentById(studentId);
        if (student == null) {
            throw new IllegalArgumentException("Student '" + studentId + "' not found.");
        }
        Course course = findCourseByCode(courseCode);
        if (course == null) {
            throw new IllegalArgumentException("Course '" + courseCode + "' not found.");
        }
        Grade grade = new Grade(student.getId(), course, semester, marks, gradeCalculator);
        student.addOrUpdateGrade(grade);
        storage.saveGrades(new ArrayList<>(students.values()));
        return grade;
    }

    public double calculateStudentSemesterGPA(Student student, int semester) {
        return gradeCalculator.calculateSemesterGPA(student, semester);
    }

    public double calculateStudentCGPA(Student student) {
        return gradeCalculator.calculateCGPA(student);
    }

    public GradeCalculator getGradeCalculator() {
        return gradeCalculator;
    }

    public void recalculateAllGradesAndSave() {
        for (Student student : students.values()) {
            for (Grade grade : student.getGrades()) {
                grade.recalculate(gradeCalculator);
            }
        }
        storage.saveGradingScale(gradeCalculator.getScaleEntries());
        storage.saveGrades(new ArrayList<>(students.values()));
    }

    // ==================== Display / Reporting Helpers ====================

    public void printAllStudents() {
        if (students.isEmpty()) {
            System.out.println("\nNo students are currently registered.");
            return;
        }
        String border = "+------------+----------------------+--------------------------+------+----------------------------------+---------+--------+";
        System.out.println("\n" + border);
        System.out.printf("| %-10s | %-20s | %-24s | %-4s | %-32s | %-7s | %-6s |%n",
                "Student ID", "Student Name", "Department", "Year", "Email", "Courses", "CGPA");
        System.out.println(border);
        for (Student student : students.values()) {
            double cgpa = calculateStudentCGPA(student);
            System.out.printf("| %-10s | %-20s | %-24s | %-4d | %-32s | %-7d | %6.2f |%n",
                    truncate(student.getId(), 10),
                    truncate(student.getName(), 20),
                    truncate(student.getDepartment(), 24),
                    student.getYear(),
                    truncate(student.getEmail(), 32),
                    student.getGrades().size(),
                    cgpa);
        }
        System.out.println(border);
        System.out.printf("Total Registered Students: %d%n", students.size());
    }

    public void printStudentDetails(Student student) {
        // Demonstrates polymorphism via Person reference
        Person person = student;
        System.out.println("\n------------------------------------------------------------");
        System.out.println("  ROLE       : " + person.getRole());
        System.out.println("  Student ID : " + person.getId());
        System.out.println("  Name       : " + person.getName());
        System.out.println("  Department : " + student.getDepartment());
        System.out.println("  Year       : " + student.getYear());
        System.out.println("  Email      : " + person.getEmail());
        System.out.printf("  Credits    : %s%n", formatCredits(student.getTotalCredits()));
        System.out.printf("  CGPA       : %.2f (%s)%n",
                calculateStudentCGPA(student),
                gradeCalculator.getAcademicStanding(calculateStudentCGPA(student)));
        System.out.println("------------------------------------------------------------");

        if (student.getGrades().isEmpty()) {
            System.out.println("  Enrolled Courses: None");
            return;
        }
        System.out.println("  Enrolled Courses & Grades:");
        String border = "  +------+----------+------------------------------+--------+-------+-----------+---------+";
        System.out.println(border);
        System.out.printf("  | %-4s | %-8s | %-28s | %6s | %-5s | %9s | %7s |%n",
                "Sem", "Code", "Course Name", "Marks", "Grade", "Grade Pts", "Credits");
        System.out.println(border);
        for (int sem : student.getSemesters()) {
            for (Grade grade : student.getGradesBySemester(sem)) {
                System.out.printf("  | %-4d | %-8s | %-28s | %6.2f | %-5s | %9.2f | %7s |%n",
                        grade.getSemester(),
                        truncate(grade.getCourse().getCourseCode(), 8),
                        truncate(grade.getCourse().getCourseName(), 28),
                        grade.getMarks(),
                        grade.getLetterGrade(),
                        grade.getGradePoint(),
                        grade.getCourse().getFormattedCredits());
            }
        }
        System.out.println(border);
    }

    public void printAllCourses() {
        if (courses.isEmpty()) {
            System.out.println("\nNo courses available yet. Use option 6 to add courses.");
            return;
        }
        String border = "+------------+----------------------------------+---------+";
        System.out.println("\n" + border);
        System.out.printf("| %-10s | %-32s | %-7s |%n", "Code", "Course Name", "Credits");
        System.out.println(border);
        for (Course course : courses.values()) {
            System.out.printf("| %-10s | %-32s | %7s |%n",
                    truncate(course.getCourseCode(), 10),
                    truncate(course.getCourseName(), 32),
                    course.getFormattedCredits());
        }
        System.out.println(border);
        System.out.printf("Total Courses: %d%n", courses.size());
    }

    public void printGradingScale() {
        System.out.println("\nActive Grading Scale: " + gradeCalculator.getScaleName());
        String border = "+-------+-------------------+-------------+----------------------+";
        System.out.println(border);
        System.out.printf("| %-5s | %-17s | %-11s | %-20s |%n",
                "Grade", "Marks Range", "Grade Point", "Description");
        System.out.println(border);
        for (GradeScaleEntry entry : gradeCalculator.getScaleEntries()) {
            String range = String.format("%6.2f - %6.2f", entry.getMinMarks(), entry.getMaxMarks());
            System.out.printf("| %-5s | %-17s | %11.2f | %-20s |%n",
                    entry.getLetterGrade(), range, entry.getGradePoint(),
                    truncate(entry.getDescription(), 20));
        }
        System.out.println(border);
    }

    public void printStudentGpaReport(Student student) {
        System.out.println("\n============================================================");
        System.out.println("                 GPA & CGPA SUMMARY REPORT");
        System.out.println("============================================================");
        System.out.println("  Student ID : " + student.getId());
        System.out.println("  Name       : " + student.getName());
        System.out.println("  Department : " + student.getDepartment());
        System.out.println("  Scale      : " + gradeCalculator.getScaleName());
        System.out.println("------------------------------------------------------------");

        if (student.getGrades().isEmpty()) {
            System.out.println("  No courses assigned yet.");
            System.out.println("  GPA        : 0.00");
            System.out.println("  CGPA       : 0.00");
            System.out.println("============================================================");
            return;
        }

        String border = "  +----------+---------+-----------------+--------+";
        System.out.println(border);
        System.out.printf("  | %-8s | %-7s | %-15s | %6s |%n",
                "Semester", "Courses", "Total Credits", "GPA");
        System.out.println(border);
        for (int sem : student.getSemesters()) {
            List<Grade> semGrades = student.getGradesBySemester(sem);
            double semCredits = 0.0;
            for (Grade g : semGrades) {
                semCredits += g.getCourse().getCredits();
            }
            double semGpa = calculateStudentSemesterGPA(student, sem);
            System.out.printf("  | %-8d | %-7d | %15s | %6.2f |%n",
                    sem, semGrades.size(), formatCredits(semCredits), semGpa);
        }
        System.out.println(border);

        double cgpa = calculateStudentCGPA(student);
        System.out.printf("  Total Credits Attempted : %s%n", formatCredits(student.getTotalCredits()));
        System.out.printf("  Cumulative GPA (CGPA)   : %.2f / 4.00%n", cgpa);
        System.out.printf("  Academic Standing       : %s%n", gradeCalculator.getAcademicStanding(cgpa));
        System.out.println("============================================================");
    }

    public void printAllStudentsGpaSummary() {
        if (students.isEmpty()) {
            System.out.println("\nNo students registered.");
            return;
        }
        String border = "+------------+----------------------+---------+-----------+--------+--------+----------------------------------+";
        System.out.println("\n" + border);
        System.out.printf("| %-10s | %-20s | %-7s | %-9s | %6s | %6s | %-32s |%n",
                "Student ID", "Student Name", "Courses", "Credits", "GPA*", "CGPA", "Academic Standing");
        System.out.println(border);
        double cgpaSum = 0.0;
        int gradedStudentCount = 0;
        double highestCgpa = 0.0;
        String topStudent = "N/A";
        for (Student student : students.values()) {
            int latestSem = student.getLatestSemester();
            double latestGpa = latestSem > 0 ? calculateStudentSemesterGPA(student, latestSem) : 0.0;
            double cgpa = calculateStudentCGPA(student);
            if (!student.getGrades().isEmpty()) {
                cgpaSum += cgpa;
                gradedStudentCount++;
                if (cgpa >= highestCgpa) {
                    highestCgpa = cgpa;
                    topStudent = student.getId() + " (" + student.getName() + ")";
                }
            }
            System.out.printf("| %-10s | %-20s | %7d | %9s | %6.2f | %6.2f | %-32s |%n",
                    truncate(student.getId(), 10),
                    truncate(student.getName(), 20),
                    student.getGrades().size(),
                    formatCredits(student.getTotalCredits()),
                    latestGpa,
                    cgpa,
                    truncate(gradeCalculator.getAcademicStanding(cgpa), 32));
        }
        System.out.println(border);
        System.out.println("* GPA shown is for each student's most recent recorded semester.");
        if (gradedStudentCount > 0) {
            System.out.printf("Class Average CGPA : %.2f / 4.00%n", cgpaSum / gradedStudentCount);
            System.out.printf("Highest CGPA       : %.2f - %s%n", highestCgpa, topStudent);
        }
    }

    /**
     * Prints a formatted tabular academic grade sheet for a single student.
     */
    public void printStudentAcademicGradeSheet(Student student) {
        System.out.println();
        System.out.println("=================================================================================================================================");
        System.out.println("                                                ACADEMIC GRADE SHEET REPORT");
        System.out.println("=================================================================================================================================");
        System.out.printf("  Student ID : %-18s  Name       : %-30s  Year : %d%n",
                student.getId(), student.getName(), student.getYear());
        System.out.printf("  Department : %-18s  Email      : %-30s%n",
                student.getDepartment(), student.getEmail());
        System.out.printf("  Scale      : %s%n", gradeCalculator.getScaleName());
        printGradeSheetHeader();
        appendStudentRowsToGradeSheet(student);
        System.out.println(GRADE_SHEET_BORDER);

        if (!student.getGrades().isEmpty()) {
            System.out.print("  Semester GPA Breakdown: ");
            List<Integer> semesters = student.getSemesters();
            for (int i = 0; i < semesters.size(); i++) {
                int sem = semesters.get(i);
                System.out.printf("Sem %d = %.2f", sem, calculateStudentSemesterGPA(student, sem));
                if (i < semesters.size() - 1) {
                    System.out.print(" | ");
                }
            }
            System.out.println();
        }
        double cgpa = calculateStudentCGPA(student);
        System.out.printf("  Total Credits: %s   |   Cumulative GPA (CGPA): %.2f / 4.00   |   Standing: %s%n",
                formatCredits(student.getTotalCredits()), cgpa, gradeCalculator.getAcademicStanding(cgpa));
        System.out.println("=================================================================================================================================");
    }

    /**
     * Prints a complete tabular academic grade sheet covering all registered students.
     */
    public void printAllAcademicGradeSheet() {
        if (students.isEmpty()) {
            System.out.println("\nNo student records found to generate a grade sheet.");
            return;
        }
        System.out.println();
        System.out.println("=================================================================================================================================");
        System.out.println("                                           COMPLETE ACADEMIC GRADE SHEET (ALL STUDENTS)");
        System.out.println("=================================================================================================================================");
        System.out.println("  Grading Scale: " + gradeCalculator.getScaleName());
        printGradeSheetHeader();

        int totalCourseRecords = 0;
        int gradedStudents = 0;
        double cgpaSum = 0.0;

        for (Student student : students.values()) {
            appendStudentRowsToGradeSheet(student);
            System.out.println(GRADE_SHEET_BORDER);
            totalCourseRecords += student.getGrades().size();
            if (!student.getGrades().isEmpty()) {
                gradedStudents++;
                cgpaSum += calculateStudentCGPA(student);
            }
        }

        double avgCgpa = gradedStudents > 0 ? (cgpaSum / gradedStudents) : 0.0;
        System.out.printf("  Total Students: %d   |   Total Course Grade Records: %d   |   Average CGPA: %.2f / 4.00%n",
                students.size(), totalCourseRecords, avgCgpa);
        System.out.println("  Note: GPA column shows the student's weighted GPA for that course's semester; CGPA is cumulative across all semesters.");
        System.out.println("=================================================================================================================================");
    }

    private void printGradeSheetHeader() {
        System.out.println(GRADE_SHEET_BORDER);
        System.out.printf("| %-10s | %-18s | %-30s | %7s | %-5s | %12s | %7s | %6s | %6s |%n",
                "Student ID", "Student Name", "Course Name", "Marks",
                "Grade", "Grade Points", "Credits", "GPA", "CGPA");
        System.out.println(GRADE_SHEET_BORDER);
    }

    private void appendStudentRowsToGradeSheet(Student student) {
        double cgpa = calculateStudentCGPA(student);
        List<Integer> semesters = student.getSemesters();
        if (semesters.isEmpty()) {
            System.out.printf("| %-10s | %-18s | %-30s | %7s | %-5s | %12s | %7s | %6.2f | %6.2f |%n",
                    truncate(student.getId(), 10),
                    truncate(student.getName(), 18),
                    "(No courses assigned)",
                    "-", "-", "-", "0", 0.0, 0.0);
            return;
        }
        for (int sem : semesters) {
            double semGpa = calculateStudentSemesterGPA(student, sem);
            for (Grade grade : student.getGradesBySemester(sem)) {
                String courseDisplay = grade.getCourse().getCourseName() + " (S" + sem + ")";
                System.out.printf("| %-10s | %-18s | %-30s | %7.2f | %-5s | %12.2f | %7s | %6.2f | %6.2f |%n",
                        truncate(student.getId(), 10),
                        truncate(student.getName(), 18),
                        truncate(courseDisplay, 30),
                        grade.getMarks(),
                        grade.getLetterGrade(),
                        grade.getGradePoint(),
                        grade.getCourse().getFormattedCredits(),
                        semGpa,
                        cgpa);
            }
        }
    }

    /**
     * Interactive helper to view, edit, or reset the customizable 4.0 grading scale.
     */
    public void manageGradingScaleMenu(Scanner scanner) {
        if (!(gradeCalculator instanceof StandardGradeCalculator)) {
            printGradingScale();
            System.out.println("The active grading scale cannot be modified interactively.");
            return;
        }
        StandardGradeCalculator standardCalc = (StandardGradeCalculator) gradeCalculator;
        while (true) {
            printGradingScale();
            System.out.println("\nGrading Scale Options:");
            System.out.println("  1. Update a Grade Band (min marks & grade point)");
            System.out.println("  2. Reset to Default 4.0 Scale");
            System.out.println("  3. Back");
            int choice = InputValidator.readIntInRange(scanner, "Select option (1-3): ", 1, 3);
            if (choice == 3) {
                return;
            } else if (choice == 2) {
                if (InputValidator.readYesNo(scanner, "Reset grading scale to default 4.0 scale and recalculate all grades? (Y/N): ")) {
                    standardCalc.resetToDefaultScale();
                    recalculateAllGradesAndSave();
                    System.out.println("[SUCCESS] Grading scale reset to default and all student grades recalculated.");
                }
            } else {
                String letter = InputValidator.readNonEmptyString(
                        scanner, "Enter letter grade to update (e.g., A, B+, C): ", "Letter grade").toUpperCase();
                double newMin = InputValidator.readDoubleInRange(
                        scanner, "Enter new minimum marks (0-100): ", 0.0, 100.0, true);
                double newPoint = InputValidator.readDoubleInRange(
                        scanner, "Enter new grade point (0.0-4.0): ", 0.0, 4.0, true);
                try {
                    standardCalc.updateBand(letter, newMin, newPoint);
                    recalculateAllGradesAndSave();
                    System.out.println("[SUCCESS] Grade band '" + letter
                            + "' updated. All existing grades, GPAs, and CGPAs recalculated and saved.");
                } catch (IllegalArgumentException ex) {
                    System.out.println("[ERROR] Could not update grade band: " + ex.getMessage());
                }
            }
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private String formatCredits(double credits) {
        if (credits == Math.rint(credits)) {
            return String.format("%.0f", credits);
        }
        return String.format("%.1f", credits);
    }
}
