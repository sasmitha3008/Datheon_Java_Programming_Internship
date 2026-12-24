package library.util;

import library.exception.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Centralized validation and parsing utilities for user input and CSV values.
 */
public final class InputValidator {
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[0-9\\s\\-()]{7,20}$");
    private static final Pattern ISBN_ALLOWED_PATTERN = Pattern.compile(
            "^[0-9Xx\\-\\s]{10,20}$");
    private static final Pattern ID_PATTERN = Pattern.compile(
            "^[A-Za-z0-9][A-Za-z0-9_\\-]{0,24}$");

    private InputValidator() {
    }

    public static String requireNonEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required and cannot be empty.");
        }
        return value.trim();
    }

    public static String validateId(String value, String fieldName) throws ValidationException {
        String trimmed = requireNonEmpty(value, fieldName);
        if (!ID_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException(
                    fieldName + " must be 1–25 characters using letters, numbers, hyphens, or underscores.");
        }
        return trimmed.toUpperCase();
    }

    public static String validateOptionalId(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            return "";
        }
        return validateId(value, fieldName);
    }

    public static String validateEmail(String value) throws ValidationException {
        String trimmed = requireNonEmpty(value, "Email");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Please enter a valid email address (e.g., name@example.com).");
        }
        return trimmed;
    }

    public static String validatePhone(String value) throws ValidationException {
        String trimmed = requireNonEmpty(value, "Phone number");
        long digitCount = trimmed.chars().filter(Character::isDigit).count();
        if (!PHONE_PATTERN.matcher(trimmed).matches() || digitCount < 7 || digitCount > 15) {
            throw new ValidationException("Please enter a valid phone number (7–15 digits).");
        }
        return trimmed;
    }

    public static String validateIsbn(String value) throws ValidationException {
        String trimmed = requireNonEmpty(value, "ISBN");
        if (!ISBN_ALLOWED_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("ISBN must be a valid 10-digit or 13-digit identifier.");
        }
        String cleaned = normalizeIsbn(trimmed);
        if (cleaned.length() != 10 && cleaned.length() != 13) {
            throw new ValidationException("ISBN must contain exactly 10 or 13 characters (ignoring hyphens/spaces).");
        }
        if (cleaned.length() == 10) {
            for (int i = 0; i < 9; i++) {
                if (!Character.isDigit(cleaned.charAt(i))) {
                    throw new ValidationException("ISBN-10 must contain digits in the first 9 positions.");
                }
            }
            char last = cleaned.charAt(9);
            if (!Character.isDigit(last) && last != 'X') {
                throw new ValidationException("ISBN-10 last character must be a digit or 'X'.");
            }
        } else {
            for (int i = 0; i < 13; i++) {
                if (!Character.isDigit(cleaned.charAt(i))) {
                    throw new ValidationException("ISBN-13 must contain only digits (and optional hyphens).");
                }
            }
        }
        return trimmed;
    }

    public static String normalizeIsbn(String isbn) {
        if (isbn == null) {
            return "";
        }
        return isbn.replace("-", "").replace(" ", "").trim().toUpperCase();
    }

    public static int parseIntInRange(String value, String fieldName, int min, int max) throws ValidationException {
        String trimmed = requireNonEmpty(value, fieldName);
        try {
            int parsed = Integer.parseInt(trimmed);
            if (parsed < min || parsed > max) {
                throw new ValidationException(fieldName + " must be between " + min + " and " + max + ".");
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
    }

    public static double parseNonNegativeDouble(String value, String fieldName) throws ValidationException {
        String trimmed = requireNonEmpty(value, fieldName);
        try {
            double parsed = Double.parseDouble(trimmed);
            if (Double.isNaN(parsed) || Double.isInfinite(parsed) || parsed < 0.0) {
                throw new ValidationException(fieldName + " must be a non-negative number.");
            }
            return Math.round(parsed * 100.0) / 100.0;
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " must be a valid decimal number.");
        }
    }

    public static double parsePositiveDouble(String value, String fieldName) throws ValidationException {
        double parsed = parseNonNegativeDouble(value, fieldName);
        if (parsed <= 0.0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
        return parsed;
    }

    public static LocalDate parseDate(String value, String fieldName) throws ValidationException {
        String trimmed = requireNonEmpty(value, fieldName);
        try {
            return LocalDate.parse(trimmed, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new ValidationException(fieldName + " must use YYYY-MM-DD format (e.g., "
                    + LocalDate.now().format(DATE_FORMATTER) + ").");
        }
    }

    public static String formatDate(LocalDate date) {
        return (date == null) ? "" : date.format(DATE_FORMATTER);
    }

    public static String formatCurrency(double amount) {
        return String.format("$%.2f", amount);
    }

    public static String cleanOptional(String value) {
        return (value == null) ? "" : value.trim();
    }
}
