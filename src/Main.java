
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point and interactive console interface for the
 * Student Grade Management System (DATH(E)ON Internship - Task 1).
 */
public class Main {
    private final StudentManager manager;
    private final Scanner scanner;

    public Main() {
        this.manager = new StudentManager();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    public void run() {
        printBanner();
        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = InputValidator.readIntInRange(scanner, "Enter your choice (1-10): ", 1, 10);
                switch (choice) {
                    case 1:
                        handleRegisterStudent();
                        break;
                    case 2:
                        handleViewStudents();
                        break;
                    case 3:
                        handleSearchStudent();
                        break;
                    case 4:
                        handleUpdateStudent();
                        break;
                    case 5:
                        handleDeleteStudent();
                        break;
                    case 6:
                        handleAddCourse();
                        break;
                    case 7:
                        handleAssignCourseAndMarks();
                        break;
                    case 8:
                        handleCalculateGpaAndCgpa();
                        break;
                    case 9:
                        handlePrintAcademicGradeSheet();
                        break;
                    case 10:
                        manager.saveAllData();
                        System.out.println("\nAll records saved to CSV files in 'data/'. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("[ERROR] Invalid choice. Please select 1-10.");
                }
            }
        } catch (NoSuchElementException ex) {
            manager.saveAllData();
            System.out.println("\nInput stream closed. Records saved. Exiting gracefully.");
        } finally {
            scanner.close();
        }
    }

    private void printBanner() {
        System.out.println("====================================================================");
        System.out.println("         STUDENT GRADE MANAGEMENT SYSTEM (JAVA OOP)");
        System.out.println("               DATH(E)ON Internship - Task 1");
        System.out.println("====================================================================");
        System.out.printf("Loaded %d student(s), %d course(s). Data storage: data/*.csv%n",
                manager.getAllStudents().size(), manager.getAllCourses().size());
    }

    private void printMenu() {
        System.out.println("\n====================== MAIN MENU ======================");
        System.out.println("  1. Register Student");
        System.out.println("  2. View Students");
        System.out.println("  3. Search Student");
        System.out.println("  4. Update Student");
        System.out.println("  5. Delete Student");
        System.out.println("  6. Add Course");
        System.out.println("  7. Assign Course and Marks");
        System.out.println("  8. Calculate GPA and CGPA");
        System.out.println("  9. Print Academic Grade Sheet");
        System.out.println(" 10. Exit");
        System.out.println("=======================================================");
    }

    private void handleRegisterStudent() {
        System.out.println("\n--- Register New Student ---");
        String name = InputValidator.readValidName(scanner, "Enter Student Name: ");
        String department = InputValidator.readValidDepartment(scanner, "Enter Department: ");
        int year = InputValidator.readIntInRange(scanner, "Enter Academic Year (1-6): ", 1, 6);
        String email = InputValidator.readValidEmail(scanner, "Enter Email Address: ");

        try {
            Student student = manager.registerStudent(name, department, year, email);
            System.out.println("\n[SUCCESS] Student registered successfully!");
            System.out.println("Generated Unique Student ID: " + student.getId());
            System.out.println(student.getSummary());
        } catch (IllegalArgumentException ex) {
            System.out.println("[ERROR] Could not register student: " + ex.getMessage());
        }
    }

    private void handleViewStudents() {
        System.out.println("\n--- All Registered Students ---");
        manager.printAllStudents();
    }

    private void handleSearchStudent() {
        System.out.println("\n--- Search Student by ID ---");
        if (manager.getAllStudents().isEmpty()) {
            System.out.println("No students are currently registered.");
            return;
        }
        String studentId = InputValidator.readNonEmptyString(
                scanner, "Enter Student ID (e.g., STU001): ", "Student ID");
        Student student = manager.findStudentById(studentId);
        if (student == null) {
            System.out.println("[INFO] No student found with ID: " + studentId.toUpperCase());
            return;
        }
        manager.printStudentDetails(student);
    }

