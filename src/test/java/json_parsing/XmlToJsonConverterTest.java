package json_parsing;

import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests XML → JSON conversion.
 */
public class XmlToJsonConverterTest {

    /**
     * Conversion produces valid structure with five students.
     *
     * @throws IOException errors
     */
    @Test
    public void convertsSampleXml() throws IOException {
        Path xml = copyResource("data/students.xml");
        try {
            XmlToJsonConverter conv = new XmlToJsonConverter();
            JSONObject root = conv.convertFile(xml);
            conv.validateJsonStructure(root);
            Assert.assertTrue(root.toJSONString().contains("Alice"));
        } finally {
            Files.deleteIfExists(xml);
        }
    }

    /**
     * Invalid XML throws IOException.
     *
     * @throws IOException temp file errors
     */
    @Test
    public void invalidXmlFails() throws IOException {
        Path bad = copyResource("data/malformed.xml");
        try {
            Assert.expectThrows(IOException.class, () -> new XmlToJsonConverter().convertFile(bad));
        } finally {
            Files.deleteIfExists(bad);
        }
    }

    private static Path copyResource(String cp) throws IOException {
        try (InputStream in = XmlToJsonConverterTest.class.getClassLoader().getResourceAsStream(cp)) {
            Assert.assertNotNull(in, cp);
            Path tmp = Files.createTempFile("x2j-", ".xml");
            tmp.toFile().deleteOnExit();
            Files.copy(in, tmp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return tmp;
        }
    }
}
