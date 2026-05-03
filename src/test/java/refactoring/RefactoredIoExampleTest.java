package refactoring;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for refactored I/O helpers.
 */
public class RefactoredIoExampleTest {

    /**
     * readUtf8 round-trips text.
     *
     * @throws IOException IO errors
     */
    @Test
    public void readUtf8() throws IOException {
        Path p = Files.createTempFile("utf8-", ".txt");
        p.toFile().deleteOnExit();
        Files.writeString(p, "hello", StandardCharsets.UTF_8);
        Assert.assertEquals(RefactoredIoExample.readUtf8(p), "hello");
    }

    /**
     * appendLogLine creates file with content.
     *
     * @throws IOException IO errors
     */
    @Test
    public void appendLog() throws IOException {
        Path p = Files.createTempFile("log-", ".txt");
        p.toFile().deleteOnExit();
        RefactoredIoExample.appendLogLine(p, "test");
        String s = Files.readString(p, StandardCharsets.UTF_8);
        Assert.assertTrue(s.contains("test"));
    }

    /**
     * copyUtf8Lines duplicates file.
     *
     * @throws IOException IO errors
     */
    @Test
    public void copyLines() throws IOException {
        Path a = Files.createTempFile("a-", ".txt");
        Path b = Files.createTempFile("b-", ".txt");
        a.toFile().deleteOnExit();
        b.toFile().deleteOnExit();
        Files.writeString(a, "line1\nline2", StandardCharsets.UTF_8);
        RefactoredIoExample.copyUtf8Lines(a, b);
        Assert.assertEquals(Files.readString(b, StandardCharsets.UTF_8).trim(), "line1\nline2".trim());
    }
}