    private void handleUpdateStudent() {
        System.out.println("\n--- Update Student Details ---");
        if (manager.getAllStudents().isEmpty()) {
            System.out.println("No students are currently registered.");
            return;
        }
        String studentId = InputValidator.readNonEmptyString(
                scanner, "Enter Student ID to update: ", "Student ID");
        Student student = manager.findStudentById(studentId);
        if (student == null) {
            System.out.println("[INFO] No student found with ID: " + studentId.toUpperCase());
            return;
        }

        System.out.println("\nCurrent Record: " + student.getSummary());
        System.out.println("(Press Enter to keep the current value.)");

        String newName = InputValidator.readValidNameOrKeep(
                scanner, "New Name [" + student.getName() + "]: ", student.getName());
        String newDept = InputValidator.readValidDepartmentOrKeep(
                scanner, "New Department [" + student.getDepartment() + "]: ", student.getDepartment());
        int newYear = InputValidator.readIntInRangeOrKeep(
                scanner, "New Year (1-6) [" + student.getYear() + "]: ", 1, 6, student.getYear());
        String newEmail = InputValidator.readValidEmailOrKeep(
                scanner, "New Email [" + student.getEmail() + "]: ", student.getEmail());

        try {
            manager.updateStudent(student.getId(), newName, newDept, newYear, newEmail);
            System.out.println("\n[SUCCESS] Student record updated!");
            System.out.println("Updated Record: " + student.getSummary());
        } catch (IllegalArgumentException ex) {
            System.out.println("[ERROR] Update failed: " + ex.getMessage());
        }
    }

    private void handleDeleteStudent() {
        System.out.println("\n--- Delete Student Record ---");
        if (manager.getAllStudents().isEmpty()) {
            System.out.println("No students are currently registered.");
            return;
        }
        String studentId = InputValidator.readNonEmptyString(
                scanner, "Enter Student ID to delete: ", "Student ID");
        Student student = manager.findStudentById(studentId);
        if (student == null) {
            System.out.println("[INFO] No student found with ID: " + studentId.toUpperCase());
            return;
        }

        System.out.println("Found: " + student.getSummary());
        if (InputValidator.readYesNo(scanner,
                "Are you sure you want to delete this student and all their grades? (Y/N): ")) {
            manager.deleteStudent(student.getId());
            System.out.println("[SUCCESS] Student '" + student.getId() + "' deleted.");
        } else {
            System.out.println("[INFO] Deletion cancelled.");
        }
    }

    private void handleAddCourse() {
        System.out.println("\n--- Add Course ---");
        if (!manager.getAllCourses().isEmpty()) {
            System.out.println("Existing Courses:");
            manager.printAllCourses();
            System.out.println();
        }

        String code = InputValidator.readValidCourseCode(scanner, "Enter Course Code (e.g., CS101): ");
        if (manager.findCourseByCode(code) != null) {
            System.out.println("[ERROR] A course with code '" + code + "' already exists.");
            return;
        }
        String name = InputValidator.readNonEmptyString(scanner, "Enter Course Name: ", "Course name");
        if (name.length() < 2 || name.length() > 60) {
            System.out.println("[ERROR] Course name must be between 2 and 60 characters.");
            return;
        }
        double credits = InputValidator.readDoubleInRange(
                scanner, "Enter Course Credits (>0 to 10, e.g., 3): ", 0.0, 10.0, false);

        try {
            Course course = manager.addCourse(code, name, credits);
            System.out.println("[SUCCESS] Course added: " + course);
        } catch (IllegalArgumentException ex) {
            System.out.println("[ERROR] Could not add course: " + ex.getMessage());
        }
    }

