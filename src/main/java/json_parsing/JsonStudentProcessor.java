package json_parsing;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Reads and updates student JSON documents using org.json.simple.
 */
public class JsonStudentProcessor {

    /**
     * Loads JSON from path, expecting root object with {@code students} array.
     *
     * @param path UTF-8 JSON file
     * @return root JSONObject
     * @throws IOException    IO errors
     * @throws ParseException invalid JSON
     */
    public JSONObject readJson(Path path) throws IOException, ParseException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JSONParser parser = new JSONParser();
            Object root = parser.parse(reader);
            if (!(root instanceof JSONObject)) {
                throw new IOException("Expected JSON object at root");
            }
            return (JSONObject) root;
        }
    }

    /**
     * Appends a student object to the {@code students} array and writes UTF-8 JSON back.
     *
     * @param path   file to update
     * @param id     student id
     * @param name   name
     * @param age    age
     * @param grade  grade
     * @throws IOException    IO errors
     * @throws ParseException invalid existing JSON
     */
    public void addStudentAndSave(Path path, long id, String name, int age, double grade)
            throws IOException, ParseException {
        JSONObject root = readJson(path);
        JSONArray students = requireStudentsArray(root);
        JSONObject row = new JSONObject();
        row.put("id", id);
        row.put("name", Objects.requireNonNull(name));
        row.put("age", age);
        row.put("grade", grade);
        students.add(row);
        writeJson(path, root);
    }

    /**
     * Updates the first student with matching id (name and grade change).
     *
     * @param path        JSON file
     * @param id          student id
     * @param newName     new name
     * @param newGrade    new grade
     * @throws IOException    IO errors
     * @throws ParseException invalid JSON
     */
    public void modifyStudentAndSave(Path path, long id, String newName, double newGrade)
            throws IOException, ParseException {
        JSONObject root = readJson(path);
        JSONArray students = requireStudentsArray(root);
        boolean updated = false;
        for (Object o : students) {
            if (!(o instanceof JSONObject)) {
                continue;
            }
            JSONObject s = (JSONObject) o;
            Object sid = s.get("id");
            if (sid != null && ((Number) sid).longValue() == id) {
                s.put("name", newName);
                s.put("grade", newGrade);
                updated = true;
                break;
            }
        }
        if (!updated) {
            throw new IllegalArgumentException("Student id not found: " + id);
        }
        writeJson(path, root);
    }

    /**
     * Writes pretty-printed JSON (simple formatting) with UTF-8 encoding.
     *
     * @param path destination
     * @param root document
     * @throws IOException if write fails
     */
    public void writeJson(Path path, JSONObject root) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(root.toJSONString());
        }
    }

    /**
     * Parses text and returns whether it is valid JSON object.
     *
     * @param text raw JSON
     * @return true if parse succeeds
     */
    public boolean isValidJson(String text) {
        try {
            Object v = new JSONParser().parse(text);
            return v instanceof JSONObject || v instanceof JSONArray;
        } catch (ParseException e) {
            return false;
        }
    }

    private static JSONArray requireStudentsArray(JSONObject root) throws IOException {
        Object arr = root.get("students");
        if (!(arr instanceof JSONArray)) {
            throw new IOException("Missing students array");
        }
        return (JSONArray) arr;
    }
}
