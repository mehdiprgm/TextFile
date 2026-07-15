package com.zen.lib.file;

import com.zen.lib.file.count.CountResult;
import com.zen.lib.file.diff.DiffOperation;
import com.zen.lib.file.diff.DiffType;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Provides utility methods for reading, writing, searching, modifying,
 * truncating and analyzing text files.
 *
 * <p>This class supports common text file operations such as reading
 * specific content, appending or replacing text, counting file statistics
 * and limiting the file to a fixed number of lines.</p>
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 7.0
 * @since 21
 */
public class TextFile {
    private String filePath;

    /**
     * Defines the supported file reading modes.
     *
     * @author Mehdi Lavasani (zenDEv2)
     * @version 7.0
     * @since 21
     */
    public enum ReadMethod {
        FIRST_LINE,
        LAST_LINE,
        ENTIRE_FILE
    }

    /**
     * Builds a line-by-line diff result between two text sources.
     *
     * @param a the lines of the first file
     * @param b the lines of the second file
     * @return a list of diff operations describing the comparison result
     * @since 21
     */
    private List<DiffOperation> buildDiff(List<String> a, List<String> b) {
        int m = a.size();
        int n = b.size();

        int[][] lcs = new int[m + 1][n + 1];

        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (a.get(i).equals(b.get(j))) {
                    lcs[i][j] = 1 + lcs[i + 1][j + 1];
                } else {
                    lcs[i][j] = Math.max(lcs[i + 1][j], lcs[i][j + 1]);
                }
            }
        }

        List<DiffOperation> ops = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < m && j < n) {
            if (a.get(i).equals(b.get(j))) {
                ops.add(new DiffOperation(DiffType.EQUAL, a.get(i)));
                i++;
                j++;
            } else if (lcs[i + 1][j] >= lcs[i][j + 1]) {
                ops.add(new DiffOperation(DiffType.DELETE, a.get(i)));
                i++;
            } else {
                ops.add(new DiffOperation(DiffType.INSERT, b.get(j)));
                j++;
            }
        }

        while (i < m) {
            ops.add(new DiffOperation(DiffType.DELETE, a.get(i)));
            i++;
        }

        while (j < n) {
            ops.add(new DiffOperation(DiffType.INSERT, b.get(j)));
            j++;
        }

        return ops;
    }

    /**
     * Creates a new text file handler for the given file path.
     *
     * @param filePath the target file path
     * @since 21
     */
    public TextFile(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Returns the current file path.
     *
     * @return the file path
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Sets the target file path.
     *
     * @param filePath the new file path
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Reads and returns the entire file content.
     *
     * @return the full file content
     * @throws IOException if an I/O error occurs while reading the file
     * @since 21
     */
    public String read() throws IOException {
        return read(ReadMethod.ENTIRE_FILE);
    }

    /**
     * Reads file content using the specified read method.
     *
     * <p>The returned value depends on the selected mode and may contain
     * the first line, last line or the entire file content.</p>
     *
     * @param method the reading mode
     * @return the extracted file content
     * @throws IOException if an I/O error occurs while reading the file
     */
    public String read(ReadMethod method) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            StringBuilder text = new StringBuilder();
            String line, lastLine = "";

            return switch (method) {
                case FIRST_LINE -> reader.readLine();

                case LAST_LINE -> {
                    while ((line = reader.readLine()) != null) {
                        lastLine = line;
                    }

                    yield lastLine;
                }

                case ENTIRE_FILE -> {
                    while ((line = reader.readLine()) != null) {
                        text.append(line);

                        if (reader.ready()) {
                            text.append('\n');
                        }
                    }

                    yield text.toString();
                }
            };
        }
    }

    /**
     * Reads a specific range of lines from the file.
     *
     * <p>Line numbers start from {@code 1}. If the ending line exceeds the
     * available number of lines, the method returns all remaining lines
     * until the end of the file.</p>
     *
     * @param startLine the first line number to read
     * @param endLine   the last line number to read
     * @return the selected lines joined as text
     * @throws IllegalArgumentException if {@code startLine} is less than {@code 1}
     *                                  or if {@code endLine} is less than {@code startLine}
     * @throws IOException if an I/O error occurs while reading the file
     * @since 21
     */
    public String read(int startLine, int endLine) throws IOException {
        if (startLine < 1) {
            throw new IllegalArgumentException("startLine must be >= 1");
        }

        if (endLine < startLine) {
            throw new IllegalArgumentException("endLine must be >= startLine");
        }

        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            String line;

            int currentLine = 0;
            boolean first = true;

            while ((line = reader.readLine()) != null) {
                currentLine++;

                if (currentLine < startLine) {
                    continue;
                }
                if (currentLine > endLine) {
                    break;
                }

                if (!first) {
                    result.append(System.lineSeparator());
                }

                result.append(line);
                first = false;
            }
        }

        return result.toString();
    }

    /**
     * Writes text to the file.
     *
     * <p>The caller may choose to append the new content or overwrite
     * the existing content entirely.</p>
     *
     * @param append  determines whether new text should be appended
     * @param content the text lines to write
     * @throws IOException if an I/O error occurs while writing to the file
     */
    public void write(boolean append, String... content) throws IOException {
        OpenOption[] options = append
                ? new OpenOption[]{
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND
        }
                : new OpenOption[]{
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING
        };

        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8, options)) {
            if (append && Files.exists(Path.of(filePath)) && Files.size(Path.of(filePath)) > 0) {
                writer.newLine();
            }

            for (int i = 0; i < content.length; i++) {
                String line = content[i] == null ? "" : content[i];
                writer.write(line);

                if (i + 1 < content.length) {
                    writer.newLine();
                }
            }
        }
    }

    /**
     * Truncates the file so only the last {@code maxLines} remain.
     *
     * <p>If the file contains fewer lines than the provided limit,
     * all content is preserved. This method reads the file efficiently
     * using a rolling buffer to avoid excessive memory usage.</p>
     *
     * @param maxLines the maximum number of lines to keep
     * @return {@code true} if the operation completes successfully
     * @throws IllegalArgumentException if {@code maxLines} is negative
     * @throws IOException              if an I/O error occurs while modifying the file
     */
    public boolean truncate(int maxLines) throws IOException {
        if (maxLines < 0) {
            throw new IllegalArgumentException("maxLines cannot be negative");
        }

        Deque<String> buffer = new ArrayDeque<>(maxLines);
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (maxLines > 0) {
                    buffer.addLast(line);

                    if (buffer.size() > maxLines) {
                        buffer.removeFirst();
                    }
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath),
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            )) {
                Iterator<String> iterator = buffer.iterator();

                while (iterator.hasNext()) {
                    writer.write(iterator.next());

                    if (iterator.hasNext()) {
                        writer.newLine();
                    }
                }
            }

            return true;
        }
    }

    /**
     * Searches for matching text occurrences inside the file.
     *
     * <p>The search supports case-sensitive and whole-word matching.
     * Words are processed using whitespace separation.</p>
     *
     * @param key           the value to search for
     * @param caseSensitive indicates whether the search respects character case
     * @param wholeWord     indicates whether only exact word matches should be counted
     * @return the number of found matches
     * @throws IOException if an I/O error occurs while reading the file
     */
    public int search(String key, boolean caseSensitive, boolean wholeWord) throws IOException {
        String escapedKey = Pattern.quote(key);
        String regex = wholeWord ? "\\b" + escapedKey + "\\b" : escapedKey;

        int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        Pattern pattern = Pattern.compile(regex, flags);

        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);

                while (matcher.find()) {
                    count++;
                }
            }
        }

        return count;
    }

    /**
     * Calculates statistics about the file.
     *
     * <p>The returned result includes the number of lines, empty lines,
     * total words and total characters.</p>
     *
     * @return the calculated file statistics
     * @throws IOException if an I/O error occurs while reading the file
     */
    public CountResult count() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            long words = 0, characters = 0;
            long lines = 0, emptyLines = 0;

            String line;
            while ((line = reader.readLine()) != null) {
                lines++;
                characters += line.length() + 1;

                if (line.trim().isEmpty()) {
                    emptyLines++;
                }

                words += line.trim().isEmpty() ? 0 : line.trim().split("\\s+").length;
            }

            return new CountResult(lines, emptyLines, words, characters);
        }
    }

    /**
     * Compares this file with another file and returns the line-by-line
     * comparison result.
     *
     * @param otherFilePath the path of the file to compare with
     * @return a list of diff operations representing the differences
     * @throws IOException if an I/O error occurs while reading either file
     * @since 21
     */
    public List<DiffOperation> diff(String otherFilePath) throws IOException {
        Path first = Path.of(filePath);
        Path second = Path.of(otherFilePath);

        List<String> a = Files.readAllLines(first, StandardCharsets.UTF_8);
        List<String> b = Files.readAllLines(second, StandardCharsets.UTF_8);

        return buildDiff(a, b);
    }

    /**
     * Clears the file content.
     *
     * @return {@code true} if the operation completes successfully
     * @throws IOException if an I/O error occurs while clearing the file
     */
    public boolean clear() throws IOException {
        Files.writeString(Path.of(filePath), "");
        return true;
    }

    /**
     * Removes all empty lines from the file.
     *
     * <p>This method keeps non-empty lines and rewrites the file content
     * without lines that contain no characters.</p>
     *
     * @throws IOException if an I/O error occurs while processing the file
     * @since 21
     */
    public void removeEmptyLines() throws IOException {
        Path source = Path.of(filePath);
        Path parent = source.toAbsolutePath().getParent();
        Path temp = Files.createTempFile(parent, "remove-empty-", ".tmp");

        try (
                BufferedReader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8);
                BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)
        ) {
            String line;
            boolean firstWritten = false;

            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }

                if (firstWritten) {
                    writer.newLine();
                }

                writer.write(line);
                firstWritten = true;
            }
        }

        Files.move(temp, source, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Replaces matching text values inside the file.
     *
     * <p>The replacement supports case-sensitive and whole-word rules.
     * Words are processed using whitespace-based parsing.</p>
     *
     * @param key           the value to search
     * @param newValue      the text to replace matched values with
     * @param caseSensitive determines whether matching respects case
     * @param wholeWord     determines whether only full word matches are replaced
     * @return {@code true} if replacement completes successfully
     * @throws IOException if an I/O error occurs while processing the file
     */
    public boolean replace(String key, String newValue, boolean caseSensitive, boolean wholeWord) throws IOException {
        String content = Files.readString(Path.of(filePath));
        StringBuilder newText = new StringBuilder();

        if (!caseSensitive) {
            content = content.toLowerCase();
            key = key.toLowerCase();
        }

        for (String word : content.split("\\s+")) {
            if (wholeWord && word.equals(key)) {
                newText.append(newValue).append(" ");
            } else if (!wholeWord && word.contains(key)) {
                newText.append(word.replace(key, newValue)).append(" ");
            } else {
                newText.append(word).append(" ");
            }
        }

        Files.writeString(Path.of(filePath), newText.toString().trim());
        return true;
    }
}