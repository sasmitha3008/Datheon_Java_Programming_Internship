import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Centralized input validation and safe console reading utility.
 * Ensures invalid user inputs are caught and re-prompted without crashing.
 */
public final class InputValidator {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,59}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern COURSE_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9-]{2,15}$");

    private InputValidator() {
        // Utility class
    }

    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidCourseCode(String code) {
        return code != null && COURSE_CODE_PATTERN.matcher(code.trim()).matches();
    }

    public static boolean isValidYear(int year) {
        return year >= 1 && year <= 6;
    }

    public static boolean isValidSemester(int semester) {
        return semester >= 1 && semester <= 12;
    }

    public static boolean isValidCredits(double credits) {
        return !Double.isNaN(credits) && !Double.isInfinite(credits)
                && credits > 0.0 && credits <= 10.0;
    }

    public static boolean isValidMarks(double marks) {
        return !Double.isNaN(marks) && !Double.isInfinite(marks)
                && marks >= 0.0 && marks <= 100.0;
    }

    /**
     * Reads a raw trimmed line from the scanner.
     * Throws {@link NoSuchElementException} on EOF so the main loop can exit cleanly.
     */
    public static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Input stream closed.");
        }
        return scanner.nextLine().trim();
    }

    public static String readNonEmptyString(Scanner scanner, String prompt, String fieldName) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("[ERROR] " + fieldName + " cannot be empty. Please try again.");
        }
    }

    public static String readValidName(Scanner scanner, String prompt) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (value.isEmpty()) {
                System.out.println("[ERROR] Student name cannot be empty. Please try again.");
            } else if (!isValidName(value)) {
                System.out.println("[ERROR] Name must be 2-60 characters and contain only letters, spaces, '.', ''', or '-'.");
            } else {
                return value;
            }
        }
    }

    public static String readValidNameOrKeep(Scanner scanner, String prompt, String currentValue) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (value.isEmpty()) {
                return currentValue;
            }
            if (!isValidName(value)) {
                System.out.println("[ERROR] Name must be 2-60 characters and contain only letters, spaces, '.', ''', or '-'.");
            } else {
                return value;
            }
        }
    }

    public static String readValidDepartment(Scanner scanner, String prompt) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (value.isEmpty()) {
                System.out.println("[ERROR] Department cannot be empty. Please try again.");
            } else if (value.length() < 2 || value.length() > 60) {
                System.out.println("[ERROR] Department must be between 2 and 60 characters.");
            } else {
                return value;
            }
        }
    }

    public static String readValidDepartmentOrKeep(Scanner scanner, String prompt, String currentValue) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (value.isEmpty()) {
                return currentValue;
            }
            if (value.length() < 2 || value.length() > 60) {
                System.out.println("[ERROR] Department must be between 2 and 60 characters.");
            } else {
                return value;
            }
        }
    }

    public static String readValidEmail(Scanner scanner, String prompt) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (isValidEmail(value)) {
                return value;
            }
            System.out.println("[ERROR] Please enter a valid email address (e.g., student@university.edu).");
        }
    }

    public static String readValidEmailOrKeep(Scanner scanner, String prompt, String currentValue) {
        while (true) {
            String value = readLine(scanner, prompt);
            if (value.isEmpty()) {
                return currentValue;
            }
            if (isValidEmail(value)) {
                return value;
            }
            System.out.println("[ERROR] Please enter a valid email address (e.g., student@university.edu).");
        }
    }

    public static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            String raw = readLine(scanner, prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("[ERROR] Please enter a whole number between %d and %d.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Invalid number. Please enter a valid integer.");
            }
        }
    }

    public static int readIntInRangeOrKeep(Scanner scanner, String prompt, int min, int max, int currentValue) {
        while (true) {
            String raw = readLine(scanner, prompt);
            if (raw.isEmpty()) {
                return currentValue;
            }
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("[ERROR] Please enter a whole number between %d and %d.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Invalid number. Please enter a valid integer or press Enter to keep current.");
            }
        }
    }

    public static double readDoubleInRange(Scanner scanner, String prompt, double min, double max,
                                           boolean minInclusive) {
        while (true) {
            String raw = readLine(scanner, prompt);
            try {
                double value = Double.parseDouble(raw);
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    System.out.println("[ERROR] Please enter a valid finite number.");
                    continue;
                }
                boolean aboveMin = minInclusive ? (value >= min) : (value > min);
                if (aboveMin && value <= max) {
                    return value;
                }
                String cmp = minInclusive ? "between" : "greater than";
                if (minInclusive) {
                    System.out.printf("[ERROR] Please enter a value %s %.2f and %.2f.%n", cmp, min, max);
                } else {
                    System.out.printf("[ERROR] Please enter a value %s %.2f and at most %.2f.%n", cmp, min, max);
                }
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Invalid input. Please enter a numeric value.");
            }
        }
    }

    public static String readValidCourseCode(Scanner scanner, String prompt) {
        while (true) {
            String value = readLine(scanner, prompt).toUpperCase();
            if (isValidCourseCode(value)) {
                return value;
            }
            System.out.println("[ERROR] Course code must be 2-15 characters (letters, digits, or hyphens, e.g., CS101).");
        }
    }

    public static boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            String value = readLine(scanner, prompt).toLowerCase();
            if (value.equals("y") || value.equals("yes")) {
                return true;
            }
            if (value.equals("n") || value.equals("no")) {
                return false;
            }
            System.out.println("[ERROR] Please enter 'Y' for Yes or 'N' for No.");
        }
    }
}
