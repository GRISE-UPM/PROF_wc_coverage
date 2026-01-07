package es.upm.grise.profundizacion.wc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AppTest {

    private static Path testFile = Paths.get("ejemplo.txt");
    private ByteArrayOutputStream output;
    private PrintStream originalOut;

    @BeforeAll
    public static void setup() throws IOException {
        Files.writeString(testFile, "hello world\ntest line\n");
    }

    @AfterAll
    public static void teardown() {
        try {
            Files.deleteIfExists(testFile);
        } catch (IOException e) {
            System.err.println("Error deleting test file: " + e.getMessage());
        }
    }

    @BeforeEach
    public void setUpStreams() {
        originalOut = System.out;
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    public void testUsageMessageWhenNoArgs() {
        App.main(new String[] {});
        assertEquals("Usage: wc [-clw file]", output.toString().trim());
    }

    @Test
    public void testWrongArgumentsWithOneArg() {
        App.main(new String[] {"-c"});
        assertEquals("Wrong arguments!", output.toString().trim());
    }

    @Test
    public void testWrongArgumentsWithThreeArgs() {
        App.main(new String[] {"-c", "-l", "file.txt"});
        assertEquals("Wrong arguments!", output.toString().trim());
    }

    @Test
    public void testFileNotFound() {
        App.main(new String[] {"-c", "nonexistent.txt"});
        assertEquals("Cannot find file: nonexistent.txt", output.toString().trim());
    }

    @Test
    public void testCommandsDoNotStartWithDash() {
        App.main(new String[] {"c", testFile.toString()});
        assertEquals("The commands do not start with -", output.toString().trim());
    }

    @Test
    public void testUnrecognizedCommand() {
        App.main(new String[] {"-x", testFile.toString()});
        assertEquals("Unrecognized command: x", output.toString().trim());
    }

    @Test
    public void testCountCharacters() {
        App.main(new String[] {"-c", testFile.toString()});
        String result = output.toString().trim();
        assertTrue(result.contains("22"));
        assertTrue(result.contains(testFile.toString()));
    }

    @Test
    public void testCountLines() {
        App.main(new String[] {"-l", testFile.toString()});
        String result = output.toString().trim();
        assertTrue(result.contains("2"));
        assertTrue(result.contains(testFile.toString()));
    }

    @Test
    public void testCountWords() {
        App.main(new String[] {"-w", testFile.toString()});
        String result = output.toString().trim();
        assertTrue(result.contains("4"));
        assertTrue(result.contains(testFile.toString()));
    }

    @Test
    public void testMultipleCommands() {
        App.main(new String[] {"-clw", testFile.toString()});
        String result = output.toString().trim();
        assertTrue(result.contains("22"));
        assertTrue(result.contains("2"));
        assertTrue(result.contains("4"));
        assertTrue(result.contains(testFile.toString()));
    }

    @Test
    public void testUnrecognizedCommandInMiddle() {
        App.main(new String[] {"-cxl", testFile.toString()});
        assertEquals("Unrecognized command: x", output.toString().trim());
    }

    @Test
    public void testAppInstantiation() {
        App app = new App();
        assertTrue(app != null);
    }
}
