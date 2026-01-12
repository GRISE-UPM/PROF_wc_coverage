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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class AppTest {

    private static Path testFile = Paths.get("ejemplo.txt");

    @BeforeAll
    public static void setup() throws IOException {
        Files.writeString(
            testFile,
            "kjdbvws wonvwofjw\n" +
            "sdnfwijf ooj    kjndfohwouer 21374 vehf\n" +
            "jgfosj\n\n" +
            "skfjwoief ewjf\n\n\n" +
            "dkfgwoihgpw vs wepfjwfin"
        );
    }

    @AfterAll
    public static void teardown() throws IOException {
        Files.deleteIfExists(testFile);
    }

    @Test
    public void testUsageMessageWhenNoArgs() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] {});

        assertTrue(output.toString().contains("Usage: wc [-clw file]"));
    }

    @Test
    public void testWrongArguments() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] { "-c" });

        assertTrue(output.toString().contains("Wrong arguments!"));
    }

    @Test
    public void testFileNotFound() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] { "-c", "no_existe.txt" });

        assertTrue(output.toString().contains("Cannot find file"));
    }

    @Test
    public void testCommandWithoutDash() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] { "cl", testFile.toString() });

        assertTrue(output.toString().contains("The commands do not start with -"));
    }

    @Test
    public void testUnrecognizedCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] { "-x", testFile.toString() });

        assertTrue(output.toString().contains("Unrecognized command"));
    }

    @Test
    public void testValidExecution() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] { "-clw", testFile.toString() });

        assertTrue(output.toString().contains(testFile.toString()));
    }
}
