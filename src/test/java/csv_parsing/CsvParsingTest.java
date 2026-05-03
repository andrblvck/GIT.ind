package csv_parsing;

import lab2.model.Student;
import lab2.util.StudentSamples;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Unit tests for CSV writers and parsers.
 */
public class CsvParsingTest {

    private Path csvFile;

    /**
     * Creates a fresh temp CSV before each test.
     *
     * @throws IOException if temp file creation fails
     */
    @BeforeMethod
    public void setUp() throws IOException {
        csvFile = Files.createTempFile("students-", ".csv");
        csvFile.toFile().deleteOnExit();
        new CsvOpenCsvWriter().writeSampleStudents(csvFile);
    }

    /**
     * OpenCSV writer produces readable data for OpenCSV parser.
     *
     * @throws IOException IO errors
     */
    @Test
    public void openCsvRoundTrip() throws IOException {
        List<Student> students = new CsvOpenCsvParser().parse(csvFile);
        Assert.assertEquals(students, StudentSamples.fiveStudents());
    }

    /**
     * String.split parser matches sample data.
     *
     * @throws IOException IO errors
     */
    @Test
    public void stringSplitMatches() throws IOException {
        List<Student> students = new CsvStringSplitParser().parse(csvFile);
        Assert.assertEquals(students, StudentSamples.fiveStudents());
    }

    /**
     * Scanner parser matches sample data.
     *
     * @throws IOException IO errors
     */
    @Test
    public void scannerMatches() throws IOException {
        List<Student> students = new CsvScannerParser().parse(csvFile);
        Assert.assertEquals(students, StudentSamples.fiveStudents());
    }

    /**
     * Commons CSV writer and parser are consistent with samples.
     *
     * @throws IOException IO errors
     */
    @Test
    public void commonsCsvRoundTrip() throws IOException {
        Path p = Files.createTempFile("commons-", ".csv");
        p.toFile().deleteOnExit();
        new CsvCommonsCsvWriter().writeSampleStudents(p);
        List<Student> students = new CsvCommonsCsvParser().parse(p);
        Assert.assertEquals(students, StudentSamples.fiveStudents());
    }

    /**
     * Average grade helper matches expected value for sample set.
     */
    @Test
    public void averageGrade() {
        double avg = CsvParsingSupport.averageGrade(StudentSamples.fiveStudents());
        Assert.assertTrue(avg > 84.0 && avg < 87.0);
    }
}
