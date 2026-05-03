package xml_parsing;

import lab2.model.Student;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses student XML using the W3C DOM API.
 */
public class XmlDomParser {

    /**
     * Parses well-formed UTF-8 XML into {@link Student} objects.
     *
     * @param path XML file
     * @return list of students in document order
     * @throws IOException if IO or parsing fails
     */
    public List<Student> parse(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            return parse(in);
        }
    }

    /**
     * Parses XML from an input stream (caller closes stream if needed).
     *
     * @param in XML bytes
     * @return students
     * @throws IOException if parsing fails
     */
    public List<Student> parse(InputStream in) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(in);
            return extractStudents(doc.getDocumentElement());
        } catch (org.xml.sax.SAXException e) {
            throw new IOException("Malformed XML (DOM): " + e.getMessage(), e);
        } catch (ParserConfigurationException e) {
            throw new IOException("DOM setup failed", e);
        }
    }

    /**
     * Returns students whose grade is strictly greater than the threshold.
     *
     * @param path      XML file
     * @param minGrade exclusive lower bound
     * @return matching students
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

    private static List<Student> extractStudents(Element root) {
        NodeList nodes = root.getElementsByTagName("student");
        List<Student> out = new ArrayList<>(nodes.getLength());
        for (int i = 0; i < nodes.getLength(); i++) {
            Node n = nodes.item(i);
            if (!(n instanceof Element)) {
                continue;
            }
            Element el = (Element) n;
            int id = Integer.parseInt(el.getAttribute("id").trim());
            String name = textChild(el, "name");
            int age = Integer.parseInt(textChild(el, "age").trim());
            double grade = Double.parseDouble(textChild(el, "grade").trim());
            out.add(new Student(id, name, age, grade));
        }
        return out;
    }

    private static String textChild(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list.getLength() == 0) {
            return "";
        }
        Node n = list.item(0);
        return n.getTextContent() == null ? "" : n.getTextContent().trim();
    }

    /**
     * Parses, prints all students, then those with grade &gt; threshold.
     *
     * @param path      XML path
     * @param gradeThreshold exclusive floor for query
     * @throws IOException if parsing fails
     */
    public void parseAndPrint(Path path, double gradeThreshold) throws IOException {
        List<Student> all = parse(path);
        XmlParsingSupport.printSection("XML DOM — all students", all);
        List<Student> filtered = findStudentsWithGradeAbove(path, gradeThreshold);
        XmlParsingSupport.printSection("XML DOM — grade > " + gradeThreshold, filtered);
    }
}
