package csv_parsing;

import lab2.model.Student;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Parses student CSV using {@link Scanner} on each logical line.
 */
public class CsvScannerParser {

    /**
     * Reads UTF-8 CSV via {@link BufferedReader} and tokenizes lines with Scanner.
     *
     * @param path CSV file
     * @return students from data rows
     * @throws IOException if reading fails
     */
    public List<Student> parse(Path path) throws IOException {
        List<Student> out = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return out;
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try (Scanner lineScanner = new Scanner(line)) {
                    lineScanner.useDelimiter(",");
                    if (!lineScanner.hasNext()) {
                        continue;
                    }
                    int id = Integer.parseInt(lineScanner.next().trim());
                    if (!lineScanner.hasNext()) {
                        throw new IOException("Invalid CSV row: " + line);
                    }
                    String name = lineScanner.next().trim();
                    if (!lineScanner.hasNext()) {
                        throw new IOException("Invalid CSV row: " + line);
                    }
                    int age = Integer.parseInt(lineScanner.next().trim());
                    if (!lineScanner.hasNext()) {
                        throw new IOException("Invalid CSV row: " + line);
                    }
                    double grade = Double.parseDouble(lineScanner.next().trim());
                    out.add(new Student(id, name, age, grade));
                }
            }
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
        CsvParsingSupport.printSummary("CSV Scanner", students);
    }
}
