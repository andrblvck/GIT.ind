package xml_parsing;

import lab2.model.Student;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses student XML using DOM loading plus XPath queries.
 */
public class XmlXPathParser {

    /**
     * Loads document and returns all student elements as {@link Student}.
     *
     * @param path XML file
     * @return students
     * @throws IOException if loading fails
     */
    public List<Student> parse(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            Document doc = loadDocument(in);
            return extractAllStudents(doc);
        }
    }

    /**
     * Uses XPath {@code //student} to collect elements, then maps to POJOs.
     *
     * @param path XML file
     * @return students in document order
     * @throws IOException if XPath or parsing fails
     */
    public List<Student> parseWithXPath(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            Document doc = loadDocument(in);
            XPath xpath = XPathFactory.newInstance().newXPath();
            NodeList nodes = (NodeList) xpath.evaluate("//student", doc, XPathConstants.NODESET);
            return mapNodes(nodes);
        } catch (XPathExpressionException e) {
            throw new IOException("XPath evaluation failed", e);
        }
    }

    /**
     * XPath query: students with numeric grade greater than threshold.
     *
     * @param path      XML file
     * @param minGrade exclusive bound
     * @return matching students
     * @throws IOException if evaluation fails
     */
    public List<Student> findStudentsWithGradeAbove(Path path, double minGrade) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            Document doc = loadDocument(in);
            XPath xpath = XPathFactory.newInstance().newXPath();
            String expr = "//student[number(grade) > " + minGrade + "]";
            NodeList nodes = (NodeList) xpath.evaluate(expr, doc, XPathConstants.NODESET);
            return mapNodes(nodes);
        } catch (XPathExpressionException e) {
            throw new IOException("XPath filter failed", e);
        }
    }

    /**
     * Parses malformed XML and wraps errors as IOException.
     *
     * @param path bad XML
     * @throws IOException always when XML is not well-formed
     */
    public void parseOrThrow(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            loadDocument(in);
        } catch (org.xml.sax.SAXException e) {
            throw new IOException("Malformed XML (XPath/DOM): " + e.getMessage(), e);
        } catch (ParserConfigurationException e) {
            throw new IOException("Parser configuration error", e);
        }
    }

    /**
     * Demo: print all students and XPath-filtered subset.
     *
     * @param path             XML path
     * @param gradeThreshold   filter
     * @throws IOException if parsing fails
     */
    public void parseAndPrint(Path path, double gradeThreshold) throws IOException {
        List<Student> all = parseWithXPath(path);
        XmlParsingSupport.printSection("XML XPath — all students", all);
        List<Student> filtered = findStudentsWithGradeAbove(path, gradeThreshold);
        XmlParsingSupport.printSection("XML XPath — grade > " + gradeThreshold, filtered);
    }

    private static Document loadDocument(InputStream in) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            return builder.parse(in);
        } catch (org.xml.sax.SAXException e) {
            throw new IOException("Malformed XML", e);
        } catch (ParserConfigurationException e) {
            throw new IOException("DOM builder error", e);
        }
    }

    private static List<Student> extractAllStudents(Document doc) {
        NodeList nodes = doc.getElementsByTagName("student");
        return mapNodes(nodes);
    }

    private static List<Student> mapNodes(NodeList nodes) {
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
}
