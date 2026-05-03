package csv_parsing;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import lab2.model.Student;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses student CSV using OpenCSV.
 */
public class CsvOpenCsvParser {

    /**
     * Reads UTF-8 CSV with header, builds {@link Student} list.
     *
     * @param path CSV file
     * @return students
     * @throws IOException if IO fails
     */
    public List<Student> parse(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             CSVReader csvReader = new CSVReaderBuilder(reader).withSkipLines(1).build()) {
            List<String[]> rows = csvReader.readAll();
            List<Student> out = new ArrayList<>(rows.size());
            for (String[] row : rows) {
                if (row.length < 4 || row[0] == null || row[0].isBlank()) {
                    continue;
                }
                int id = Integer.parseInt(row[0].trim());
                String name = row[1].trim();
                int age = Integer.parseInt(row[2].trim());
                double grade = Double.parseDouble(row[3].trim());
                out.add(new Student(id, name, age, grade));
            }
            return out;
        } catch (CsvException e) {
            throw new IOException("OpenCSV failed to parse: " + path, e);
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
        CsvParsingSupport.printSummary("CSV OpenCSV", students);
    }
}
