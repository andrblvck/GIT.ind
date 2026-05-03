package xml_parsing;

import lab2.model.Student;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses student XML using SAX (event-driven).
 */
public class XmlSaxParser {

    /**
     * Parses well-formed XML from path into students.
     *
     * @param path XML file
     * @return students
     * @throws IOException if IO or SAX fails
     */
    public List<Student> parse(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            return parse(in);
        }
    }

    /**
     * Parses XML from input stream.
     *
     * @param in XML stream
     * @return students
     * @throws IOException if parsing fails
     */
    public List<Student> parse(InputStream in) throws IOException {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(false);
            XMLReader reader = factory.newSAXParser().getXMLReader();
            StudentHandler handler = new StudentHandler();
            reader.setContentHandler(handler);
            reader.parse(new InputSource(in));
            return handler.getStudents();
        } catch (ParserConfigurationException e) {
            throw new IOException("SAX setup failed", e);
        } catch (SAXException e) {
            throw new IOException("Malformed XML (SAX): " + e.getMessage(), e);
        }
    }

    /**
     * Attempts to parse arbitrary XML text; returns empty list and false on failure.
     *
     * @param xmlText possibly invalid XML
     * @return parse outcome
     */
    public SaxParseOutcome tryParse(String xmlText) {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            XMLReader reader = factory.newSAXParser().getXMLReader();
            StudentHandler handler = new StudentHandler();
            reader.setContentHandler(handler);
            reader.parse(new InputSource(new StringReader(xmlText)));
            return new SaxParseOutcome(true, handler.getStudents(), null);
        } catch (Exception e) {
            return new SaxParseOutcome(false, List.of(), e.getMessage());
        }
    }

    /**
     * Returns students with grade &gt; threshold.
     *
     * @param path      file
     * @param minGrade exclusive bound
     * @return filtered list
     * @throws IOException if parsing fails
     */
    public List<Student> findStudentsWithGradeAbove(Path path, double minGrade) throws IOException {
        List<Student> all = parse(path);
        List<Student> out = new ArrayList<>();
        for (Student s : all) {
            if (s.getGrade() > minGrade) {
                out.add(s);
            }
        }
        return out;
    }

    /**
     * Parses and prints students and filtered query.
     *
     * @param path             XML path
     * @param gradeThreshold   grade filter
     * @throws IOException if parsing fails
     */
    public void parseAndPrint(Path path, double gradeThreshold) throws IOException {
        List<Student> all = parse(path);
        XmlParsingSupport.printSection("XML SAX — all students", all);
        List<Student> filtered = findStudentsWithGradeAbove(path, gradeThreshold);
        XmlParsingSupport.printSection("XML SAX — grade > " + gradeThreshold, filtered);
    }

    /**
     * Outcome of a lenient SAX parse attempt for malformed input handling.
     *
     * @param success      whether parsing succeeded
     * @param students     parsed students when {@code success} is true
     * @param errorMessage human-readable failure cause when {@code success} is false
     */
    public record SaxParseOutcome(boolean success, List<Student> students, String errorMessage) {
    }

    private static final class StudentHandler extends DefaultHandler {
        private final List<Student> students = new ArrayList<>();
        private StringBuilder text = new StringBuilder();
        private int currentId;
        private String currentName;
        private int currentAge;
        private double currentGrade;

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            text.setLength(0);
            if ("student".equals(qName)) {
                String idAttr = attributes.getValue("id");
                currentId = idAttr != null ? Integer.parseInt(idAttr.trim()) : -1;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            text.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String value = text.toString().trim();
            if ("name".equals(qName)) {
                currentName = value;
            } else if ("age".equals(qName)) {
                currentAge = Integer.parseInt(value);
            } else if ("grade".equals(qName)) {
                currentGrade = Double.parseDouble(value);
            } else if ("student".equals(qName)) {
                students.add(new Student(currentId, currentName, currentAge, currentGrade));
            }
        }

        List<Student> getStudents() {
            return students;
        }
    }
}
