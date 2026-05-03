package csv_parsing;

import com.opencsv.CSVWriter;
import lab2.model.Student;
import lab2.util.StudentSamples;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Writes student CSV using the OpenCSV library.
 */
public class CsvOpenCsvWriter {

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
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
             CSVWriter csvWriter = new CSVWriter(writer)) {
            csvWriter.writeNext(new String[]{"id", "name", "age", "grade"});
            for (Student s : students) {
                csvWriter.writeNext(new String[]{
                        Integer.toString(s.getId()),
                        s.getName(),
                        Integer.toString(s.getAge()),
                        Double.toString(s.getGrade())
                });
            }
        }
    }
}
