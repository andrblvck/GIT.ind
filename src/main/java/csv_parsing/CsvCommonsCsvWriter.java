package csv_parsing;

import lab2.model.Student;
import lab2.util.StudentSamples;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Writes student CSV using Apache Commons CSV.
 */
public class CsvCommonsCsvWriter {

    /**
     * Writes the sample students to the given path with UTF-8 encoding.
     *
     * @param path destination file
     * @throws IOException if writing fails
     */
    public void writeSampleStudents(Path path) throws IOException {
        writeStudents(path, StudentSamples.fiveStudents());
    }

    /**
     * Writes the given students as CSV with header row id,name,age,grade.
     *
     * @param path     destination
     * @param students rows to write
     * @throws IOException if writing fails
     */
    public void writeStudents(Path path, List<Student> students) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader("id", "name", "age", "grade")
                .build();
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, format)) {
            for (Student s : students) {
                printer.printRecord(s.getId(), s.getName(), s.getAge(), s.getGrade());
            }
        }
    }
}
