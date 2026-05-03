package xml_parsing;

import lab2.model.Student;
import lab2.util.StudentSamples;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Unit tests for DOM, SAX, and XPath XML parsers.
 */
public class XmlParsingTest {

    /**
     * DOM parser reads bundled sample XML.
     *
     * @throws IOException IO errors
     */
    @Test
    public void domParsesResource() throws IOException {
        Path xml = copyResource("data/students.xml");
        try {
            Assert.assertEquals(new XmlDomParser().parse(xml), StudentSamples.fiveStudents());
        } finally {
            Files.deleteIfExists(xml);
        }
    }

    /**
     * SAX parser matches DOM output.
     *
     * @throws IOException IO errors
     */
    @Test
    public void saxMatchesDom() throws IOException {
        Path xml = copyResource("data/students.xml");
        try {
            Assert.assertEquals(new XmlSaxParser().parse(xml), new XmlDomParser().parse(xml));
        } finally {
            Files.deleteIfExists(xml);
        }
    }

    /**
     * XPath parser returns same students as DOM.
     *
     * @throws IOException IO errors
     */
    @Test
    public void xpathMatchesDom() throws IOException {
        Path xml = copyResource("data/students.xml");
        try {
            Assert.assertEquals(new XmlXPathParser().parseWithXPath(xml), new XmlDomParser().parse(xml));
        } finally {
            Files.deleteIfExists(xml);
        }
    }

    /**
     * Grade filter returns only high performers for threshold 90.
     *
     * @throws IOException IO errors
     */
    @Test
    public void domGradeFilter() throws IOException {
        Path xml = copyResource("data/students.xml");
        try {
            var high = new XmlDomParser().findStudentsWithGradeAbove(xml, 90.0);
            Assert.assertEquals(high.size(), 2);
            for (Student s : high) {
                Assert.assertTrue(s.getGrade() > 90.0);
            }
        } finally {
            Files.deleteIfExists(xml);
        }
    }

    /**
     * Malformed XML fails with IOException for DOM parser.
     *
     * @throws IOException if temp copy fails
     */
    @Test
    public void malformedXmlDom() throws IOException {
        Path bad = copyResource("data/malformed.xml");
        try {
            Assert.expectThrows(IOException.class, () -> new XmlDomParser().parse(bad));
        } finally {
            Files.deleteIfExists(bad);
        }
    }

    /**
     * SAX lenient tryParse reports failure on bad XML.
     *
     * @throws IOException unused
     */
    @Test
    public void saxTryParseInvalid() throws IOException {
        XmlSaxParser.SaxParseOutcome outcome = new XmlSaxParser().tryParse("<unclosed>");
        Assert.assertFalse(outcome.success());
    }

    private static Path copyResource(String cp) throws IOException {
        try (InputStream in = XmlParsingTest.class.getClassLoader().getResourceAsStream(cp)) {
            Assert.assertNotNull(in, cp);
            Path tmp = Files.createTempFile("xml-", ".xml");
            tmp.toFile().deleteOnExit();
            Files.copy(in, tmp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return tmp;
        }
    }
}
