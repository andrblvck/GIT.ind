package csv_parsing;

import lab2.model.Student;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses student CSV rows using {@link String#split(String)} on each line.
 */
public class CsvStringSplitParser {

    /**
     * Reads UTF-8 CSV (header + data), maps rows to {@link Student} instances.
     *
     * @param path CSV file
     * @return list of students (excluding header)
     * @throws IOException if reading fails
     */
    public List<Student> parse(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<Student> out = new ArrayList<>();
        boolean first = true;
        for (String line : lines) {
            if (first) {
                first = false;
                continue;
            }
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 4) {
                throw new IOException("Invalid CSV row (expected 4 columns): " + line);
            }
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            int age = Integer.parseInt(parts[2].trim());
            double grade = Double.parseDouble(parts[3].trim());
            out.add(new Student(id, name, age, grade));
        }
        return out;
    }

    /**
     * Parses and prints a summary to stdout.
     *
     * @param path CSV path
     * @throws IOException if reading fails
     */
    public void parseAndPrint(Path path) throws IOException {
        List<Student> students = parse(path);
        CsvParsingSupport.printSummary("CSV String.split()", students);
    }
}
