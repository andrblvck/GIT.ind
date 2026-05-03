package csv_parsing;

import lab2.model.Student;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses student CSV using Apache Commons CSV.
 */
public class CsvCommonsCsvParser {

    /**
     * Reads UTF-8 CSV with header defined in the first record.
     *
     * @param path CSV file
     * @return students
     * @throws IOException if reading fails
     */
    public List<Student> parse(Path path) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             CSVParser parser = CSVParser.parse(reader, format)) {
            List<Student> out = new ArrayList<>();
            for (CSVRecord record : parser) {
                if (record.size() < 4) {
                    continue;
                }
                int id = Integer.parseInt(record.get(0).trim());
                String name = record.get(1).trim();
                int age = Integer.parseInt(record.get(2).trim());
                double grade = Double.parseDouble(record.get(3).trim());
                out.add(new Student(id, name, age, grade));
            }
            return out;
        }
    }

    /**
     * Parses and prints a summary to stdout.
     *
     * @param path CSV path
     * @throws IOException if reading fails
     */
    public void parseAndPrint(Path path) throws IOException {
        List<Student> students = parse(path);
        CsvParsingSupport.printSummary("CSV Apache Commons", students);
    }
}
