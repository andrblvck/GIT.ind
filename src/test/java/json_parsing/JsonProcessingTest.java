package json_parsing;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for JSON read/write and validation.
 */
public class JsonProcessingTest {

    /**
     * Reads sample JSON and validates structure.
     *
     * @throws Exception parse or IO errors
     */
    @Test
    public void readSample() throws Exception {
        Path json = copyResource("data/students.json");
        try {
            JSONObject root = new JsonStudentProcessor().readJson(json);
            new XmlToJsonConverter().validateJsonStructure(root);
            JSONArray arr = (JSONArray) root.get("students");
            Assert.assertEquals(arr.size(), 5);
        } finally {
            Files.deleteIfExists(json);
        }
    }

    /**
     * addStudentAndSave increases array size.
     *
     * @throws Exception errors
     */
    @Test
    public void addStudent() throws Exception {
        Path json = copyResource("data/students.json");
        try {
            JsonStudentProcessor proc = new JsonStudentProcessor();
            proc.addStudentAndSave(json, 99, "Temp", 30, 50.0);
            JSONObject root = proc.readJson(json);
            JSONArray arr = (JSONArray) root.get("students");
            Assert.assertEquals(arr.size(), 6);
        } finally {
            Files.deleteIfExists(json);
        }
    }

    /**
     * modifyStudentAndSave changes fields.
     *
     * @throws Exception errors
     */
    @Test
    public void modifyStudent() throws Exception {
        Path json = copyResource("data/students.json");
        try {
            JsonStudentProcessor proc = new JsonStudentProcessor();
            proc.modifyStudentAndSave(json, 1, "New Name", 100.0);
            JSONObject root = proc.readJson(json);
            JSONArray arr = (JSONArray) root.get("students");
            JSONObject first = (JSONObject) arr.get(0);
            Assert.assertEquals(first.get("name"), "New Name");
            Assert.assertEquals(((Number) first.get("grade")).doubleValue(), 100.0);
        } finally {
            Files.deleteIfExists(json);
        }
    }

    /**
     * Invalid JSON file throws ParseException.
     *
     * @throws IOException IO errors
     */
    @Test
    public void invalidJsonRejected() throws IOException {
        Path bad = copyResource("data/invalid.json");
        try {
            Assert.expectThrows(org.json.simple.parser.ParseException.class,
                    () -> new JsonStudentProcessor().readJson(bad));
        } finally {
            Files.deleteIfExists(bad);
        }
    }

    /**
     * isValidJson returns false for garbage.
     */
    @Test
    public void isValidJsonFalse() {
        Assert.assertFalse(new JsonStudentProcessor().isValidJson("{"));
    }

    private static Path copyResource(String cp) throws IOException {
        try (InputStream in = JsonProcessingTest.class.getClassLoader().getResourceAsStream(cp)) {
            Assert.assertNotNull(in, cp);
            Path tmp = Files.createTempFile("json-", ".json");
            tmp.toFile().deleteOnExit();
            Files.copy(in, tmp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return tmp;
        }
    }
}
