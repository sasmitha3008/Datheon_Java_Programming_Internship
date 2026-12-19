# Student Grade Management System (Java OOP)

A complete **Student Grade Management System** built in Java using Object-Oriented Programming (OOP) principles for the **DATH(E)ON Internship — Task 1**, featuring both a **Java Swing desktop GUI** (`StudentManagementGUI`) and an **interactive console interface** (`Main`).

It enables teachers and administrators to register students, manage courses, record marks, automatically compute grades, grade points, semester GPA, and cumulative GPA (CGPA) on a customizable 4.0 scale, generate formatted academic grade sheet reports, and persist all records locally using CSV files with zero external dependencies.

---

## Features

### 1. Student Management
- Register new students with auto-generated **unique student IDs** (`STU001`, `STU002`, ...).
- Store full name, department, academic year (1–6), and validated email address.
- View all registered students in a formatted summary table with course count and CGPA.
- Search students by ID to view full profile details and enrolled courses/grades.
- Update student details selectively (press **Enter** to keep any existing field).
- Delete student records (with confirmation prompt and automatic cleanup of their grade records).

### 2. Course Management
- Add new courses with unique course codes (e.g., `CS101`), names, and credit values (`> 0` to `10`, supports decimals like `3.5`).
- Assign courses, semester numbers (1–12), and marks (0–100) to students.
- Update marks/semester cleanly if a student is already assigned that course.

