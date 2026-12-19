
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public final class StudentManagementGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient StudentManager manager;

    private JLabel dashboardStudentsLabel;
    private JLabel dashboardCoursesLabel;

    private JTable studentTable;
    private JTable courseTable;

    private DefaultTableModel studentModel;
    private DefaultTableModel courseModel;

    private JTextField nameField;
    private JTextField departmentField;
    private JTextField yearField;
    private JTextField emailField;
    private JTextField searchField;

    private JTextField courseCodeField;
    private JTextField courseNameField;
    private JTextField creditsField;

    private JTextField marksField;
    private JTextField semesterField;

    private JComboBox<String> studentCombo;
    private JComboBox<String> courseCombo;
    private JComboBox<String> reportStudentCombo;

    private JTable gradeSheetTable;
    private DefaultTableModel gradeSheetModel;
    private JComboBox<String> gradeSheetFilterCombo;
    private JLabel gradeSheetSummaryLabel;
    private boolean updatingGradeSheetFilter;

    private JTable gradingScaleTable;
    private DefaultTableModel gradingScaleModel;
    private JTextField scaleLetterField;
    private JTextField scaleMinField;
    private JTextField scaleMaxField;
    private JTextField scalePointField;
    private JTextField scaleDescField;

    public StudentManagementGUI() {

        manager = new StudentManager();

        setTitle("Student Grade Management System");
        setSize(1100, 700);
        setMinimumSize(new Dimension(860, 600));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                manager.saveAllData();
                dispose();
                System.exit(0);
            }
        });

        createGUI();
        refreshAllTables();
    }

    private void createGUI() {

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Dashboard", createDashboard());
        tabs.addTab("Students", createStudentPanel());
        tabs.addTab("Courses", createCoursePanel());
        tabs.addTab("Assign Marks", createMarksPanel());
        tabs.addTab("GPA / CGPA", createReportPanel());
        tabs.addTab("Academic Grade Sheet", createGradeSheetPanel());
        tabs.addTab("Grading Scale", createGradingScalePanel());

        add(tabs);
    }

    // ================= DASHBOARD =================

    private JPanel createDashboard() {

        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = new JLabel(
                "STUDENT GRADE MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 25));

        JPanel statistics = new JPanel(new GridLayout(1, 2, 20, 20));

        dashboardStudentsLabel = new JLabel("", SwingConstants.CENTER);
        dashboardCoursesLabel = new JLabel("", SwingConstants.CENTER);

        dashboardStudentsLabel.setFont(new Font("Arial", Font.BOLD, 22));
        dashboardCoursesLabel.setFont(new Font("Arial", Font.BOLD, 22));

        dashboardStudentsLabel.setBorder(BorderFactory.createTitledBorder("Total Students"));
        dashboardCoursesLabel.setBorder(BorderFactory.createTitledBorder("Total Courses"));

        statistics.add(dashboardStudentsLabel);
        statistics.add(dashboardCoursesLabel);

        JButton refresh = new JButton("Refresh Dashboard");

        refresh.addActionListener(e -> refreshAllTables());

        refreshDashboard();

        panel.add(heading, BorderLayout.NORTH);
        panel.add(statistics, BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    // ================= STUDENT MANAGEMENT =================

    private JPanel createStudentPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        nameField = new JTextField();
        departmentField = new JTextField();
        yearField = new JTextField();
        emailField = new JTextField();

        form.add(new JLabel("Student Name:"));
        form.add(nameField);

        form.add(new JLabel("Department:"));
        form.add(departmentField);

        form.add(new JLabel("Academic Year (1-6):"));
        form.add(yearField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        JButton registerButton = new JButton("Register Student");
        JButton updateButton = new JButton("Update Student");
        JButton deleteButton = new JButton("Delete Student");

        JPanel buttons = new JPanel();

        buttons.add(registerButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);

        JPanel top = new JPanel(new BorderLayout(10, 10));

        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        String[] columns = {
                "Student ID", "Name", "Department",
                "Year", "Email", "Courses", "CGPA"
        };

        studentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(studentModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = studentTable.getSelectedRow();

                if (row >= 0) {
                    Student s = manager.findStudentById(
                            studentModel.getValueAt(row, 0).toString());

                    if (s != null) {
                        nameField.setText(s.getName());
                        departmentField.setText(s.getDepartment());
                        yearField.setText(String.valueOf(s.getYear()));
                        emailField.setText(s.getEmail());
                    }
                }
            }
        });

        registerButton.addActionListener(e -> registerStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());

        JPanel searchPanel = new JPanel();

        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Search Student ID:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        searchButton.addActionListener(e -> searchStudent());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refreshStudentTable();
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        panel.add(searchPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void registerStudent() {

        try {
            String name = nameField.getText().trim();
            String department = departmentField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            String email = emailField.getText().trim();

            Student student = manager.registerStudent(
                    name, department, year, email);

            showMessage("Student registered successfully!\nID: "
                    + student.getId());

            clearStudentFields();
            refreshAllTables();

        } catch (NumberFormatException ex) {
            showError("Academic year must be a whole number between 1 and 6.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void updateStudent() {

        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a student from the table.");
            return;
        }

        try {
            String id = studentModel.getValueAt(row, 0).toString();

            boolean updated = manager.updateStudent(
                    id,
                    nameField.getText().trim(),
                    departmentField.getText().trim(),
                    Integer.parseInt(yearField.getText().trim()),
                    emailField.getText().trim());

            if (updated) {
                showMessage("Student updated successfully!");
                refreshAllTables();
                selectStudentRowById(id);
            }

        } catch (NumberFormatException ex) {
            showError("Academic year must be a whole number between 1 and 6.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteStudent() {

        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a student.");
            return;
        }

        String id = studentModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete student " + id + " and all their grades?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            manager.deleteStudent(id);

            showMessage("Student deleted successfully!");

            clearStudentFields();
            refreshAllTables();
        }
    }

    private void searchStudent() {

        String id = searchField.getText().trim();

        if (id.isEmpty()) {
            showError("Please enter a Student ID to search.");
            return;
        }

        Student student = manager.findStudentById(id);

        if (student == null) {
            showError("Student not found: " + id.toUpperCase());
            return;
        }

        nameField.setText(student.getName());
        departmentField.setText(student.getDepartment());
        yearField.setText(String.valueOf(student.getYear()));
        emailField.setText(student.getEmail());

        studentModel.setRowCount(0);
        addStudentRow(student);
        studentTable.setRowSelectionInterval(0, 0);
    }

    // ================= COURSE MANAGEMENT =================

    private JPanel createCoursePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        courseCodeField = new JTextField();
        courseNameField = new JTextField();
        creditsField = new JTextField();

        form.add(new JLabel("Course Code:"));
        form.add(courseCodeField);

        form.add(new JLabel("Course Name:"));
        form.add(courseNameField);

        form.add(new JLabel("Credits:"));
        form.add(creditsField);

        JButton addButton = new JButton("Add Course");

        addButton.addActionListener(e -> addCourse());

        courseModel = new DefaultTableModel(
                new String[] { "Course Code", "Course Name", "Credits" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courseTable = new JTable(courseModel);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.SOUTH);

        return panel;
    }

    private void addCourse() {

        try {
            manager.addCourse(
                    courseCodeField.getText().trim(),
                    courseNameField.getText().trim(),
                    Double.parseDouble(creditsField.getText().trim()));

            showMessage("Course added successfully!");

            courseCodeField.setText("");
            courseNameField.setText("");
            creditsField.setText("");

            refreshAllTables();

        } catch (NumberFormatException ex) {
            showError("Course credits must be a valid number greater than 0 and at most 10.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ================= ASSIGN MARKS =================

    private JPanel createMarksPanel() {

        JPanel panel = new JPanel(new GridLayout(6, 2, 15, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(40, 60, 40, 60));

        studentCombo = new JComboBox<>();
        courseCombo = new JComboBox<>();

        semesterField = new JTextField();
        marksField = new JTextField();

        JButton assignButton = new JButton("Assign Marks");

        panel.add(new JLabel("Select Student:"));
        panel.add(studentCombo);

        panel.add(new JLabel("Select Course:"));
        panel.add(courseCombo);

        panel.add(new JLabel("Semester (1-12):"));
        panel.add(semesterField);

        panel.add(new JLabel("Marks (0-100):"));
        panel.add(marksField);

        panel.add(new JLabel(""));
        panel.add(assignButton);

        assignButton.addActionListener(e -> assignMarks());

        return panel;
    }

    private void assignMarks() {

        try {
            String studentId = (String) studentCombo.getSelectedItem();
            String courseCode = (String) courseCombo.getSelectedItem();

            if (studentId == null || courseCode == null) {
                showError("Please add students and courses first.");
                return;
            }

            int semester;
            double marks;

            try {
                semester = Integer.parseInt(semesterField.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Semester must be a whole number between 1 and 12.");
                return;
            }

            try {
                marks = Double.parseDouble(marksField.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Marks must be a valid number between 0 and 100.");
                return;
            }

            Student existingStudent = manager.findStudentById(studentId);
            if (existingStudent != null) {
                Grade existingGrade = existingStudent.findGradeByCourseCode(courseCode);
                if (existingGrade != null) {
                    int confirm = JOptionPane.showConfirmDialog(
                            this,
                            existingStudent.getName() + " is already assigned " + courseCode
                                    + " (Sem " + existingGrade.getSemester()
                                    + ", Marks: " + String.format("%.2f", existingGrade.getMarks())
                                    + ", Grade: " + existingGrade.getLetterGrade()
                                    + ").\nUpdate existing semester and marks?",
                            "Confirm Grade Update",
                            JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
            }

            Grade grade = manager.assignCourseAndMarks(
                    studentId, courseCode, semester, marks);

            Student student = manager.findStudentById(studentId);

            showMessage(
                    "Marks assigned successfully!\n"
                            + "Letter Grade: " + grade.getLetterGrade()
                            + "\nGrade Points: " + String.format("%.2f", grade.getGradePoint())
                            + "\nSemester GPA: "
                            + String.format("%.2f",
                                    manager.calculateStudentSemesterGPA(
                                            student, semester))
                            + "\nCGPA: "
                            + String.format("%.2f",
                                    manager.calculateStudentCGPA(student)));

            marksField.setText("");
            semesterField.setText("");

            refreshAllTables();

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ================= GPA / CGPA REPORT =================

    private JPanel createReportPanel() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));

        JPanel top = new JPanel();

        reportStudentCombo = new JComboBox<>();
        JButton generateButton = new JButton("Generate GPA Report");
        JButton allButton = new JButton("All Students Summary");

        top.add(new JLabel("Student ID:"));
        top.add(reportStudentCombo);
        top.add(generateButton);
        top.add(allButton);

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        generateButton.addActionListener(e -> {

            String id = (String) reportStudentCombo.getSelectedItem();

            if (id == null) {
                showError("No students available.");
                return;
            }

            Student student = manager.findStudentById(id);

            if (student == null) {
                showError("Student not found.");
                return;
            }

            StringBuilder report = new StringBuilder();

            report.append("STUDENT GPA AND CGPA REPORT\n");
            report.append("==============================\n\n");

            report.append("Student ID : ").append(student.getId()).append("\n");
            report.append("Name       : ").append(student.getName()).append("\n");
            report.append("Department : ").append(student.getDepartment()).append("\n");
            report.append("Year       : ").append(student.getYear()).append("\n");
            report.append("Email      : ").append(student.getEmail()).append("\n\n");

            report.append("COURSE DETAILS\n");
            report.append("------------------------------\n");

            if (student.getGrades().isEmpty()) {
                report.append("No courses assigned yet.\n\n");
            } else {
                for (int sem : student.getSemesters()) {
                    report.append("Semester ").append(sem)
                            .append(" (GPA: ")
                            .append(String.format("%.2f",
                                    manager.calculateStudentSemesterGPA(student, sem)))
                            .append(")\n");

                    for (Grade grade : student.getGradesBySemester(sem)) {
                        report.append("  Course: ")
                                .append(grade.getCourse().getCourseCode())
                                .append(" - ")
                                .append(grade.getCourse().getCourseName())
                                .append(" (")
                                .append(grade.getCourse().getFormattedCredits())
                                .append(" cr)\n");

                        report.append("  Marks: ")
                                .append(String.format("%.2f", grade.getMarks()))
                                .append(" | Grade: ")
                                .append(grade.getLetterGrade())
                                .append(" | Grade Points: ")
                                .append(String.format("%.2f", grade.getGradePoint()))
                                .append("\n\n");
                    }
                }
            }

            double cgpa = manager.calculateStudentCGPA(student);
            double totalCredits = student.getTotalCredits();
            String formattedCredits = (totalCredits == Math.rint(totalCredits))
                    ? String.format("%.0f", totalCredits)
                    : String.format("%.1f", totalCredits);

            report.append("Total Credits     : ").append(formattedCredits).append("\n");
            report.append("CGPA              : ").append(String.format("%.2f / 4.00", cgpa)).append("\n");
            report.append("Academic Standing : ")
                    .append(manager.getGradeCalculator().getAcademicStanding(cgpa))
                    .append("\n");

            reportArea.setText(report.toString());
            reportArea.setCaretPosition(0);
        });

        allButton.addActionListener(e -> {

            StringBuilder report = new StringBuilder();

            report.append("ALL STUDENTS GPA SUMMARY\n");
            report.append("==============================\n\n");

            if (manager.getAllStudents().isEmpty()) {
                report.append("No students registered yet.\n");
            } else {
                for (Student student : manager.getAllStudents()) {
                    double cgpa = manager.calculateStudentCGPA(student);
                    report.append(String.format("%-8s | %-20s | Courses: %2d | CGPA: %.2f | %s%n",
                            student.getId(),
                            student.getName(),
                            student.getGrades().size(),
                            cgpa,
                            manager.getGradeCalculator().getAcademicStanding(cgpa)));
                }
            }

            reportArea.setText(report.toString());
            reportArea.setCaretPosition(0);
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        return panel;
    }

    // ================= ACADEMIC GRADE SHEET =================

    private JPanel createGradeSheetPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(10, 8));

        JLabel titleLabel = new JLabel("Academic Grade Sheet", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        gradeSheetFilterCombo = new JComboBox<>();
        gradeSheetFilterCombo.setPreferredSize(new Dimension(170, 28));
        gradeSheetFilterCombo.addActionListener(e -> {
            if (!updatingGradeSheetFilter) {
                refreshGradeSheetTable();
            }
        });

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshAllTables());

        filterPanel.add(new JLabel("Filter by Student:"));
        filterPanel.add(gradeSheetFilterCombo);
        filterPanel.add(refreshButton);

        top.add(titleLabel, BorderLayout.WEST);
        top.add(filterPanel, BorderLayout.EAST);

        String[] columns = {
                "Student ID",
                "Student Name",
                "Course Name",
                "Marks",
                "Grade",
                "Grade Points",
                "Credits",
                "GPA",
                "CGPA"
        };

        gradeSheetModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        gradeSheetTable = new JTable(gradeSheetModel);
        gradeSheetTable.setRowHeight(24);
        gradeSheetTable.setFillsViewportHeight(true);
        gradeSheetTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gradeSheetTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        gradeSheetTable.getTableHeader().setReorderingAllowed(false);

        int[] columnWidths = { 90, 155, 245, 70, 60, 95, 65, 65, 65 };
        for (int i = 0; i < columnWidths.length; i++) {
            gradeSheetTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        DefaultTableCellRenderer leftRenderer = createPaddedRenderer(SwingConstants.LEFT);
        DefaultTableCellRenderer centerRenderer = createPaddedRenderer(SwingConstants.CENTER);
        DefaultTableCellRenderer rightRenderer = createPaddedRenderer(SwingConstants.RIGHT);

        gradeSheetTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        gradeSheetTable.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);
        gradeSheetTable.getColumnModel().getColumn(2).setCellRenderer(leftRenderer);
        gradeSheetTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        gradeSheetTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        gradeSheetTable.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
        gradeSheetTable.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);
        gradeSheetTable.getColumnModel().getColumn(7).setCellRenderer(rightRenderer);
        gradeSheetTable.getColumnModel().getColumn(8).setCellRenderer(rightRenderer);

        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 6, 4, 6)));

        gradeSheetSummaryLabel = new JLabel(" ");
        gradeSheetSummaryLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        summaryPanel.add(gradeSheetSummaryLabel, BorderLayout.WEST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(gradeSheetTable), BorderLayout.CENTER);
        panel.add(summaryPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshGradeSheetTable() {

        if (gradeSheetModel == null || gradeSheetFilterCombo == null)
            return;

        gradeSheetModel.setRowCount(0);

        String selected = (String) gradeSheetFilterCombo.getSelectedItem();
        boolean showAll = (selected == null || "All Students".equals(selected));

        int studentsShown = 0;
        int totalCourseRecords = 0;
        int gradedStudents = 0;
        double cgpaSum = 0.0;

        if (showAll) {
            for (Student student : manager.getAllStudents()) {
                studentsShown++;
                totalCourseRecords += addGradeSheetRowsForStudent(student);
                if (!student.getGrades().isEmpty()) {
                    gradedStudents++;
                    cgpaSum += manager.calculateStudentCGPA(student);
                }
            }

            if (gradeSheetSummaryLabel != null) {
                double avgCgpa = gradedStudents > 0 ? (cgpaSum / gradedStudents) : 0.0;
                gradeSheetSummaryLabel.setText(String.format(
                        "Students Shown: %d   |   Course Records: %d   |   Average CGPA: %.2f / 4.00   |   Scale: %s",
                        studentsShown,
                        totalCourseRecords,
                        avgCgpa,
                        manager.getGradeCalculator().getScaleName()));
            }
        } else {
            Student student = manager.findStudentById(selected);
            if (student != null) {
                totalCourseRecords = addGradeSheetRowsForStudent(student);
                double cgpa = manager.calculateStudentCGPA(student);
                double totalCredits = student.getTotalCredits();
                String formattedCredits = (totalCredits == Math.rint(totalCredits))
                        ? String.format("%.0f", totalCredits)
                        : String.format("%.1f", totalCredits);

                if (gradeSheetSummaryLabel != null) {
                    gradeSheetSummaryLabel.setText(String.format(
                            "Student: %s (%s)   |   Courses: %d   |   Total Credits: %s   |   CGPA: %.2f / 4.00   |   Standing: %s",
                            student.getId(),
                            student.getName(),
                            totalCourseRecords,
                            formattedCredits,
                            cgpa,
                            manager.getGradeCalculator().getAcademicStanding(cgpa)));
                }
            } else if (gradeSheetSummaryLabel != null) {
                gradeSheetSummaryLabel.setText("No matching student record found.");
            }
        }
    }

    private int addGradeSheetRowsForStudent(Student student) {

        double cgpa = manager.calculateStudentCGPA(student);
        List<Integer> semesters = student.getSemesters();

        if (semesters.isEmpty()) {
            gradeSheetModel.addRow(new Object[] {
                    student.getId(),
                    student.getName(),
                    "(No courses assigned)",
                    "-",
                    "-",
                    "-",
                    "0",
                    String.format("%.2f", 0.0),
                    String.format("%.2f", 0.0)
            });
            return 0;
        }

        int count = 0;
        for (int sem : semesters) {
            double semGpa = manager.calculateStudentSemesterGPA(student, sem);
            for (Grade grade : student.getGradesBySemester(sem)) {
                String courseDisplay = grade.getCourse().getCourseName() + " (Sem " + sem + ")";
                gradeSheetModel.addRow(new Object[] {
                        student.getId(),
                        student.getName(),
                        courseDisplay,
                        String.format("%.2f", grade.getMarks()),
                        grade.getLetterGrade(),
                        String.format("%.2f", grade.getGradePoint()),
                        grade.getCourse().getFormattedCredits(),
                        String.format("%.2f", semGpa),
                        String.format("%.2f", cgpa)
                });
                count++;
            }
        }
        return count;
    }

    // ================= GRADING SCALE =================

    private JPanel createGradingScalePanel() {

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 4));
        JLabel titleLabel = new JLabel("Customizable 4.0 Grading Scale", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel subtitleLabel = new JLabel(
                "Active Scale: " + manager.getGradeCalculator().getScaleName()
                        + "   (Stored in data/grading_scale.csv)");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        top.add(titleLabel, BorderLayout.NORTH);
        top.add(subtitleLabel, BorderLayout.SOUTH);

        String[] columns = {
                "Letter Grade",
                "Min Marks (%)",
                "Max Marks (%)",
                "Grade Point",
                "Description"
        };

        gradingScaleModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        gradingScaleTable = new JTable(gradingScaleModel);
        gradingScaleTable.setRowHeight(24);
        gradingScaleTable.setFillsViewportHeight(true);
        gradingScaleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gradingScaleTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        gradingScaleTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer leftRenderer = createPaddedRenderer(SwingConstants.LEFT);
        DefaultTableCellRenderer centerRenderer = createPaddedRenderer(SwingConstants.CENTER);
        DefaultTableCellRenderer rightRenderer = createPaddedRenderer(SwingConstants.RIGHT);

        gradingScaleTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        gradingScaleTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        gradingScaleTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        gradingScaleTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        gradingScaleTable.getColumnModel().getColumn(4).setCellRenderer(leftRenderer);

        int[] columnWidths = { 110, 120, 120, 110, 260 };
        for (int i = 0; i < columnWidths.length; i++) {
            gradingScaleTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        gradingScaleTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                loadSelectedScaleBandIntoForm(false);
            }
        });

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Edit Grade Band"),
                BorderFactory.createEmptyBorder(6, 10, 8, 10)));

        JPanel formGrid = new JPanel(new GridLayout(2, 5, 10, 4));
        formGrid.add(new JLabel("Letter Grade"));
        formGrid.add(new JLabel("Min Marks (%)"));
        formGrid.add(new JLabel("Max Marks (%)"));
        formGrid.add(new JLabel("Grade Point (0.0-4.0)"));
        formGrid.add(new JLabel("Description"));

        scaleLetterField = new JTextField();
        scaleLetterField.setEditable(false);
        scaleMinField = new JTextField();
        scaleMaxField = new JTextField();
        scalePointField = new JTextField();
        scaleDescField = new JTextField();

        formGrid.add(scaleLetterField);
        formGrid.add(scaleMinField);
        formGrid.add(scaleMaxField);
        formGrid.add(scalePointField);
        formGrid.add(scaleDescField);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        JButton editButton = new JButton("Edit");
        JButton saveButton = new JButton("Save");
        JButton resetButton = new JButton("Reset");

        editButton.addActionListener(e -> {
            if (loadSelectedScaleBandIntoForm(true)) {
                scaleMinField.requestFocusInWindow();
            }
        });
        saveButton.addActionListener(e -> saveGradingScaleBand());
        resetButton.addActionListener(e -> resetGradingScale());

        buttonsPanel.add(editButton);
        buttonsPanel.add(saveButton);
        buttonsPanel.add(resetButton);

        JLabel noteLabel = new JLabel(
                "<html>Note: Max Marks (%) auto-aligns with the next higher band to prevent gaps.<br>"
                        + "Saving or resetting recalculates all student grades, GPAs, and CGPAs.</html>",
                SwingConstants.CENTER);
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        noteLabel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        bottomPanel.add(formGrid, BorderLayout.NORTH);
        bottomPanel.add(buttonsPanel, BorderLayout.CENTER);
        bottomPanel.add(noteLabel, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(gradingScaleTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshGradingScaleTable() {

        if (gradingScaleModel == null)
            return;

        String prevLetter = null;
        int prevRow = gradingScaleTable.getSelectedRow();
        if (prevRow >= 0 && prevRow < gradingScaleModel.getRowCount()) {
            prevLetter = gradingScaleModel.getValueAt(prevRow, 0).toString();
        }

        gradingScaleModel.setRowCount(0);
        for (GradeScaleEntry entry : manager.getGradeCalculator().getScaleEntries()) {
            gradingScaleModel.addRow(new Object[] {
                    entry.getLetterGrade(),
                    String.format("%.2f", entry.getMinMarks()),
                    String.format("%.2f", entry.getMaxMarks()),
                    String.format("%.2f", entry.getGradePoint()),
                    entry.getDescription()
            });
        }

        if (prevLetter != null) {
            selectScaleRowByLetter(prevLetter);
        }
    }

    private void selectScaleRowByLetter(String letterGrade) {

        for (int i = 0; i < gradingScaleModel.getRowCount(); i++) {
            if (gradingScaleModel.getValueAt(i, 0).toString().equalsIgnoreCase(letterGrade)) {
                gradingScaleTable.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private boolean loadSelectedScaleBandIntoForm(boolean warnIfUnselected) {

        int row = gradingScaleTable.getSelectedRow();
        if (row < 0) {
            if (warnIfUnselected) {
                showError("Please select a grade band row from the table to edit.");
            }
            return false;
        }

        scaleLetterField.setText(gradingScaleModel.getValueAt(row, 0).toString());
        scaleMinField.setText(gradingScaleModel.getValueAt(row, 1).toString());
        scaleMaxField.setText(gradingScaleModel.getValueAt(row, 2).toString());
        scalePointField.setText(gradingScaleModel.getValueAt(row, 3).toString());
        scaleDescField.setText(gradingScaleModel.getValueAt(row, 4).toString());
        return true;
    }

    private void saveGradingScaleBand() {

        if (!(manager.getGradeCalculator() instanceof StandardGradeCalculator)) {
            showError("The active grading scale cannot be modified.");
            return;
        }

        String letter = scaleLetterField.getText().trim().toUpperCase();
        if (letter.isEmpty()) {
            showError("Please select a grade band and click Edit before saving.");
            return;
        }

        double minMarks;
        double maxMarks;
        double gradePoint;

        try {
            minMarks = Double.parseDouble(scaleMinField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Min Marks must be a valid number between 0 and 100.");
            return;
        }

        try {
            maxMarks = Double.parseDouble(scaleMaxField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Max Marks must be a valid number between 0 and 100.");
            return;
        }

        try {
            gradePoint = Double.parseDouble(scalePointField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Grade Point must be a valid number between 0.0 and 4.0.");
            return;
        }

        if (!InputValidator.isValidMarks(minMarks) || !InputValidator.isValidMarks(maxMarks)) {
            showError("Min Marks and Max Marks must both be between 0 and 100.");
            return;
        }
        if (minMarks > maxMarks) {
            showError("Min Marks cannot be greater than Max Marks.");
            return;
        }
        if (Double.isNaN(gradePoint) || Double.isInfinite(gradePoint)
                || gradePoint < 0.0 || gradePoint > 4.0) {
            showError("Grade Point must be between 0.0 and 4.0.");
            return;
        }

        String description = scaleDescField.getText().trim();
        StandardGradeCalculator standardCalc = (StandardGradeCalculator) manager.getGradeCalculator();

        try {
            standardCalc.updateBand(letter, minMarks, gradePoint, description);
            manager.recalculateAllGradesAndSave();
            refreshAllTables();
            selectScaleRowByLetter(letter);
            loadSelectedScaleBandIntoForm(false);

            showMessage("Grade band '" + letter + "' updated and saved to CSV!\n"
                    + "All student grades, GPAs, CGPAs, and the Academic Grade Sheet have been recalculated.");
        } catch (IllegalArgumentException ex) {
            showError("Could not update grade band: " + ex.getMessage());
        }
    }

    private void resetGradingScale() {

        if (!(manager.getGradeCalculator() instanceof StandardGradeCalculator)) {
            showError("The active grading scale cannot be reset.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Reset the grading scale to the default 4.0 scale and recalculate all student grades?",
                "Confirm Grading Scale Reset",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        StandardGradeCalculator standardCalc = (StandardGradeCalculator) manager.getGradeCalculator();
        standardCalc.resetToDefaultScale();
        manager.recalculateAllGradesAndSave();
        refreshAllTables();

        scaleLetterField.setText("");
        scaleMinField.setText("");
        scaleMaxField.setText("");
        scalePointField.setText("");
        scaleDescField.setText("");

        showMessage("Grading scale reset to the default 4.0 scale!\n"
                + "All student grades, GPAs, CGPAs, and CSV files have been updated.");
    }

    // ================= REFRESH TABLES =================

    private void refreshAllTables() {

        refreshDashboard();
        refreshStudentTable();
        refreshCourseTable();
        refreshCombos();
        refreshGradeSheetTable();
        refreshGradingScaleTable();
    }

    private void refreshDashboard() {

        if (dashboardStudentsLabel != null) {
            dashboardStudentsLabel.setText(String.valueOf(manager.getAllStudents().size()));
        }
        if (dashboardCoursesLabel != null) {
            dashboardCoursesLabel.setText(String.valueOf(manager.getAllCourses().size()));
        }
    }

    private void selectStudentRowById(String id) {

        for (int i = 0; i < studentModel.getRowCount(); i++) {
            if (studentModel.getValueAt(i, 0).toString().equalsIgnoreCase(id)) {
                studentTable.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private void refreshStudentTable() {

        if (studentModel == null)
            return;

        studentModel.setRowCount(0);

        for (Student student : manager.getAllStudents()) {
            addStudentRow(student);
        }
    }

    private void addStudentRow(Student student) {

        studentModel.addRow(new Object[] {
                student.getId(),
                student.getName(),
                student.getDepartment(),
                student.getYear(),
                student.getEmail(),
                student.getGrades().size(),
                String.format("%.2f",
                        manager.calculateStudentCGPA(student))
        });
    }

    private void refreshCourseTable() {

        if (courseModel == null)
            return;

        courseModel.setRowCount(0);

        for (Course course : manager.getAllCourses()) {

            courseModel.addRow(new Object[] {
                    course.getCourseCode(),
                    course.getCourseName(),
                    course.getFormattedCredits()
            });
        }
    }

    private void refreshCombos() {

        if (studentCombo != null) {
            String prevStudent = (String) studentCombo.getSelectedItem();
            studentCombo.removeAllItems();
            for (Student student : manager.getAllStudents()) {
                studentCombo.addItem(student.getId());
            }
            if (prevStudent != null && manager.findStudentById(prevStudent) != null) {
                studentCombo.setSelectedItem(prevStudent);
            }
        }

        if (courseCombo != null) {
            String prevCourse = (String) courseCombo.getSelectedItem();
            courseCombo.removeAllItems();
            for (Course course : manager.getAllCourses()) {
                courseCombo.addItem(course.getCourseCode());
            }
            if (prevCourse != null && manager.findCourseByCode(prevCourse) != null) {
                courseCombo.setSelectedItem(prevCourse);
            }
        }

        if (reportStudentCombo != null) {
            String prevReportStudent = (String) reportStudentCombo.getSelectedItem();
            reportStudentCombo.removeAllItems();
            for (Student student : manager.getAllStudents()) {
                reportStudentCombo.addItem(student.getId());
            }
            if (prevReportStudent != null && manager.findStudentById(prevReportStudent) != null) {
                reportStudentCombo.setSelectedItem(prevReportStudent);
            }
        }

        if (gradeSheetFilterCombo != null) {
            updatingGradeSheetFilter = true;
            try {
                String prevFilter = (String) gradeSheetFilterCombo.getSelectedItem();
                gradeSheetFilterCombo.removeAllItems();
                gradeSheetFilterCombo.addItem("All Students");
                for (Student student : manager.getAllStudents()) {
                    gradeSheetFilterCombo.addItem(student.getId());
                }
                if (prevFilter != null
                        && !"All Students".equals(prevFilter)
                        && manager.findStudentById(prevFilter) != null) {
                    gradeSheetFilterCombo.setSelectedItem(prevFilter);
                } else {
                    gradeSheetFilterCombo.setSelectedItem("All Students");
                }
            } finally {
                updatingGradeSheetFilter = false;
            }
        }
    }

    private void clearStudentFields() {

        nameField.setText("");
        departmentField.setText("");
        yearField.setText("");
        emailField.setText("");
    }

    private DefaultTableCellRenderer createPaddedRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(alignment);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            StudentManagementGUI gui = new StudentManagementGUI();

            gui.setVisible(true);
        });
    }
}
