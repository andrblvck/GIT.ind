package refactoring;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Demonstrates refactored I/O and date/time usage per assignment Part IV:
 * try-with-resources, {@link StandardCharsets#UTF_8}, and {@link java.time}.
 * <p>
 * Refactoring notes (documented per requirement):
 * <ul>
 *   <li>Replaced manual {@code try/finally} closing readers with try-with-resources.</li>
 *   <li>Replaced {@code new FileInputStream(File)} / {@code File} with {@link Path} and {@link Files}.</li>
 *   <li>Replaced {@code new Date().toString()} with {@link Instant#now()} and ISO-8601 formatting.</li>
 *   <li>All text operations specify UTF-8 explicitly via {@link StandardCharsets#UTF_8}.</li>
 * </ul>
 */
public final class RefactoredIoExample {

    private RefactoredIoExample() {
    }

    /**
     * Reads all lines from a UTF-8 text file using NIO.2.
     *
     * @param path file path
     * @return full text content
     * @throws IOException if reading fails
     */
    public static String readUtf8(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    /**
     * Appends a timestamped line using {@code java.time} (UTC).
     *
     * @param path   log file
     * @param message message to append
     * @throws IOException if write fails
     */
    public static void appendLogLine(Path path, String message) throws IOException {
        String ts = DateTimeFormatter.ISO_INSTANT.format(Instant.now().atOffset(ZoneOffset.UTC));
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND)) {
            writer.write(ts);
            writer.write(" ");
            writer.write(message);
            writer.newLine();
        }
    }

    /**
     * Copies a UTF-8 file line-by-line using try-with-resources (streams from {@link Files}).
     *
     * @param source source path
     * @param target target path
     * @throws IOException if copy fails
     */
    public static void copyUtf8Lines(Path source, Path target) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}