    private void handleAssignCourseAndMarks() {
        System.out.println("\n--- Assign Course and Marks ---");
        if (manager.getAllStudents().isEmpty()) {
            System.out.println("[INFO] No students registered yet. Please register a student first (Option 1).");
            return;
        }
        if (manager.getAllCourses().isEmpty()) {
            System.out.println("[INFO] No courses available yet. Please add a course first (Option 6).");
            return;
        }

        String studentId = InputValidator.readNonEmptyString(
                scanner, "Enter Student ID (e.g., STU001): ", "Student ID");
        Student student = manager.findStudentById(studentId);
        if (student == null) {
            System.out.println("[INFO] No student found with ID: " + studentId.toUpperCase());
            return;
        }

        System.out.println("Selected Student: " + student.getId() + " - " + student.getName());
        manager.printAllCourses();

        String courseCode = InputValidator.readValidCourseCode(scanner, "Enter Course Code: ");
        Course course = manager.findCourseByCode(courseCode);
        if (course == null) {
            System.out.println("[INFO] No course found with code: " + courseCode);
            return;
        }

        Grade existing = student.findGradeByCourseCode(courseCode);
        if (existing != null) {
            System.out.printf("[INFO] %s is already assigned %s (Sem %d, Marks: %.2f, Grade: %s).%n",
                    student.getName(), course.getCourseCode(),
                    existing.getSemester(), existing.getMarks(), existing.getLetterGrade());
            if (!InputValidator.readYesNo(scanner, "Do you want to update the existing semester and marks? (Y/N): ")) {
                System.out.println("[INFO] Operation cancelled.");
                return;
            }
        }

        int semester = InputValidator.readIntInRange(scanner, "Enter Semester Number (1-12): ", 1, 12);
        double marks = InputValidator.readDoubleInRange(scanner, "Enter Marks (0-100): ", 0.0, 100.0, true);

        try {
            Grade grade = manager.assignCourseAndMarks(student.getId(), course.getCourseCode(), semester, marks);
            System.out.println("\n[SUCCESS] Course and marks recorded!");
            System.out.printf("  Course       : %s - %s (%s credits)%n",
                    course.getCourseCode(), course.getCourseName(), course.getFormattedCredits());
            System.out.printf("  Semester     : %d%n", grade.getSemester());
            System.out.printf("  Marks        : %.2f / 100.00%n", grade.getMarks());
            System.out.printf("  Letter Grade : %s%n", grade.getLetterGrade());
            System.out.printf("  Grade Points : %.2f / 4.00%n", grade.getGradePoint());
            System.out.printf("  Semester GPA : %.2f%n",
                    manager.calculateStudentSemesterGPA(student, grade.getSemester()));
            System.out.printf("  Updated CGPA : %.2f%n", manager.calculateStudentCGPA(student));
        } catch (IllegalArgumentException ex) {
            System.out.println("[ERROR] Could not assign course/marks: " + ex.getMessage());
        }
    }

    private void handleCalculateGpaAndCgpa() {
        System.out.println("\n--- Calculate GPA and CGPA ---");
        System.out.println("  1. Calculate GPA & CGPA for a Specific Student");
        System.out.println("  2. View GPA & CGPA Summary for All Students");
        System.out.println("  3. View / Customize 4.0 Grading Scale");
        System.out.println("  4. Back to Main Menu");

        int option = InputValidator.readIntInRange(scanner, "Select option (1-4): ", 1, 4);
        switch (option) {
            case 1:
                if (manager.getAllStudents().isEmpty()) {
                    System.out.println("No students registered.");
                    return;
                }
                String studentId = InputValidator.readNonEmptyString(
                        scanner, "Enter Student ID: ", "Student ID");
                Student student = manager.findStudentById(studentId);
                if (student == null) {
                    System.out.println("[INFO] No student found with ID: " + studentId.toUpperCase());
                    return;
                }
                manager.printStudentGpaReport(student);
                break;
            case 2:
                manager.printAllStudentsGpaSummary();
                break;
            case 3:
                manager.manageGradingScaleMenu(scanner);
                break;
            case 4:
                return;
            default:
                break;
        }
    }

    private void handlePrintAcademicGradeSheet() {
        System.out.println("\n--- Print Academic Grade Sheet ---");
        if (manager.getAllStudents().isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        System.out.println("  1. Print Grade Sheet for a Specific Student");
        System.out.println("  2. Print Complete Grade Sheet for All Students");
        System.out.println("  3. Back to Main Menu");

        int option = InputValidator.readIntInRange(scanner, "Select option (1-3): ", 1, 3);
        switch (option) {
            case 1:
                String studentId = InputValidator.readNonEmptyString(
                        scanner, "Enter Student ID: ", "Student ID");
                Student student = manager.findStudentById(studentId);
                if (student == null) {
                    System.out.println("[INFO] No student found with ID: " + studentId.toUpperCase());
                    return;
                }
                manager.printStudentAcademicGradeSheet(student);
                break;
            case 2:
                manager.printAllAcademicGradeSheet();
                break;
            case 3:
                return;
            default:
                break;
        }
    }
}
