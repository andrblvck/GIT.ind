package lab2;

import csv_parsing.CsvCommonsCsvParser;
import csv_parsing.CsvCommonsCsvWriter;
import csv_parsing.CsvOpenCsvParser;
import csv_parsing.CsvOpenCsvWriter;
import csv_parsing.CsvScannerParser;
import csv_parsing.CsvStringSplitParser;
import json_parsing.JsonStudentProcessor;
import json_parsing.XmlToJsonConverter;
import lab2.util.StudentSamples;
import xml_parsing.XmlDomParser;
import xml_parsing.XmlSaxParser;
import xml_parsing.XmlXPathParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Runs end-to-end demos for Laboratory Work 2 (CSV, XML, JSON).
 */
public final class Lab2Application {

    private Lab2Application() {
    }

    /**
     * Entry point: executes CSV writers/parsers, XML parsers, JSON workflow, XML→JSON.
     *
     * @param args unused
     * @throws Exception if any demo step fails
     */
    public static void main(String[] args) throws Exception {
        Path outDir = Path.of("target", "lab2-output");
        Files.createDirectories(outDir);

        Path csvOpen = outDir.resolve("students-opencsv.csv");
        Path csvCommons = outDir.resolve("students-commons.csv");
        new CsvOpenCsvWriter().writeStudents(csvOpen, StudentSamples.fiveStudents());
        new CsvCommonsCsvWriter().writeStudents(csvCommons, StudentSamples.fiveStudents());

        new CsvStringSplitParser().parseAndPrint(csvOpen);
        new CsvScannerParser().parseAndPrint(csvOpen);
        new CsvOpenCsvParser().parseAndPrint(csvOpen);
        new CsvCommonsCsvParser().parseAndPrint(csvCommons);

        Path xml = extractResource("data/students.xml", outDir.resolve("students.xml"));
        double threshold = 85.0;
        new XmlDomParser().parseAndPrint(xml, threshold);
        new XmlSaxParser().parseAndPrint(xml, threshold);
        new XmlXPathParser().parseAndPrint(xml, threshold);

        Path jsonWorking = outDir.resolve("students.json");
        try (InputStream in = Lab2Application.class.getClassLoader().getResourceAsStream("data/students.json")) {
            if (in == null) {
                throw new IllegalStateException("Missing resource data/students.json");
            }
            Files.copy(in, jsonWorking, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        JsonStudentProcessor json = new JsonStudentProcessor();
        json.addStudentAndSave(jsonWorking, 6, "Frank Miller", 23, 74.5);
        json.modifyStudentAndSave(jsonWorking, 2, "Robert Smith", 78.5);
        System.out.println("=== JSON updated file ===");
        System.out.println(Files.readString(jsonWorking, java.nio.charset.StandardCharsets.UTF_8));
        System.out.println();

        new XmlToJsonConverter().convertAndPrint(xml);
    }

    private static Path extractResource(String classpathRelative, Path dest) throws IOException {
        try (InputStream in = Lab2Application.class.getClassLoader().getResourceAsStream(classpathRelative)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource: " + classpathRelative);
            }
            Files.copy(in, dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return dest;
        }
    }
}
