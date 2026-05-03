package json_parsing;

import lab2.model.Student;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Converts student XML (same schema as {@code xml_parsing}) to JSON via org.json.simple.
 */
public class XmlToJsonConverter {

    /**
     * Converts XML file to JSONObject with {@code students} array.
     *
     * @param xmlPath source XML
     * @return JSON root
     * @throws IOException if XML is invalid or IO fails
     */
    public JSONObject convertFile(Path xmlPath) throws IOException {
        try (InputStream in = Files.newInputStream(xmlPath)) {
            return convertStream(in);
        }
    }

    /**
     * Converts XML input stream to JSON.
     *
     * @param in XML stream
     * @return JSON root
     * @throws IOException on malformed XML
     */
    public JSONObject convertStream(InputStream in) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(in);
            List<Student> students = extractStudents(doc.getDocumentElement());
            return toJson(students);
        } catch (org.xml.sax.SAXException e) {
            throw new IOException("Invalid XML input: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new IOException("XML to JSON conversion failed", e);
        }
    }

    /**
     * Prints JSON string to stdout and validates non-empty {@code students} array.
     *
     * @param xmlPath source XML
     * @throws IOException if conversion fails
     */
    public void convertAndPrint(Path xmlPath) throws IOException {
        JSONObject root = convertFile(xmlPath);
        validateJsonStructure(root);
        System.out.println("=== XML → JSON ===");
        System.out.println(root.toJSONString());
    }

    /**
     * Verifies root has {@code students} array with objects containing required keys.
     *
     * @param root JSON object
     * @throws IllegalArgumentException if invalid
     */
    public void validateJsonStructure(JSONObject root) {
        Object arr = root.get("students");
        if (!(arr instanceof JSONArray) || ((JSONArray) arr).isEmpty()) {
            throw new IllegalArgumentException("JSON must contain non-empty students array");
        }
        JSONArray students = (JSONArray) arr;
        for (Object o : students) {
            if (!(o instanceof JSONObject)) {
                throw new IllegalArgumentException("Each student must be a JSON object");
            }
            JSONObject s = (JSONObject) o;
            if (!s.containsKey("id") || !s.containsKey("name") || !s.containsKey("grade")) {
                throw new IllegalArgumentException("Student missing required fields");
            }
        }
    }

    private static JSONObject toJson(List<Student> students) {
        JSONObject root = new JSONObject();
        JSONArray arr = new JSONArray();
        for (Student s : students) {
            JSONObject o = new JSONObject();
            o.put("id", s.getId());
            o.put("name", s.getName());
            o.put("age", s.getAge());
            o.put("grade", s.getGrade());
            arr.add(o);
        }
        root.put("students", arr);
        return root;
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
}