### 3. Grade, GPA & CGPA Calculation
- Automatically determines letter grades and grade points from marks.
- Computes **semester-weighted GPA** and **cumulative GPA (CGPA)** across all semesters.
- Uses a **documented, customizable 4.0 grading scale** stored in `data/grading_scale.csv`.
- Customizing or resetting the grading scale automatically recalculates and saves all existing students' grades, GPAs, and CGPAs.
- Displays academic standing (e.g., *Dean's List / First Class Honors*, *Second Class Upper*, *Good Standing*, *Academic Probation*).

### 4. Input Validation & Crash-Free Handling
- Marks must be numeric and between `0` and `100` inclusive.
- Student IDs are auto-generated and guaranteed unique (even across restarts and deletions).
- Rejects empty or invalid student names, departments, emails, years, semesters, course codes, and credits.
- Line-based input parsing handles non-numeric inputs (`abc`, symbols) and EOF gracefully without crashing.

### 5. Formatted Academic Grade Sheet
- Generates aligned ASCII tabular reports for either a **single student** or **all students**.
- Contains all required columns:
  - `Student ID`
  - `Student Name`
  - `Course Name`
  - `Marks`
  - `Grade`
  - `Grade Points`
  - `Credits`
  - `GPA`
  - `CGPA`

### 6. Local CSV Persistence
- Automatically saves and loads all records from `data/`:
  - `data/students.csv`
  - `data/courses.csv`
  - `data/grades.csv`
  - `data/grading_scale.csv`
- Pre-populated with realistic sample records so you can explore the system immediately.
- Uses UTF-8 encoding and proper RFC-4180 CSV escaping/parsing.

### 7. Java Swing Desktop GUI (`StudentManagementGUI`)
Includes 7 integrated tabs sharing the exact same `StudentManager` backend and CSV files:
1. **Dashboard:** Live totals for registered students and courses with a refresh button.
2. **Students:** Register, view, search, update, and delete students using a form and interactive `JTable`.
3. **Courses:** Add courses and inspect the course catalog table.
4. **Assign Marks:** Select student/course dropdowns, enter semester and marks, with overwrite confirmation for existing grades.
5. **GPA / CGPA:** Generate detailed per-student GPA/CGPA reports (with semester breakdown and academic standing) or an all-students summary.
6. **Academic Grade Sheet:** Full 9-column `JTable` with `All Students` / individual Student ID filtering, summary bar, and automatic live refresh.
7. **Grading Scale:** View, **Edit**, **Save**, and **Reset** the customizable 4.0 grading scale with automatic recalculation of all existing grades, GPAs, CGPAs, and CSV persistence.

---

## Mandatory OOP Architecture

| OOP Concept | How It Is Implemented |
|---|---|
| **Encapsulation** | All fields across `Person`, `Student`, `Course`, `Grade`, and `GradeScaleEntry` are `private`, accessed via validated getters/setters. `Student.getGrades()` returns an unmodifiable list to protect internal state. |
| **Abstraction** | `abstract class Person`, `abstract class GradeCalculator`, and `interface DataStorage` define clean contracts decoupled from implementation details. |
| **Inheritance** | `Student extends Person`, `StandardGradeCalculator extends GradeCalculator`, and `StudentManagementGUI extends JFrame`. `CsvStorageManager implements DataStorage`. |
| **Polymorphism** | Method overriding (`@Override` on `getRole()`, `getSummary()`, `toString()`, `determineLetterGrade()`, `determineGradePoint()`, `getScaleName()`, `getScaleEntries()`). `StudentManager` operates on abstract `GradeCalculator` and `DataStorage` references, and displays `Person` references polymorphically. |
| **Classes & Objects** | Clean separation of concerns across 13 dedicated `.java` source files. |
| **Constructors, Getters & Setters** | Every model class provides validated constructors and accessors. |

### Project Structure

```text
Student-Grade-Management-System/
├── src/
│   ├── Person.java                   # Abstract base class (id, name, email)
│   ├── Student.java                  # Extends Person (department, year, grades)
│   ├── Course.java                   # Course entity (code, name, credits)
│   ├── Grade.java                    # Enrollment & calculated grade record
│   ├── GradeScaleEntry.java          # One configurable band in the 4.0 scale
│   ├── GradeCalculator.java          # Abstract grade/GPA/CGPA calculator
│   ├── StandardGradeCalculator.java  # Concrete customizable 4.0 scale calculator
│   ├── DataStorage.java              # Storage abstraction interface
│   ├── CsvStorageManager.java        # UTF-8 CSV persistence implementation
│   ├── InputValidator.java           # Validation & safe console input helpers
│   ├── StudentManager.java           # Core business logic & report generator
│   ├── StudentManagementGUI.java     # Java Swing GUI (7 tabs)
│   └── Main.java                     # Console entry point & 10-option menu
├── data/
│   ├── students.csv                  # Sample student records
│   ├── courses.csv                   # Sample course records
│   ├── grades.csv                    # Sample course enrollments & marks
│   └── grading_scale.csv             # Customizable 4.0 grading scale
├── bin/                              # Compiled .class files (created by javac)
└── README.md                         # Project documentation
```

---

## Documented 4.0 Grading Scale

| Letter Grade | Marks Range | Grade Point | Description |
|---|---|---|---|
| `A` | 90.00 – 100.00 | 4.00 | Excellent |
| `A-` | 85.00 – 89.99 | 3.70 | Very Good |
| `B+` | 80.00 – 84.99 | 3.30 | Good Plus |
| `B` | 75.00 – 79.99 | 3.00 | Good |
| `B-` | 70.00 – 74.99 | 2.70 | Above Average |
| `C+` | 65.00 – 69.99 | 2.30 | Satisfactory Plus |
| `C` | 60.00 – 64.99 | 2.00 | Satisfactory |
| `C-` | 55.00 – 59.99 | 1.70 | Marginal Pass |
| `D` | 50.00 – 54.99 | 1.00 | Minimum Pass |
| `F` | 0.00 – 49.99 | 0.00 | Fail |

> **Range matching note:** Marks are evaluated downward from the highest `minMarks` threshold (e.g., `marks >= 90` → `A`, `marks >= 85` → `A-`) so there are no floating-point gaps between bands (e.g., `89.995` cleanly maps to `A-`).

### How to Customize the Grading Scale
1. **Via the Java Swing GUI (Recommended):**
   - Open the **`Grading Scale`** tab.
   - Select a grade band row, click **Edit**, adjust **Min Marks (%)**, **Max Marks (%)**, **Grade Point (0.0–4.0)**, or **Description**, and click **Save**.
   - Click **Reset** at any time to restore the default 4.0 grading scale.
   - Max bounds auto-align to stay gap-free with the next higher band, and all student grades, GPAs, CGPAs, and the **Academic Grade Sheet** recalculate and save to `data/grading_scale.csv` and `data/grades.csv` automatically.
2. **Via the Console Application Menu:**
   - Select **Option 8 (`Calculate GPA and CGPA`)** → **Option 3 (`View / Customize 4.0 Grading Scale`)**.
   - Update any grade band's minimum marks and grade point (0.0–4.0), or reset to the default 4.0 scale.
3. **Directly via CSV:**
   - Edit `data/grading_scale.csv` before launching the program; it will load and apply your custom scale automatically on startup.

### GPA & CGPA Formulas
- **Semester GPA** = $\dfrac{\sum (\text{Grade Point}_i \times \text{Credits}_i)}{\sum \text{Credits}_i}$ for courses in that semester.
- **Cumulative GPA (CGPA)** = $\dfrac{\sum (\text{Grade Point}_i \times \text{Credits}_i)}{\sum \text{Credits}_i}$ across all enrolled courses in all semesters.

---

## Main Menu

```text
1. Register Student
2. View Students
3. Search Student
4. Update Student
5. Delete Student
6. Add Course
7. Assign Course and Marks
8. Calculate GPA and CGPA
9. Print Academic Grade Sheet
10. Exit
```

---

## Sample Data Included

The `data/` directory currently includes **4 sample students**, **8 courses**, and **16 grade records** spanning two semesters:

| Student ID | Name | Department | Year | Sem 1 GPA | Sem 2 GPA | CGPA |
|---|---|---|---|---|---|---|
| `STU001` | Aarav Perera | Computer Science | 2 | 3.65 | 3.49 | **3.55** |
| `STU002` | Nethmi Fernando | Software Engineering | 3 | 3.88 | 3.65 | **3.75** |
| `STU003` | Kavindu Silva | Information Technology | 1 | 1.91 | — | **1.91** |
| `STU004` | Maya Wijesekera | Data Science | 2 | 3.15 | 1.14 | **2.07** |

---

## How to Compile and Run

### Prerequisites
- **Java Development Kit (JDK) 8 or later** installed (tested with **JDK 26.0.1**).
- No external libraries or paid APIs are required.

Verify Java is installed:
```bash
javac -version
java -version
```

---

### Option 1: Using the Terminal (`javac` and `java`)

Open a terminal in the project root folder (`Student-Grade-Management-System/`):

#### Compile (Run First)

Windows (PowerShell):
```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
javac -d bin src\*.java
```

Windows (Command Prompt / CMD):
```cmd
if not exist bin mkdir bin
javac -d bin src\*.java
```

macOS / Linux:
```bash
mkdir -p bin
javac -d bin src/*.java
```

#### Launch the Java Swing GUI (Recommended)
```bash
java -cp bin StudentManagementGUI
```

#### Launch the Console Application
```bash
java -cp bin Main
```

> **Note:** Always run `java -cp bin ...` from the project root directory so both the GUI and console app read and write records inside `data/`.

---

### Option 2: Using VS Code

1. Open **VS Code** and select **File → Open Folder…** → choose `Student-Grade-Management-System`.
2. Install the **Extension Pack for Java** (by Microsoft) if you haven't already.
3. To launch the **Java Swing GUI**, open `src/StudentManagementGUI.java` and click **Run** directly above `public static void main(String[] args)` (or press **F5**).
4. To launch the **Console Application**, open `src/Main.java` and click **Run** above `public static void main(String[] args)`.
5. Alternatively, open the integrated terminal in VS Code (**Ctrl + `**) and run the `javac` and `java` commands from Option 1 above.

---

## Expected Sample Output

### Startup & Main Menu
```text
====================================================================
         STUDENT GRADE MANAGEMENT SYSTEM (JAVA OOP)
               DATH(E)ON Internship - Task 1
====================================================================
Loaded 4 student(s), 7 course(s). Data storage: data/*.csv

====================== MAIN MENU ======================
  1. Register Student
  2. View Students
  3. Search Student
  4. Update Student
  5. Delete Student
  6. Add Course
  7. Assign Course and Marks
  8. Calculate GPA and CGPA
  9. Print Academic Grade Sheet
 10. Exit
=======================================================
Enter your choice (1-10):
```

### Option 2: View Students
```text
--- All Registered Students ---

+------------+----------------------+--------------------------+------+----------------------------------+---------+--------+
| Student ID | Student Name         | Department               | Year | Email                            | Courses | CGPA   |
+------------+----------------------+--------------------------+------+----------------------------------+---------+--------+
| STU001     | Aarav Perera         | Computer Science         | 2    | aarav.perera@university.edu      | 4       |   3.52 |
| STU002     | Nethmi Fernando      | Software Engineering     | 3    | nethmi.fernando@university.edu   | 4       |   3.75 |
| STU003     | Kavindu Silva        | Information Technology   | 1    | kavindu.silva@university.edu     | 3       |   1.91 |
| STU004     | Maya Wijesekera      | Data Science             | 2    | maya.wijesekera@university.edu   | 4       |   2.07 |
+------------+----------------------+--------------------------+------+----------------------------------+---------+--------+
Total Registered Students: 4
```

### Option 3: Search Student (`STU001`)
```text
------------------------------------------------------------
  ROLE       : Student
  Student ID : STU001
  Name       : Aarav Perera
  Department : Computer Science
  Year       : 2
  Email      : aarav.perera@university.edu
  Credits    : 13
  CGPA       : 3.52 (Second Class Upper)
------------------------------------------------------------
  Enrolled Courses & Grades:
  +------+----------+------------------------------+--------+-------+-----------+---------+
  | Sem  | Code     | Course Name                  |  Marks | Grade | Grade Pts | Credits |
  +------+----------+------------------------------+--------+-------+-----------+---------+
  | 1    | CS101    | Introduction to Programming  |  92.00 | A     |      4.00 |       3 |
  | 1    | MATH101  | Calculus I                   |  81.50 | B+    |      3.30 |       3 |
  | 2    | CS102    | Data Structures              |  88.00 | A-    |      3.70 |       4 |
  | 2    | DB201    | Database Systems             |  77.00 | B     |      3.00 |       3 |
  +------+----------+------------------------------+--------+-------+-----------+---------+
```

### Option 8: Calculate GPA and CGPA (`STU001`)
```text
============================================================
                 GPA & CGPA SUMMARY REPORT
============================================================
  Student ID : STU001
  Name       : Aarav Perera
  Department : Computer Science
  Scale      : Standard Customizable 4.0 Scale
------------------------------------------------------------
  +----------+---------+-----------------+--------+
  | Semester | Courses | Total Credits   |    GPA |
  +----------+---------+-----------------+--------+
  | 1        | 2       |               6 |   3.65 |
  | 2        | 2       |               7 |   3.40 |
  +----------+---------+-----------------+--------+
  Total Credits Attempted : 13
  Cumulative GPA (CGPA)   : 3.52 / 4.00
  Academic Standing       : Second Class Upper
============================================================
```

### Option 9: Complete Academic Grade Sheet (All Students)
```text
=================================================================================================================================
                                           COMPLETE ACADEMIC GRADE SHEET (ALL STUDENTS)
=================================================================================================================================
  Grading Scale: Standard Customizable 4.0 Scale
+------------+--------------------+--------------------------------+---------+-------+--------------+---------+--------+--------+
| Student ID | Student Name       | Course Name                    |   Marks | Grade | Grade Points | Credits |    GPA |   CGPA |
+------------+--------------------+--------------------------------+---------+-------+--------------+---------+--------+--------+
| STU001     | Aarav Perera       | Introduction to Programming... |   92.00 | A     |         4.00 |       3 |   3.65 |   3.52 |
| STU001     | Aarav Perera       | Calculus I (S1)                |   81.50 | B+    |         3.30 |       3 |   3.65 |   3.52 |
| STU001     | Aarav Perera       | Data Structures (S2)           |   88.00 | A-    |         3.70 |       4 |   3.40 |   3.52 |
| STU001     | Aarav Perera       | Database Systems (S2)          |   77.00 | B     |         3.00 |       3 |   3.40 |   3.52 |
+------------+--------------------+--------------------------------+---------+-------+--------------+---------+--------+--------+
| STU002     | Nethmi Fernando    | Software Engineering (S1)      |   94.50 | A     |         4.00 |       3 |   3.88 |   3.75 |
| STU002     | Nethmi Fernando    | Technical Writing (S1)         |   86.00 | A-    |         3.70 |       2 |   3.88 |   3.75 |
| STU002     | Nethmi Fernando    | Database Systems (S2)          |   91.00 | A     |         4.00 |       3 |   3.65 |   3.75 |
| STU002     | Nethmi Fernando    | Computer Networks (S2)         |   83.00 | B+    |         3.30 |       3 |   3.65 |   3.75 |
+------------+--------------------+--------------------------------+---------+-------+--------------+---------+--------+--------+
| STU003     | Kavindu Silva      | Introduction to Programming... |   68.00 | C+    |         2.30 |       3 |   1.91 |   1.91 |
| STU003     | Kavindu Silva      | Calculus I (S1)                |   52.00 | D     |         1.00 |       3 |   1.91 |   1.91 |
| STU003     | Kavindu Silva      | Technical Writing (S1)         |   72.50 | B-    |         2.70 |       2 |   1.91 |   1.91 |
+------------+--------------------+--------------------------------+---------+-------+--------------+---------+--------+--------+
| STU004     | Maya Wijesekera    | Calculus I (S1)                |   78.00 | B     |         3.00 |       3 |   3.15 |   2.07 |
| STU004     | Maya Wijesekera    | Introduction to Programming... |   84.00 | B+    |         3.30 |       3 |   3.15 |   2.07 |
| STU004     | Maya Wijesekera    | Data Structures (S2)           |   62.00 | C     |         2.00 |       4 |   1.14 |   2.07 |
| STU004     | Maya Wijesekera    | Computer Networks (S2)         |   45.00 | F     |         0.00 |       3 |   1.14 |   2.07 |
+------------+--------------------+--------------------------------+---------+-------+--------------+---------+--------+--------+
  Total Students: 4   |   Total Course Grade Records: 15   |   Average CGPA: 2.81 / 4.00
  Note: GPA column shows the student's weighted GPA for that course's semester; CGPA is cumulative across all semesters.
=================================================================================================================================
```
