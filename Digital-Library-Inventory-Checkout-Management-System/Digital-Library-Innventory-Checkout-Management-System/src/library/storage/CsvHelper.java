package library.storage;

import library.exception.StorageException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * RFC 4180-compatible CSV encoding, decoding, and safe atomic file writing helper.
 */
public final class CsvHelper {
    private CsvHelper() {
    }

    public static String escapeField(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public static String toCsvLine(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeField(fields[i]));
        }
        return sb.toString();
    }

    /**
     * Parses a complete CSV document into records, supporting quoted newlines and escaped quotes.
     */
    public static List<List<String>> parseDocument(String content) throws StorageException {
        List<List<String>> rows = new ArrayList<>();
        if (content == null || content.isEmpty()) {
            return rows;
        }
        // Strip UTF-8 BOM if present
        String text = content.startsWith("\uFEFF") ? content.substring(1) : content;

        List<String> currentRow = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        boolean fieldStarted = false;

        int i = 0;
        int len = text.length();
        while (i < len) {
            char ch = text.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < len && text.charAt(i + 1) == '"') {
                        currentField.append('"');
                        i += 2;
                        continue;
                    } else {
                        inQuotes = false;
                        i++;
                        continue;
                    }
                } else {
                    currentField.append(ch);
                    i++;
                    continue;
                }
            } else {
                if (ch == '"') {
                    if (!fieldStarted && currentField.length() == 0) {
                        inQuotes = true;
                        fieldStarted = true;
                        i++;
                        continue;
                    }
                    throw new StorageException("Malformed CSV: unexpected quote character near position " + i + ".");
                } else if (ch == ',') {
                    currentRow.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStarted = false;
                    i++;
                    continue;
                } else if (ch == '\r' || ch == '\n') {
                    if (ch == '\r' && i + 1 < len && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                    currentRow.add(currentField.toString());
                    currentField.setLength(0);
                    fieldStarted = false;
                    if (!(currentRow.size() == 1 && currentRow.get(0).isEmpty())) {
                        rows.add(currentRow);
                    }
                    currentRow = new ArrayList<>();
                    i++;
                    continue;
                } else {
                    currentField.append(ch);
                    fieldStarted = true;
                    i++;
                    continue;
                }
            }
        }

        if (inQuotes) {
            throw new StorageException("Malformed CSV: unclosed quoted field.");
        }

        if (fieldStarted || !currentRow.isEmpty() || currentField.length() > 0) {
            currentRow.add(currentField.toString());
            if (!(currentRow.size() == 1 && currentRow.get(0).isEmpty())) {
                rows.add(currentRow);
            }
        }
        return rows;
    }

    /**
     * Safely writes UTF-8 CSV lines using a temporary file followed by atomic replace.
     */
    public static void writeAllLinesAtomic(Path targetPath, List<String> lines) throws StorageException {
        try {
            Path parent = targetPath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                sb.append(line).append(System.lineSeparator());
            }
            Path tempFile = Files.createTempFile(parent, targetPath.getFileName().toString(), ".tmp");
            try {
                Files.writeString(tempFile, sb.toString(), StandardCharsets.UTF_8);
                try {
                    Files.move(tempFile, targetPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(tempFile, targetPath, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (IOException ex) {
            throw new StorageException("Failed to write CSV file: " + targetPath + " (" + ex.getMessage() + ")", ex);
        }
    }

    public static String readFileUtf8(Path path) throws StorageException {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new StorageException("Failed to read CSV file: " + path + " (" + ex.getMessage() + ")", ex);
        }
    }
}
